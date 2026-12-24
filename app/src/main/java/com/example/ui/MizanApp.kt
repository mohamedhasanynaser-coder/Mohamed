package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.components.AddEditIngredientSheet
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.ScaleBatchDialog
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ResultsScreen
import com.example.viewmodel.RationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MizanApp(
    viewModel: RationViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    fun shareReport() {
        val reportText = viewModel.buildShareText()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "تقرير تركيبة العلف - ميزان العلف")
            putExtra(Intent.EXTRA_TEXT, reportText)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة تقرير الخلطة"))
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    BackHandler(enabled = state.activeTab != AppTab.CALCULATOR) {
        viewModel.selectTab(AppTab.CALCULATOR)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (state.activeTab) {
                                AppTab.CALCULATOR -> "ميزان العلف"
                                AppTab.RESULTS -> "النتائج والتكلفة"
                                AppTab.LIBRARY -> "مكتبة المواد"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.openCurrencyDialog() },
                            modifier = Modifier.testTag("topbar_currency_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Payments,
                                contentDescription = "تغيير العملة",
                            )
                        }
                        IconButton(
                            onClick = { shareReport() },
                            enabled = state.ingredients.isNotEmpty(),
                            modifier = Modifier.testTag("topbar_share_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "مشاركة التقرير",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelAr,
                                    )
                                },
                                label = { Text(tab.labelAr) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (state.activeTab == AppTab.CALCULATOR) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.openAddCustomSheet() },
                        icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                        text = { Text("إضافة مادة") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_ingredient"),
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.size(16.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelAr,
                                    )
                                },
                                label = { Text(tab.labelAr) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (state.activeTab) {
                        AppTab.CALCULATOR -> CalculatorScreen(
                            state = state,
                            onAddCustom = { viewModel.openAddCustomSheet() },
                            onOpenLibrary = { viewModel.selectTab(AppTab.LIBRARY) },
                            onOpenResults = { viewModel.selectTab(AppTab.RESULTS) },
                            onEvaluateWithAi = { viewModel.evaluateRationWithAi(navigateToResults = true) },
                            onOpenScaleDialog = { viewModel.openScaleDialog() },
                            onOpenCurrencyDialog = { viewModel.openCurrencyDialog() },
                            onScaleQuick = { viewModel.scaleBatchTo(it) },
                            onResetRation = { viewModel.resetRation() },
                            onEditIngredient = { viewModel.openEditSheet(it) },
                            onDeleteIngredient = { viewModel.deleteIngredient(it) },
                            onIncreaseWeight = { viewModel.adjustWeight(it, 1.0) },
                            onDecreaseWeight = { viewModel.adjustWeight(it, -1.0) },
                        )

                        AppTab.RESULTS -> ResultsScreen(
                            state = state,
                            onSelectBreakdownKey = { viewModel.selectBreakdownKey(it) },
                            onSelectTargetProfile = { viewModel.selectTargetProfile(it) },
                            onEvaluateWithAi = { viewModel.evaluateRationWithAi(navigateToResults = false) },
                            onOpenCurrencyDialog = { viewModel.openCurrencyDialog() },
                            onShareReport = { shareReport() },
                        )

                        AppTab.LIBRARY -> LibraryScreen(
                            state = state,
                            onSearchChange = { viewModel.updateSearchQuery(it) },
                            onSelectCategory = { viewModel.selectLibraryCategory(it) },
                            onAddFromCatalog = { viewModel.addFromCatalog(it) },
                            onLoadPreset = { viewModel.loadPreset(it) },
                            onAddCustom = { viewModel.openAddCustomSheet() },
                        )
                    }
                }
            }
        }
    }

    if (state.isAddEditSheetOpen) {
        AddEditIngredientSheet(
            initialIngredient = state.editingIngredient,
            currencySymbol = state.currencySymbol,
            onDismiss = { viewModel.closeAddEditSheet() },
            onSave = { viewModel.saveIngredient(it) },
        )
    }

    if (state.isScaleDialogOpen) {
        ScaleBatchDialog(
            currentWeightKg = state.summary.totalWeightKg,
            onDismiss = { viewModel.closeScaleDialog() },
            onApplyScale = { viewModel.scaleBatchTo(it) },
        )
    }

    if (state.isCurrencyDialogOpen) {
        CurrencyPickerDialog(
            currentSymbol = state.currencySymbol,
            onDismiss = { viewModel.closeCurrencyDialog() },
            onSelectCurrency = { viewModel.setCurrency(it) },
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.CALCULATOR -> if (selected) Icons.Filled.Calculate else Icons.Outlined.Calculate
    AppTab.RESULTS -> if (selected) Icons.Filled.Analytics else Icons.Outlined.Analytics
    AppTab.LIBRARY -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
}
