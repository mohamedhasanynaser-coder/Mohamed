package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CalciumColor
import com.example.ui.theme.CostGreen
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MoistureColor
import com.example.ui.theme.PhosphorusColor
import com.example.ui.theme.SlateFatBlue
import com.example.ui.theme.TerracottaFiber
import com.example.ui.theme.AshColor

enum class FeedCategory(val labelAr: String, val accentColor: Color) {
    ENERGY("مصادر الطاقة", HarvestGold),
    PROTEIN("مصادر البروتين", FieldGreen),
    FIBER("الألياف والمالئة", TerracottaFiber),
    MINERALS("معادن وإضافات", CalciumColor),
    CUSTOM("مادة مخصصة", SlateFatBlue),
}

enum class NutrientKey(
    val labelAr: String,
    val shortLabelAr: String,
    val unit: String,
    val decimals: Int,
    val accentColor: Color,
    val isCurrency: Boolean = false,
) {
    PROTEIN("البروتين الخام", "بروتين", "%", 2, FieldGreen),
    ENERGY("الطاقة الاستقلابية", "طاقة", "ك.سعرة/كجم", 0, HarvestGold),
    FIBER("الألياف الخام", "ألياف", "%", 2, TerracottaFiber),
    FAT("الدهون الخام", "دهون", "%", 2, SlateFatBlue),
    COST("التكلفة الاقتصادية", "التكلفة", "", 2, CostGreen, isCurrency = true),
    CALCIUM("الكالسيوم", "كالسيوم", "%", 2, CalciumColor),
    PHOSPHORUS("الفوسفور", "فوسفور", "%", 2, PhosphorusColor),
    MOISTURE("الرطوبة", "رطوبة", "%", 2, MoistureColor),
    ASH("الرماد", "رماد", "%", 2, AshColor),
}

data class FeedIngredient(
    val id: String,
    val name: String,
    val category: FeedCategory,
    val weightKg: Double,
    val proteinPct: Double,
    val fiberPct: Double,
    val energyKcal: Double,
    val fatPct: Double,
    val calciumPct: Double = 0.0,
    val phosphorusPct: Double = 0.0,
    val moisturePct: Double = 10.0,
    val ashPct: Double = 4.0,
    val pricePerKg: Double = 0.0,
    val notes: String = "",
) {
    val lineCost: Double get() = weightKg * pricePerKg

    fun valueFor(key: NutrientKey): Double = when (key) {
        NutrientKey.PROTEIN -> proteinPct
        NutrientKey.ENERGY -> energyKcal
        NutrientKey.FIBER -> fiberPct
        NutrientKey.FAT -> fatPct
        NutrientKey.COST -> pricePerKg
        NutrientKey.CALCIUM -> calciumPct
        NutrientKey.PHOSPHORUS -> phosphorusPct
        NutrientKey.MOISTURE -> moisturePct
        NutrientKey.ASH -> ashPct
    }
}

data class FeedCatalogItem(
    val id: String,
    val name: String,
    val category: FeedCategory,
    val defaultWeightKg: Double,
    val proteinPct: Double,
    val fiberPct: Double,
    val energyKcal: Double,
    val fatPct: Double,
    val calciumPct: Double,
    val phosphorusPct: Double,
    val moisturePct: Double,
    val ashPct: Double,
    val defaultPricePerKg: Double,
    val description: String,
)

data class NutrientMathLine(
    val ingredientId: String,
    val ingredientName: String,
    val category: FeedCategory,
    val weightKg: Double,
    val unitValue: Double,
    val weightedContribution: Double,
    val shareOfResultPct: Double,
)

data class NutrientBreakdown(
    val key: NutrientKey,
    val totalNumerator: Double,
    val totalWeightKg: Double,
    val finalValue: Double,
    val lines: List<NutrientMathLine>,
)

data class RationSummary(
    val totalWeightKg: Double,
    val proteinPct: Double,
    val energyKcal: Double,
    val fiberPct: Double,
    val fatPct: Double,
    val calciumPct: Double,
    val phosphorusPct: Double,
    val caToPRatio: Double,
    val moisturePct: Double,
    val dryMatterPct: Double,
    val ashPct: Double,
    val totalBatchCost: Double,
    val costPerKg: Double,
    val costPerTon: Double,
    val hasAnyPrice: Boolean,
    val pricedIngredientsCount: Int,
    val breakdowns: Map<NutrientKey, NutrientBreakdown>,
) {
    fun valueFor(key: NutrientKey): Double = when (key) {
        NutrientKey.PROTEIN -> proteinPct
        NutrientKey.ENERGY -> energyKcal
        NutrientKey.FIBER -> fiberPct
        NutrientKey.FAT -> fatPct
        NutrientKey.COST -> costPerKg
        NutrientKey.CALCIUM -> calciumPct
        NutrientKey.PHOSPHORUS -> phosphorusPct
        NutrientKey.MOISTURE -> moisturePct
        NutrientKey.ASH -> ashPct
    }

    companion object {
        val Empty = RationSummary(
            totalWeightKg = 0.0,
            proteinPct = 0.0,
            energyKcal = 0.0,
            fiberPct = 0.0,
            fatPct = 0.0,
            calciumPct = 0.0,
            phosphorusPct = 0.0,
            caToPRatio = 0.0,
            moisturePct = 0.0,
            dryMatterPct = 0.0,
            ashPct = 0.0,
            totalBatchCost = 0.0,
            costPerKg = 0.0,
            costPerTon = 0.0,
            hasAnyPrice = false,
            pricedIngredientsCount = 0,
            breakdowns = emptyMap(),
        )
    }
}

data class NutrientRange(val min: Double, val max: Double) {
    fun statusFor(value: Double): RangeStatus = when {
        value < min -> RangeStatus.LOW
        value > max -> RangeStatus.HIGH
        else -> RangeStatus.OPTIMAL
    }
}

enum class RangeStatus(val labelAr: String) {
    LOW("أقل من المطلوب"),
    OPTIMAL("مثالي ومتوازن"),
    HIGH("أعلى من المطلوب"),
}

data class TargetProfile(
    val id: String,
    val name: String,
    val subtitle: String,
    val protein: NutrientRange,
    val energy: NutrientRange,
    val fiber: NutrientRange,
    val fat: NutrientRange,
    val calcium: NutrientRange,
    val phosphorus: NutrientRange,
)

data class RationPreset(
    val id: String,
    val name: String,
    val animalType: String,
    val description: String,
    val targetProfileId: String,
    val ingredients: List<FeedIngredient>,
)

data class CurrencyOption(
    val code: String,
    val labelAr: String,
    val fullNameAr: String,
)

enum class AppTab(val route: String, val labelAr: String) {
    CALCULATOR("calculator", "الحاسبة"),
    RESULTS("results", "النتائج"),
    LIBRARY("library", "المواد"),
}
