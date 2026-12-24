package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FeedCategory
import com.example.model.FeedIngredient
import com.example.model.NutrientBreakdown
import com.example.model.NutrientKey
import com.example.model.RationSummary
import com.example.ui.theme.CostGreen
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.FieldGreenDark
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldLight
import com.example.ui.theme.SlateFatBlue
import com.example.ui.theme.TerracottaFiber
import com.example.util.FormatUtils

fun categoryIcon(category: FeedCategory): ImageVector = when (category) {
    FeedCategory.ENERGY -> Icons.Rounded.Bolt
    FeedCategory.PROTEIN -> Icons.Rounded.Grain
    FeedCategory.FIBER -> Icons.Rounded.Eco
    FeedCategory.MINERALS -> Icons.Rounded.Science
    FeedCategory.CUSTOM -> Icons.Rounded.Opacity
}

@Composable
fun RationHeroSummaryCard(
    rationName: String,
    summary: RationSummary,
    ingredientsCount: Int,
    currencySymbol: String,
    onCurrencyClick: () -> Unit,
    onScaleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_feed_banner_1797901207991),
                contentDescription = "صورة مكونات العلف",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            // Deep emerald agricultural overlay scrim for razor-sharp Arabic contrast
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                FieldGreenDark.copy(alpha = 0.88f),
                                FieldGreen.copy(alpha = 0.90f),
                                FieldGreenDark.copy(alpha = 0.95f),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rationName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "$ingredientsCount مواد علفية • متوسط موزون دقيق",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                        )
                    }
                    Surface(
                        onClick = onScaleClick,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hero_scale_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Scale,
                                contentDescription = "الوزن الكلي",
                                tint = HarvestGoldLight,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${FormatUtils.weight(summary.totalWeightKg)} كجم",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4 primary exact percentages
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroMetricPill(
                        label = "البروتين",
                        value = FormatUtils.percent(summary.proteinPct),
                        accent = Color(0xFF9BE7B1),
                        modifier = Modifier.weight(1f),
                    )
                    HeroMetricPill(
                        label = "الطاقة",
                        value = FormatUtils.energy(summary.energyKcal),
                        unitHint = "ك.سعرة",
                        accent = HarvestGoldLight,
                        modifier = Modifier.weight(1f),
                    )
                    HeroMetricPill(
                        label = "الألياف",
                        value = FormatUtils.percent(summary.fiberPct),
                        accent = Color(0xFFF3B398),
                        modifier = Modifier.weight(1f),
                    )
                    HeroMetricPill(
                        label = "الدهون",
                        value = FormatUtils.percent(summary.fatPct),
                        accent = Color(0xFFA0D8F5),
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Highlighted Economic Cost Summary Strip
                Surface(
                    onClick = onCurrencyClick,
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, HarvestGoldLight.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_cost_strip"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(HarvestGoldLight.copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Payments,
                                    contentDescription = "التكلفة الاقتصادية",
                                    tint = HarvestGoldLight,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "إجمالي تكلفة الوجبة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.80f),
                                )
                                Text(
                                    text = "${FormatUtils.money(summary.totalBatchCost)} $currencySymbol",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "سعر الكيلو النهائي",
                                style = MaterialTheme.typography.labelSmall,
                                color = HarvestGoldLight,
                            )
                            Text(
                                text = "${FormatUtils.money(summary.costPerKg)} $currencySymbol/كجم",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = HarvestGoldLight,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    unitHint: String? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.11f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
            ),
            color = accent,
            maxLines = 1,
        )
        if (unitHint != null) {
            Text(
                text = unitHint,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color.White.copy(alpha = 0.70f),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun CompositionStackedBar(
    ingredients: List<FeedIngredient>,
    totalWeightKg: Double,
    modifier: Modifier = Modifier,
) {
    if (ingredients.isEmpty() || totalWeightKg <= 0.0) return

    val active = ingredients.filter { it.weightKg > 0.0 }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "توزيع الأوزان في الخلطة",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "100% = ${FormatUtils.weight(totalWeightKg)} كجم",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            var currentX = 0f
            val totalWidth = size.width
            active.forEachIndexed { index, ing ->
                val segWidth = ((ing.weightKg / totalWeightKg) * totalWidth).toFloat()
                val color = ing.category.accentColor.copy(
                    alpha = (1f - (index % 3) * 0.14f).coerceAtLeast(0.55f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(currentX, 0f),
                    size = Size((segWidth - 2f).coerceAtLeast(1f), size.height),
                    cornerRadius = CornerRadius(4f, 4f),
                )
                currentX += segWidth
            }
        }
    }
}

@Composable
fun IngredientItemCard(
    ingredient: FeedIngredient,
    totalWeightKg: Double,
    currencySymbol: String,
    onIncreaseWeight: () -> Unit,
    onDecreaseWeight: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sharePct = if (totalWeightKg > 0.0) (ingredient.weightKg / totalWeightKg) * 100.0 else 0.0
    val accent = ingredient.category.accentColor

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("ingredient_card_${ingredient.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = categoryIcon(ingredient.category),
                        contentDescription = ingredient.category.labelAr,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ingredient.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = ingredient.category.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                        )
                        Text(
                            text = "${FormatUtils.decimal(sharePct, 1)}% من الخلطة",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_ingredient_${ingredient.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "تعديل المادة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_ingredient_${ingredient.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "حذف المادة",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compact nutrient badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                NutrientChip("بروتين", "${FormatUtils.decimal(ingredient.proteinPct, 1)}%", FieldGreen, Modifier.weight(1f))
                NutrientChip("طاقة", FormatUtils.energy(ingredient.energyKcal), HarvestGold, Modifier.weight(1f))
                NutrientChip("ألياف", "${FormatUtils.decimal(ingredient.fiberPct, 1)}%", TerracottaFiber, Modifier.weight(1f))
                NutrientChip("دهون", "${FormatUtils.decimal(ingredient.fatPct, 1)}%", SlateFatBlue, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Bottom row: Economic cost summary + Weight Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (ingredient.pricePerKg > 0.0) {
                            "${FormatUtils.money(ingredient.pricePerKg)} $currencySymbol/كجم"
                        } else {
                            "اضغط لإدخال السعر"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ingredient.pricePerKg > 0.0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = if (ingredient.pricePerKg > 0.0) {
                            "التكلفة: ${FormatUtils.money(ingredient.lineCost)} $currencySymbol"
                        } else {
                            "التكلفة: —"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = CostGreen,
                    )
                }

                // Weight Stepper with full 48.dp touch targets
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                ) {
                    IconButton(
                        onClick = onDecreaseWeight,
                        modifier = Modifier.testTag("dec_weight_${ingredient.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Remove,
                            contentDescription = "تقليل الوزن",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "${FormatUtils.weight(ingredient.weightKg)} كجم",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    IconButton(
                        onClick = onIncreaseWeight,
                        modifier = Modifier.testTag("inc_weight_${ingredient.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "زيادة الوزن",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NutrientChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.09f))
            .padding(vertical = 5.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
fun EconomicCostCard(
    summary: RationSummary,
    currencySymbol: String,
    onCurrencyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CostGreen.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CostGreen.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Payments,
                            contentDescription = "التكلفة الاقتصادية",
                            tint = CostGreen,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "التحليل الاقتصادي للتكلفة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "مجموع (الوزن × سعر الكيلو لكل مادة)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    onClick = onCurrencyClick,
                    shape = RoundedCornerShape(50),
                    color = CostGreen.copy(alpha = 0.12f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("change_currency_button"),
                ) {
                    Text(
                        text = "العملة: $currencySymbol",
                        style = MaterialTheme.typography.labelMedium,
                        color = CostGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CostStatBox(
                    title = "إجمالي الوجبة",
                    value = FormatUtils.money(summary.totalBatchCost),
                    subtitle = "$currencySymbol / ${FormatUtils.weight(summary.totalWeightKg)} كجم",
                    accent = CostGreen,
                    highlighted = true,
                    modifier = Modifier.weight(1f),
                )
                CostStatBox(
                    title = "سعر الكيلو النهائي",
                    value = FormatUtils.money(summary.costPerKg),
                    subtitle = "$currencySymbol / كجم",
                    accent = HarvestGold,
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                )
                CostStatBox(
                    title = "تكلفة الطن",
                    value = FormatUtils.energy(summary.costPerTon),
                    subtitle = "$currencySymbol / طن",
                    accent = SlateFatBlue,
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CostStatBox(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            maxLines = 1,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
fun NutrientContributionChart(
    breakdown: NutrientBreakdown,
    currencySymbol: String,
    modifier: Modifier = Modifier,
) {
    val lines = breakdown.lines
        .filter { it.weightedContribution > 0.0 }
        .sortedByDescending { it.weightedContribution }
    if (lines.isEmpty()) return

    val maxVal = lines.maxOf { it.weightedContribution }.coerceAtLeast(1.0)
    val accent = breakdown.key.accentColor

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        lines.forEach { line ->
            val fraction = (line.weightedContribution / maxVal).toFloat().coerceIn(0.02f, 1f)
            val contribLabel = if (breakdown.key.isCurrency) {
                "${FormatUtils.money(line.weightedContribution)} $currencySymbol"
            } else {
                FormatUtils.decimal(line.weightedContribution, if (breakdown.key == NutrientKey.ENERGY) 0 else 1)
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = line.ingredientName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$contribLabel (${FormatUtils.decimal(line.shareOfResultPct, 1)}%)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset.Zero,
                        size = Size(size.width * fraction, size.height),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    )
                }
            }
        }
    }
}
