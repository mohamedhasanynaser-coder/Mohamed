package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiEvaluationState
import com.example.ai.RationAiEvaluator
import com.example.data.FeedCatalog
import com.example.domain.RationCalculator
import com.example.model.AppTab
import com.example.model.FeedCatalogItem
import com.example.model.FeedCategory
import com.example.model.FeedIngredient
import com.example.model.NutrientKey
import com.example.model.RationPreset
import com.example.model.RationSummary
import com.example.model.TargetProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "RationViewModel"

data class RationUiState(
    val activeTab: AppTab = AppTab.CALCULATOR,
    val rationName: String = "خلطة علف متوازنة",
    val ingredients: List<FeedIngredient> = FeedCatalog.initialIngredients,
    val summary: RationSummary = RationCalculator.calculate(FeedCatalog.initialIngredients),
    val currencySymbol: String = FeedCatalog.currencies.first().labelAr,
    val selectedTargetId: String = "sheep_fattening",
    val selectedBreakdownKey: NutrientKey = NutrientKey.PROTEIN,
    val searchQuery: String = "",
    val selectedLibraryCategory: FeedCategory? = null,
    val editingIngredient: FeedIngredient? = null,
    val isAddEditSheetOpen: Boolean = false,
    val isScaleDialogOpen: Boolean = false,
    val isCurrencyDialogOpen: Boolean = false,
    val aiEvaluationState: AiEvaluationState = AiEvaluationState.Idle,
    val snackbarMessage: String? = null,
) {
    val selectedTarget: TargetProfile
        get() = FeedCatalog.targetProfiles.find { it.id == selectedTargetId }
            ?: FeedCatalog.targetProfiles.first()

    val filteredCatalog: List<FeedCatalogItem>
        get() = FeedCatalog.items.filter { item ->
            val matchesCat = selectedLibraryCategory == null || item.category == selectedLibraryCategory
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.description.contains(q, ignoreCase = true) ||
                item.category.labelAr.contains(q, ignoreCase = true)
            matchesCat && matchesSearch
        }
}

class RationViewModel : ViewModel() {

    private val aiEvaluator by lazy { RationAiEvaluator() }

    private val _uiState = MutableStateFlow(RationUiState())
    val uiState: StateFlow<RationUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openAddCustomSheet() {
        _uiState.update { it.copy(editingIngredient = null, isAddEditSheetOpen = true) }
    }

    fun openEditSheet(ingredient: FeedIngredient) {
        _uiState.update { it.copy(editingIngredient = ingredient, isAddEditSheetOpen = true) }
    }

    fun closeAddEditSheet() {
        _uiState.update { it.copy(isAddEditSheetOpen = false, editingIngredient = null) }
    }

    fun saveIngredient(ingredient: FeedIngredient) {
        _uiState.update { state ->
            val exists = state.ingredients.any { it.id == ingredient.id }
            val updated = if (exists) {
                state.ingredients.map { if (it.id == ingredient.id) ingredient else it }
            } else {
                state.ingredients + ingredient
            }
            state.copy(
                ingredients = updated,
                summary = RationCalculator.calculate(updated),
                isAddEditSheetOpen = false,
                editingIngredient = null,
                snackbarMessage = if (exists) "تم تحديث «${ingredient.name}»" else "تمت إضافة «${ingredient.name}» للخلطة",
            )
        }
    }

    fun addFromCatalog(item: FeedCatalogItem, openCalculatorAfter: Boolean = false) {
        val newIngredient = FeedIngredient(
            id = UUID.randomUUID().toString(),
            name = item.name,
            category = item.category,
            weightKg = item.defaultWeightKg,
            proteinPct = item.proteinPct,
            fiberPct = item.fiberPct,
            energyKcal = item.energyKcal,
            fatPct = item.fatPct,
            calciumPct = item.calciumPct,
            phosphorusPct = item.phosphorusPct,
            moisturePct = item.moisturePct,
            ashPct = item.ashPct,
            pricePerKg = item.defaultPricePerKg,
        )
        _uiState.update { state ->
            val existing = state.ingredients.find { it.name == item.name }
            val updated = if (existing != null) {
                state.ingredients.map {
                    if (it.id == existing.id) it.copy(weightKg = it.weightKg + item.defaultWeightKg) else it
                }
            } else {
                state.ingredients + newIngredient
            }
            state.copy(
                ingredients = updated,
                summary = RationCalculator.calculate(updated),
                activeTab = if (openCalculatorAfter) AppTab.CALCULATOR else state.activeTab,
                snackbarMessage = if (existing != null) {
                    "تمت زيادة وزن «${item.name}» بمقدار ${item.defaultWeightKg.toInt()} كجم"
                } else {
                    "تمت إضافة «${item.name}» إلى الخلطة"
                },
            )
        }
    }

    fun adjustWeight(ingredientId: String, deltaKg: Double) {
        _uiState.update { state ->
            val updated = state.ingredients.map { ing ->
                if (ing.id == ingredientId) {
                    val newWeight = (ing.weightKg + deltaKg).coerceAtLeast(0.5)
                    val rounded = kotlin.math.round(newWeight * 100.0) / 100.0
                    ing.copy(weightKg = rounded)
                } else {
                    ing
                }
            }
            state.copy(
                ingredients = updated,
                summary = RationCalculator.calculate(updated),
            )
        }
    }

    fun updateIngredientPrice(ingredientId: String, newPricePerKg: Double) {
        val safePrice = newPricePerKg.coerceAtLeast(0.0)
        _uiState.update { state ->
            val updated = state.ingredients.map { ing ->
                if (ing.id == ingredientId) ing.copy(pricePerKg = safePrice) else ing
            }
            state.copy(
                ingredients = updated,
                summary = RationCalculator.calculate(updated),
            )
        }
    }

    fun deleteIngredient(ingredientId: String) {
        _uiState.update { state ->
            val target = state.ingredients.find { it.id == ingredientId }
            val updated = state.ingredients.filterNot { it.id == ingredientId }
            state.copy(
                ingredients = updated,
                summary = RationCalculator.calculate(updated),
                snackbarMessage = target?.let { "تم حذف «${it.name}»" },
            )
        }
    }

    fun resetRation() {
        _uiState.update {
            it.copy(
                rationName = "خلطة جديدة",
                ingredients = emptyList(),
                summary = RationCalculator.calculate(emptyList()),
                aiEvaluationState = AiEvaluationState.Idle,
                snackbarMessage = "تم تفريغ الخلطة للبدء من جديد",
            )
        }
    }

    fun openScaleDialog() {
        _uiState.update { it.copy(isScaleDialogOpen = true) }
    }

    fun closeScaleDialog() {
        _uiState.update { it.copy(isScaleDialogOpen = false) }
    }

    fun scaleBatchTo(targetKg: Double) {
        if (targetKg <= 0.0) return
        _uiState.update { state ->
            val scaled = RationCalculator.scaleIngredients(state.ingredients, targetKg)
            state.copy(
                ingredients = scaled,
                summary = RationCalculator.calculate(scaled),
                isScaleDialogOpen = false,
                snackbarMessage = "تم ضبط الوزن الكلي على ${targetKg.toInt()} كجم",
            )
        }
    }

    fun openCurrencyDialog() {
        _uiState.update { it.copy(isCurrencyDialogOpen = true) }
    }

    fun closeCurrencyDialog() {
        _uiState.update { it.copy(isCurrencyDialogOpen = false) }
    }

    fun setCurrency(symbol: String) {
        val clean = symbol.trim().ifEmpty { "ر.س" }
        _uiState.update { it.copy(currencySymbol = clean, isCurrencyDialogOpen = false) }
    }

    fun selectTargetProfile(profileId: String) {
        _uiState.update { it.copy(selectedTargetId = profileId) }
    }

    fun selectBreakdownKey(key: NutrientKey) {
        _uiState.update { it.copy(selectedBreakdownKey = key) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectLibraryCategory(category: FeedCategory?) {
        _uiState.update { it.copy(selectedLibraryCategory = category) }
    }

    fun loadPreset(preset: RationPreset) {
        val cloned = preset.ingredients.map { it.copy(id = UUID.randomUUID().toString()) }
        _uiState.update {
            it.copy(
                rationName = preset.name,
                ingredients = cloned,
                summary = RationCalculator.calculate(cloned),
                selectedTargetId = preset.targetProfileId,
                aiEvaluationState = AiEvaluationState.Idle,
                activeTab = AppTab.CALCULATOR,
                snackbarMessage = "تم تحميل «${preset.name}»",
            )
        }
    }

    fun updateRationName(name: String) {
        _uiState.update { it.copy(rationName = name) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun evaluateRationWithAi(navigateToResults: Boolean = false) {
        val snapshot = _uiState.value
        if (snapshot.ingredients.isEmpty() || snapshot.summary.totalWeightKg <= 0.0) {
            _uiState.update {
                it.copy(snackbarMessage = "أضف مواد علفية أولاً لتتمكن من تقييم الخلطة")
            }
            return
        }

        _uiState.update {
            it.copy(
                aiEvaluationState = AiEvaluationState.Loading,
                activeTab = if (navigateToResults) AppTab.RESULTS else it.activeTab,
            )
        }

        viewModelScope.launch {
            try {
                val result = aiEvaluator.evaluate(
                    rationName = snapshot.rationName,
                    ingredients = snapshot.ingredients,
                    summary = snapshot.summary,
                    target = snapshot.selectedTarget,
                    currencySymbol = snapshot.currencySymbol,
                )
                _uiState.update { it.copy(aiEvaluationState = AiEvaluationState.Success(result)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI evaluation timed out", e)
                _uiState.update {
                    it.copy(
                        aiEvaluationState = AiEvaluationState.Error(
                            "انتهت مهلة الاتصال بالذكاء الاصطناعي. تحقق من الإنترنت وحاول مرة أخرى.",
                        ),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI evaluation failed", e)
                _uiState.update {
                    it.copy(
                        aiEvaluationState = AiEvaluationState.Error(
                            e.localizedMessage ?: "تعذّر إجراء التقييم الذكي حالياً، يرجى المحاولة لاحقاً.",
                        ),
                    )
                }
            }
        }
    }

    fun buildShareText(): String {
        val state = _uiState.value
        return RationCalculator.buildShareReport(
            rationName = state.rationName,
            ingredients = state.ingredients,
            summary = state.summary,
            currencySymbol = state.currencySymbol,
        )
    }
}
