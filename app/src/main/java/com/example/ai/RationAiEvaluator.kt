package com.example.ai

import android.util.Log
import com.example.model.FeedIngredient
import com.example.model.RationSummary
import com.example.model.TargetProfile
import com.example.util.FormatUtils
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "RationAiEvaluator"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class RationAiEvaluation(
    val score: Int,
    val ratingLabel: String,
    val verdictSummary: String,
    val strengths: List<String>,
    val deficiencies: List<String>,
    val recommendedAdjustments: List<String>,
    val costOptimizationTip: String,
)

sealed interface AiEvaluationState {
    data object Idle : AiEvaluationState
    data object Loading : AiEvaluationState
    data class Success(val evaluation: RationAiEvaluation) : AiEvaluationState
    data class Error(val message: String) : AiEvaluationState
}

class RationAiEvaluator {

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "Overall feed ration balance score from 0 to 100"),
            "ratingLabel" to Schema.string(description = "Short Arabic rating badge such as ممتازة ومتوازنة or جيدة وتحتاج تعديل or ضعيفة وغير متوازنة"),
            "verdictSummary" to Schema.string(description = "Clear 2-sentence Arabic summary evaluating how well the ration fits the selected animal target"),
            "strengths" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 concise Arabic bullet points highlighting what is good in the ration",
            ),
            "deficiencies" to Schema.array(
                items = Schema.string(),
                description = "2 to 5 concise Arabic bullet points listing what is missing, too low, or too high (protein, energy, fiber, fat, calcium, phosphorus, Ca:P ratio, etc.)",
            ),
            "recommendedAdjustments" to Schema.array(
                items = Schema.string(),
                description = "2 to 5 practical, actionable Arabic recommendations specifying which ingredients to add, increase, or decrease and approximate quantities in kg",
            ),
            "costOptimizationTip" to Schema.string(description = "One practical Arabic tip to improve cost efficiency per kg without hurting nutrition"),
        ),
    )

    private val systemPrompt = content {
        text(
            "أنت خبير تغذية حيوانية ودواجن محترف تتحدث العربية بوضوح وأسلوب عملي ومباشر ومفهوم للمربي. " +
                "قم بتقييم خلطة العلف المعطاة بدقة مقارنة بالاحتياج المستهدف، وحدد ما ينقصها أو يزيد عن الحد المطلوب " +
                "(البروتين، الطاقة، الألياف، الدهون، الكالسيوم، الفوسفور، نسبة Ca:P، المادة الجافة، وتوزيع المكونات). " +
                "قدّم توصيات كمية عملية بالكيلوجرام لتعديل الخلطة، مع نصيحة اقتصادية لتحسين سعر الكيلو الواحد.",
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = evaluationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt,
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt,
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun evaluate(
        rationName: String,
        ingredients: List<FeedIngredient>,
        summary: RationSummary,
        target: TargetProfile,
        currencySymbol: String,
    ): RationAiEvaluation {
        val prompt = buildEvaluationPrompt(
            rationName = rationName,
            ingredients = ingredients,
            summary = summary,
            target = target,
            currencySymbol = currencySymbol,
        )

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("لم يرجع الذكاء الاصطناعي أي نتيجة، يرجى المحاولة مرة أخرى.")
        }

        val json = JSONObject(jsonText)
        return RationAiEvaluation(
            score = json.optInt("score", 0).coerceIn(0, 100),
            ratingLabel = json.optString("ratingLabel", "تم التقييم"),
            verdictSummary = json.optString("verdictSummary", ""),
            strengths = json.optJSONArray("strengths").toStringList(),
            deficiencies = json.optJSONArray("deficiencies").toStringList(),
            recommendedAdjustments = json.optJSONArray("recommendedAdjustments").toStringList(),
            costOptimizationTip = json.optString("costOptimizationTip", ""),
        )
    }

    private fun org.json.JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx ->
            optString(idx).takeIf { it.isNotBlank() }
        }
    }

    private fun buildEvaluationPrompt(
        rationName: String,
        ingredients: List<FeedIngredient>,
        summary: RationSummary,
        target: TargetProfile,
        currencySymbol: String,
    ): String = buildString {
        appendLine("قيّم خلطة العلف التالية بالتفصيل:")
        appendLine("اسم الخلطة: $rationName")
        appendLine("الحيوان / الغرض المستهدف: ${target.name} (${target.subtitle})")
        appendLine("")
        appendLine("المجالات الموصى بها لهذا الهدف:")
        appendLine("- البروتين الخام: ${target.protein.min}% إلى ${target.protein.max}%")
        appendLine("- الطاقة الاستقلابية: ${target.energy.min} إلى ${target.energy.max} ك.سعرة/كجم")
        appendLine("- الألياف الخام: ${target.fiber.min}% إلى ${target.fiber.max}%")
        appendLine("- الدهون الخام: ${target.fat.min}% إلى ${target.fat.max}%")
        appendLine("- الكالسيوم: ${target.calcium.min}% إلى ${target.calcium.max}%")
        appendLine("- الفوسفور: ${target.phosphorus.min}% إلى ${target.phosphorus.max}%")
        appendLine("")
        appendLine("النتائج المحسوبة فعلياً للخلطة (الوزن الكلي: ${FormatUtils.weight(summary.totalWeightKg)} كجم):")
        appendLine("- البروتين الخام: ${FormatUtils.percent(summary.proteinPct)}")
        appendLine("- الطاقة الاستقلابية: ${FormatUtils.energy(summary.energyKcal)} ك.سعرة/كجم")
        appendLine("- الألياف الخام: ${FormatUtils.percent(summary.fiberPct)}")
        appendLine("- الدهون الخام: ${FormatUtils.percent(summary.fatPct)}")
        appendLine("- الكالسيوم: ${FormatUtils.percent(summary.calciumPct)}")
        appendLine("- الفوسفور: ${FormatUtils.percent(summary.phosphorusPct)} (نسبة Ca:P = ${FormatUtils.decimal(summary.caToPRatio, 2)}:1)")
        appendLine("- الرطوبة: ${FormatUtils.percent(summary.moisturePct)} | المادة الجافة: ${FormatUtils.percent(summary.dryMatterPct)}")
        appendLine("- الرماد: ${FormatUtils.percent(summary.ashPct)}")
        if (summary.hasAnyPrice) {
            appendLine("- التكلفة الإجمالية: ${FormatUtils.money(summary.totalBatchCost)} $currencySymbol")
            appendLine("- سعر الكيلو النهائي: ${FormatUtils.money(summary.costPerKg)} $currencySymbol/كجم")
            appendLine("- تكلفة الطن: ${FormatUtils.money(summary.costPerTon)} $currencySymbol/طن")
        }
        appendLine("")
        appendLine("مكونات الخلطة الحالية:")
        ingredients.forEach { ing ->
            val share = if (summary.totalWeightKg > 0) (ing.weightKg / summary.totalWeightKg) * 100.0 else 0.0
            appendLine(
                "- ${ing.name} (${ing.category.labelAr}): ${FormatUtils.weight(ing.weightKg)} كجم (${FormatUtils.decimal(share, 1)}%) | " +
                    "بروتين ${FormatUtils.decimal(ing.proteinPct, 1)}% | ألياف ${FormatUtils.decimal(ing.fiberPct, 1)}% | " +
                    "طاقة ${FormatUtils.energy(ing.energyKcal)} | دهون ${FormatUtils.decimal(ing.fatPct, 1)}% | " +
                    "سعر ${FormatUtils.money(ing.pricePerKg)} $currencySymbol/كجم",
            )
        }
    }
}
