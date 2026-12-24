package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.FeedIngredient
import com.example.ui.components.CompositionStackedBar
import com.example.ui.components.IngredientItemCard
import com.example.ui.components.RationHeroSummaryCard
import com.example.viewmodel.RationUiState

@Composable
fun CalculatorScreen(
    state: RationUiState,
    onAddCustom: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenResults: () -> Unit,
    onEvaluateWithAi: () -> Unit,
    onOpenScaleDialog: () -> Unit,
    onOpenCurrencyDialog: () -> Unit,
    onScaleQuick: (Double) -> Unit,
    onResetRation: () -> Unit,
    onEditIngredient: (FeedIngredient) -> Unit,
    onDeleteIngredient: (String) -> Unit,
    onIncreaseWeight: (String) -> Unit,
    onDecreaseWeight: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                RationHeroSummaryCard(
                    rationName = state.rationName,
                    summary = state.summary,
                    ingredientsCount = state.ingredients.size,
                    currencySymbol = state.currencySymbol,
                    onCurrencyClick = onOpenCurrencyDialog,
                    onScaleClick = onOpenScaleDialog,
                )
            }

            if (state.ingredients.isNotEmpty()) {
                item {
                    CompositionStackedBar(
                        ingredients = state.ingredients,
                        totalWeightKg = state.summary.totalWeightKg,
                    )
                }

                item {
                    Button(
                        onClick = onEvaluateWithAi,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("calculator_ai_evaluate_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "تقييم بالذكاء الاصطناعي",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("قيّم الخلطة بالذكاء الاصطناعي واعرف النواقص")
                    }
                }

                // Quick batch actions strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = { onScaleQuick(100.0) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_scale_100"),
                        ) {
                            Text("ضبط 100 كجم", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { onScaleQuick(1000.0) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_scale_1000"),
                        ) {
                            Text("ضبط 1 طن", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenResults,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("open_results_quick"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = "تفاصيل الحساب",
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("الجمع والقسمة", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "مكونات الخلطة (${state.ingredients.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onOpenScaleDialog,
                                modifier = Modifier.testTag("scale_dialog_button"),
                            ) {
                                Icon(Icons.Outlined.Scale, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("وزن مخصص")
                            }
                            TextButton(
                                onClick = onResetRation,
                                modifier = Modifier.testTag("reset_ration_button"),
                            ) {
                                Icon(
                                    Icons.Outlined.DeleteSweep,
                                    contentDescription = "تفريغ الخلطة",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("تفريغ", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                items(state.ingredients, key = { it.id }) { ingredient ->
                    IngredientItemCard(
                        ingredient = ingredient,
                        totalWeightKg = state.summary.totalWeightKg,
                        currencySymbol = state.currencySymbol,
                        onIncreaseWeight = { onIncreaseWeight(ingredient.id) },
                        onDecreaseWeight = { onDecreaseWeight(ingredient.id) },
                        onEdit = { onEditIngredient(ingredient) },
                        onDelete = { onDeleteIngredient(ingredient.id) },
                    )
                }
            } else {
                item {
                    EmptyRationCard(
                        onAddCustom = onAddCustom,
                        onOpenLibrary = onOpenLibrary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyRationCard(
    onAddCustom: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = "الخلطة فارغة حالياً",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "أضف المواد العلفية مع نسب البروتين والألياف والطاقة والدهون وسعر الكيلو ليقوم البرنامج بحساب النسب والتكلفة الدقيقة تلقائياً.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onAddCustom,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("إضافة مادة")
                }
                OutlinedButton(
                    onClick = onOpenLibrary,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("مكتبة المواد")
                }
            }
        }
    }
}
