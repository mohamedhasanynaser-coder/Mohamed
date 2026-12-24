package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeedCatalog
import com.example.model.NutrientKey
import com.example.model.NutrientRange
import com.example.model.RangeStatus
import com.example.ui.components.AiEvaluationCard
import com.example.ui.components.EconomicCostCard
import com.example.ui.components.NutrientContributionChart
import com.example.ui.theme.AshColor
import com.example.ui.theme.CalciumColor
import com.example.ui.theme.CostGreen
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MoistureColor
import com.example.ui.theme.PhosphorusColor
import com.example.ui.theme.SlateFatBlue
import com.example.ui.theme.StatusGood
import com.example.ui.theme.StatusGoodBg
import com.example.ui.theme.StatusLow
import com.example.ui.theme.StatusLowBg
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.StatusWarnBg
import com.example.ui.theme.TerracottaFiber
import com.example.util.FormatUtils
import com.example.viewmodel.RationUiState

@Composable
fun ResultsScreen(
    state: RationUiState,
    onSelectBreakdownKey: (NutrientKey) -> Unit,
    onSelectTargetProfile: (String) -> Unit,
    onEvaluateWithAi: () -> Unit,
    onOpenCurrencyDialog: () -> Unit,
    onShareReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = state.summary

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (summary.totalWeightKg <= 0.0) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Functions,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = "لا توجد بيانات للحساب بعد",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = "أضف مواد علفية في تبويب الحاسبة لتظهر لك النسب الدقيقة وطريقة الجمع والقسمة والتكلفة الاقتصادية.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                // Dedicated Economic Cost Analysis Card
                item {
                    EconomicCostCard(
                        summary = summary,
                        currencySymbol = state.currencySymbol,
                        onCurrencyClick = onOpenCurrencyDialog,
                    )
                }

                // Smart AI Evaluation Card
                item {
                    AiEvaluationCard(
                        aiState = state.aiEvaluationState,
                        selectedTargetId = state.selectedTargetId,
                        onSelectTargetProfile = onSelectTargetProfile,
                        onEvaluateClick = onEvaluateWithAi,
                    )
                }

                // Exact Nutrient Percentages Grid Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "النسب الغذائية الدقيقة",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "الوزن: ${FormatUtils.weight(summary.totalWeightKg)} كجم",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExactValueTile("البروتين الخام", FormatUtils.percent(summary.proteinPct), FieldGreen, Modifier.weight(1f))
                                ExactValueTile("الطاقة", "${FormatUtils.energy(summary.energyKcal)} ك.سعرة", HarvestGold, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExactValueTile("الألياف الخام", FormatUtils.percent(summary.fiberPct), TerracottaFiber, Modifier.weight(1f))
                                ExactValueTile("الدهون الخام", FormatUtils.percent(summary.fatPct), SlateFatBlue, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExactValueTile("الكالسيوم (Ca)", FormatUtils.percent(summary.calciumPct), CalciumColor, Modifier.weight(1f))
                                ExactValueTile("الفوسفور (P)", FormatUtils.percent(summary.phosphorusPct), PhosphorusColor, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExactValueTile("نسبة Ca:P", "${FormatUtils.decimal(summary.caToPRatio, 2)} : 1", CalciumColor, Modifier.weight(1f))
                                ExactValueTile("المادة الجافة", FormatUtils.percent(summary.dryMatterPct), FieldGreen, Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExactValueTile("الرطوبة", FormatUtils.percent(summary.moisturePct), MoistureColor, Modifier.weight(1f))
                                ExactValueTile("الرماد", FormatUtils.percent(summary.ashPct), AshColor, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Step-by-Step Formula Breakdown Card ("طريقة الجمع والقسمة")
                item {
                    val selectedKey = state.selectedBreakdownKey
                    val breakdown = summary.breakdowns[selectedKey]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Functions,
                                    contentDescription = "طريقة الحساب",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Column {
                                    Text(
                                        text = "طريقة الجمع والقسمة",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = "اضغط على أي عنصر لرؤية خطوات حسابه بالتفصيل",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                NutrientKey.entries.forEach { key ->
                                    FilterChip(
                                        selected = selectedKey == key,
                                        onClick = { onSelectBreakdownKey(key) },
                                        label = { Text(key.shortLabelAr) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = key.accentColor.copy(alpha = 0.16f),
                                            selectedLabelColor = key.accentColor,
                                        ),
                                        modifier = Modifier.testTag("breakdown_chip_${key.name}"),
                                    )
                                }
                            }

                            if (breakdown != null) {
                                // Math Lines Table
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    breakdown.lines.forEach { line ->
                                        val unitValText = if (selectedKey.isCurrency) {
                                            "${FormatUtils.money(line.unitValue)} ${state.currencySymbol}"
                                        } else {
                                            "${FormatUtils.decimal(line.unitValue, selectedKey.decimals)}${if (selectedKey.unit == "%") "%" else ""}"
                                        }
                                        val contribText = if (selectedKey.isCurrency) {
                                            "${FormatUtils.money(line.weightedContribution)} ${state.currencySymbol}"
                                        } else {
                                            FormatUtils.decimal(line.weightedContribution, if (selectedKey == NutrientKey.ENERGY) 0 else 2)
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = line.ingredientName,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Text(
                                                text = "${FormatUtils.weight(line.weightKg)} × $unitValText = $contribText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                                    val numeratorText = if (selectedKey.isCurrency) {
                                        "${FormatUtils.money(breakdown.totalNumerator)} ${state.currencySymbol}"
                                    } else {
                                        FormatUtils.decimal(breakdown.totalNumerator, if (selectedKey == NutrientKey.ENERGY) 0 else 2)
                                    }
                                    val finalText = if (selectedKey.isCurrency) {
                                        "${FormatUtils.money(breakdown.finalValue)} ${state.currencySymbol}/كجم"
                                    } else {
                                        "${FormatUtils.decimal(breakdown.finalValue, selectedKey.decimals)} ${selectedKey.unit}"
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "المجموع الكلي (البسط):",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = numeratorText,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "القسمة على الوزن الكلي:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "÷ ${FormatUtils.weight(breakdown.totalWeightKg)} كجم",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = selectedKey.accentColor.copy(alpha = 0.14f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = if (selectedKey == NutrientKey.COST) "سعر الكيلو النهائي:" else "النسبة الدقيقة النهائية:",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = selectedKey.accentColor,
                                            )
                                            Text(
                                                text = finalText,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = selectedKey.accentColor,
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "مساهمة كل مادة في ${selectedKey.labelAr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                NutrientContributionChart(
                                    breakdown = breakdown,
                                    currencySymbol = state.currencySymbol,
                                )
                            }
                        }
                    }
                }

                // Target Profile Comparison Card
                item {
                    val target = state.selectedTarget
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrackChanges,
                                    contentDescription = "مقارنة بالهدف",
                                    tint = MaterialTheme.colorScheme.secondary,
                                )
                                Column {
                                    Text(
                                        text = "مقارنة بالاحتياج المستهدف",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = target.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FeedCatalog.targetProfiles.forEach { profile ->
                                    FilterChip(
                                        selected = state.selectedTargetId == profile.id,
                                        onClick = { onSelectTargetProfile(profile.id) },
                                        label = { Text(profile.name) },
                                    )
                                }
                            }

                            TargetProgressRow("البروتين الخام", summary.proteinPct, target.protein, "%", 2)
                            TargetProgressRow("الطاقة الاستقلابية", summary.energyKcal, target.energy, " ك.سعرة", 0)
                            TargetProgressRow("الألياف الخام", summary.fiberPct, target.fiber, "%", 2)
                            TargetProgressRow("الدهون الخام", summary.fatPct, target.fat, "%", 2)
                            TargetProgressRow("الكالسيوم", summary.calciumPct, target.calcium, "%", 2)
                            TargetProgressRow("الفوسفور", summary.phosphorusPct, target.phosphorus, "%", 2)
                        }
                    }
                }

                // Share formatted report button
                item {
                    Button(
                        onClick = onShareReport,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("share_report_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("مشاركة التقرير الكامل والتكلفة")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExactValueTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            maxLines = 1,
        )
    }
}

@Composable
private fun TargetProgressRow(
    label: String,
    actual: Double,
    range: NutrientRange,
    unit: String,
    decimals: Int,
) {
    val status = range.statusFor(actual)
    val (statusColor, statusBg) = when (status) {
        RangeStatus.OPTIMAL -> StatusGood to StatusGoodBg
        RangeStatus.LOW -> StatusLow to StatusLowBg
        RangeStatus.HIGH -> StatusWarn to StatusWarnBg
    }
    val progress = (actual / range.max.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(statusBg)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = status.labelAr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = statusColor,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "النتيجة: ${FormatUtils.decimal(actual, decimals)}$unit",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "الموصى به: ${FormatUtils.decimal(range.min, decimals)} - ${FormatUtils.decimal(range.max, decimals)}$unit",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
        )
    }
}
