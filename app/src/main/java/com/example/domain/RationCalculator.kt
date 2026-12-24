package com.example.domain

import com.example.model.FeedIngredient
import com.example.model.NutrientBreakdown
import com.example.model.NutrientKey
import com.example.model.NutrientMathLine
import com.example.model.RationSummary
import com.example.util.FormatUtils

object RationCalculator {

    fun calculate(ingredients: List<FeedIngredient>): RationSummary {
        val active = ingredients.filter { it.weightKg > 0.0 }
        val totalWeight = active.sumOf { it.weightKg }

        if (totalWeight <= 0.0) {
            return RationSummary.Empty
        }

        val breakdowns = NutrientKey.entries.associateWith { key ->
            val rawLines = active.map { ing ->
                val unitValue = ing.valueFor(key)
                val weighted = ing.weightKg * unitValue
                Triple(ing, unitValue, weighted)
            }
            val numerator = rawLines.sumOf { it.third }
            val finalValue = numerator / totalWeight
            val mathLines = rawLines.map { (ing, unitValue, weighted) ->
                val share = if (numerator > 0.0) (weighted / numerator) * 100.0 else 0.0
                NutrientMathLine(
                    ingredientId = ing.id,
                    ingredientName = ing.name,
                    category = ing.category,
                    weightKg = ing.weightKg,
                    unitValue = unitValue,
                    weightedContribution = weighted,
                    shareOfResultPct = share,
                )
            }
            NutrientBreakdown(
                key = key,
                totalNumerator = numerator,
                totalWeightKg = totalWeight,
                finalValue = finalValue,
                lines = mathLines,
            )
        }

        val proteinPct = breakdowns[NutrientKey.PROTEIN]?.finalValue ?: 0.0
        val energyKcal = breakdowns[NutrientKey.ENERGY]?.finalValue ?: 0.0
        val fiberPct = breakdowns[NutrientKey.FIBER]?.finalValue ?: 0.0
        val fatPct = breakdowns[NutrientKey.FAT]?.finalValue ?: 0.0
        val calciumPct = breakdowns[NutrientKey.CALCIUM]?.finalValue ?: 0.0
        val phosphorusPct = breakdowns[NutrientKey.PHOSPHORUS]?.finalValue ?: 0.0
        val moisturePct = breakdowns[NutrientKey.MOISTURE]?.finalValue ?: 0.0
        val ashPct = breakdowns[NutrientKey.ASH]?.finalValue ?: 0.0

        val totalBatchCost = active.sumOf { it.weightKg * it.pricePerKg }
        val costPerKg = totalBatchCost / totalWeight
        val costPerTon = costPerKg * 1000.0
        val pricedCount = active.count { it.pricePerKg > 0.0 }

        val caToP = if (phosphorusPct > 0.0001) calciumPct / phosphorusPct else 0.0
        val dryMatter = (100.0 - moisturePct).coerceIn(0.0, 100.0)

        return RationSummary(
            totalWeightKg = totalWeight,
            proteinPct = proteinPct,
            energyKcal = energyKcal,
            fiberPct = fiberPct,
            fatPct = fatPct,
            calciumPct = calciumPct,
            phosphorusPct = phosphorusPct,
            caToPRatio = caToP,
            moisturePct = moisturePct,
            dryMatterPct = dryMatter,
            ashPct = ashPct,
            totalBatchCost = totalBatchCost,
            costPerKg = costPerKg,
            costPerTon = costPerTon,
            hasAnyPrice = pricedCount > 0,
            pricedIngredientsCount = pricedCount,
            breakdowns = breakdowns,
        )
    }

    fun scaleIngredients(ingredients: List<FeedIngredient>, targetTotalKg: Double): List<FeedIngredient> {
        val currentTotal = ingredients.sumOf { it.weightKg }
        if (currentTotal <= 0.0 || targetTotalKg <= 0.0) return ingredients
        val factor = targetTotalKg / currentTotal
        return ingredients.map { it.copy(weightKg = (it.weightKg * factor * 100.0).toLong() / 100.0) }
    }

    fun buildShareReport(
        rationName: String,
        ingredients: List<FeedIngredient>,
        summary: RationSummary,
        currencySymbol: String,
    ): String = buildString {
        appendLine("تقرير تركيبة العلف — ميزان العلف")
        if (rationName.isNotBlank()) appendLine("الخلطة: $rationName")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("الوزن الكلي: ${FormatUtils.weight(summary.totalWeightKg)} كجم")
        appendLine("")
        appendLine("▪ النسب الغذائية الدقيقة (المتوسط الموزون):")
        appendLine("• البروتين الخام: ${FormatUtils.percent(summary.proteinPct)}")
        appendLine("• الطاقة الاستقلابية: ${FormatUtils.energy(summary.energyKcal)} ك.سعرة/كجم")
        appendLine("• الألياف الخام: ${FormatUtils.percent(summary.fiberPct)}")
        appendLine("• الدهون الخام: ${FormatUtils.percent(summary.fatPct)}")
        appendLine("• الكالسيوم: ${FormatUtils.percent(summary.calciumPct)}")
        appendLine("• الفوسفور: ${FormatUtils.percent(summary.phosphorusPct)} (Ca:P = ${FormatUtils.decimal(summary.caToPRatio, 2)}:1)")
        appendLine("• الرطوبة: ${FormatUtils.percent(summary.moisturePct)} | المادة الجافة: ${FormatUtils.percent(summary.dryMatterPct)}")
        appendLine("• الرماد: ${FormatUtils.percent(summary.ashPct)}")
        if (summary.hasAnyPrice) {
            appendLine("")
            appendLine("▪ التكلفة الاقتصادية ($currencySymbol):")
            appendLine("• إجمالي تكلفة الوجبة: ${FormatUtils.money(summary.totalBatchCost)} $currencySymbol")
            appendLine("• سعر الكيلو الواحد: ${FormatUtils.money(summary.costPerKg)} $currencySymbol/كجم")
            appendLine("• تكلفة الطن (1000 كجم): ${FormatUtils.money(summary.costPerTon)} $currencySymbol/طن")
        }
        appendLine("")
        appendLine("▪ مكونات الخلطة (${ingredients.size} مواد):")
        ingredients.forEach { ing ->
            val share = if (summary.totalWeightKg > 0) (ing.weightKg / summary.totalWeightKg) * 100.0 else 0.0
            val priceText = if (ing.pricePerKg > 0.0) {
                " | السعر: ${FormatUtils.money(ing.pricePerKg)} $currencySymbol/كجم (الإجمالي: ${FormatUtils.money(ing.lineCost)} $currencySymbol)"
            } else ""
            appendLine("- ${ing.name}: ${FormatUtils.weight(ing.weightKg)} كجم (${FormatUtils.decimal(share, 1)}%) | بروتين ${FormatUtils.decimal(ing.proteinPct, 1)}% | ألياف ${FormatUtils.decimal(ing.fiberPct, 1)}% | طاقة ${FormatUtils.energy(ing.energyKcal)} | دهون ${FormatUtils.decimal(ing.fatPct, 1)}%$priceText")
        }
    }
}
