package com.example

import com.example.domain.RationCalculator
import com.example.model.FeedCategory
import com.example.model.FeedIngredient
import com.example.model.NutrientKey
import com.example.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RationCalculatorTest {

    @Test
    fun calculatesExactWeightedPercentagesAndEconomicCost() {
        val ingredients = listOf(
            FeedIngredient(
                id = "1",
                name = "ذرة صفراء",
                category = FeedCategory.ENERGY,
                weightKg = 60.0,
                proteinPct = 8.5,
                fiberPct = 2.0,
                energyKcal = 3350.0,
                fatPct = 4.0,
                pricePerKg = 1.50,
            ),
            FeedIngredient(
                id = "2",
                name = "كسب صويا",
                category = FeedCategory.PROTEIN,
                weightKg = 40.0,
                proteinPct = 46.0,
                fiberPct = 4.5,
                energyKcal = 2450.0,
                fatPct = 1.5,
                pricePerKg = 2.50,
            ),
        )

        val summary = RationCalculator.calculate(ingredients)

        assertEquals(100.0, summary.totalWeightKg, 0.001)
        // Protein: (60*8.5 + 40*46) / 100 = (510 + 1840) / 100 = 23.5%
        assertEquals(23.5, summary.proteinPct, 0.001)
        // Fiber: (60*2 + 40*4.5) / 100 = (120 + 180) / 100 = 3.0%
        assertEquals(3.0, summary.fiberPct, 0.001)
        // Energy: (60*3350 + 40*2450) / 100 = (201000 + 98000) / 100 = 2990
        assertEquals(2990.0, summary.energyKcal, 0.001)
        // Fat: (60*4 + 40*1.5) / 100 = (240 + 60) / 100 = 3.0%
        assertEquals(3.0, summary.fatPct, 0.001)
        // Cost: (60*1.50 + 40*2.50) = 90 + 100 = 190.00 total, 1.90/kg, 1900/ton
        assertEquals(190.0, summary.totalBatchCost, 0.001)
        assertEquals(1.90, summary.costPerKg, 0.001)
        assertEquals(1900.0, summary.costPerTon, 0.001)
        assertTrue(summary.hasAnyPrice)

        val costBreakdown = summary.breakdowns[NutrientKey.COST]!!
        assertEquals(190.0, costBreakdown.totalNumerator, 0.001)
        assertEquals(1.90, costBreakdown.finalValue, 0.001)
    }

    @Test
    fun parsesArabicDigitsAndDecimalSeparators() {
        assertEquals(18.75, FormatUtils.parseNumber("١٨٫٧٥"), 0.001)
        assertEquals(2.40, FormatUtils.parseNumber("2،40"), 0.001)
    }

    @Test
    fun scalingPreservesExactNutrientRatiosAndUnitCost() {
        val ingredients = listOf(
            FeedIngredient("1", "شعير", FeedCategory.ENERGY, 50.0, 11.5, 5.5, 2780.0, 2.0, pricePerKg = 1.2),
            FeedIngredient("2", "صويا", FeedCategory.PROTEIN, 50.0, 46.0, 4.5, 2450.0, 1.5, pricePerKg = 2.4),
        )
        val scaled = RationCalculator.scaleIngredients(ingredients, 1000.0)
        val summary = RationCalculator.calculate(scaled)

        assertEquals(1000.0, summary.totalWeightKg, 0.01)
        assertEquals(28.75, summary.proteinPct, 0.01)
        assertEquals(1800.0, summary.totalBatchCost, 0.01)
        assertEquals(1.80, summary.costPerKg, 0.01)
    }
}
