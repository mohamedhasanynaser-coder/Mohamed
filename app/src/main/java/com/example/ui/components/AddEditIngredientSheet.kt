package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FeedCatalog
import com.example.model.FeedCategory
import com.example.model.FeedIngredient
import com.example.ui.theme.CostGreen
import com.example.util.FormatUtils
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditIngredientSheet(
    initialIngredient: FeedIngredient?,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (FeedIngredient) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(initialIngredient) { mutableStateOf(initialIngredient?.name ?: "") }
    var category by remember(initialIngredient) { mutableStateOf(initialIngredient?.category ?: FeedCategory.ENERGY) }
    var weightText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.weightKg, 2).trimEnd('0').trimEnd('.') } ?: "10")
    }
    var priceText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { if (it.pricePerKg > 0) FormatUtils.decimal(it.pricePerKg, 2) else "" } ?: "")
    }
    var proteinText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.proteinPct, 2).trimEnd('0').trimEnd('.') } ?: "")
    }
    var fiberText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.fiberPct, 2).trimEnd('0').trimEnd('.') } ?: "")
    }
    var energyText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.energyKcal, 0) } ?: "")
    }
    var fatText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.fatPct, 2).trimEnd('0').trimEnd('.') } ?: "")
    }
    var calciumText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.calciumPct, 2).trimEnd('0').trimEnd('.') } ?: "")
    }
    var phosphorusText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.phosphorusPct, 2).trimEnd('0').trimEnd('.') } ?: "")
    }
    var moistureText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.moisturePct, 2).trimEnd('0').trimEnd('.') } ?: "10")
    }
    var ashText by remember(initialIngredient) {
        mutableStateOf(initialIngredient?.let { FormatUtils.decimal(it.ashPct, 2).trimEnd('0').trimEnd('.') } ?: "4")
    }
    var showAdvanced by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var weightError by remember { mutableStateOf(false) }

    val parsedWeight = FormatUtils.parseNumber(weightText)
    val parsedPrice = FormatUtils.parseNumber(priceText)
    val previewLineCost = parsedWeight * parsedPrice

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (initialIngredient == null) "إضافة مادة علفية جديدة" else "تعديل المادة العلفية",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("نوع / اسم المادة العلفية") },
                placeholder = { Text("مثال: ذرة صفراء، كسب صويا، شعير") },
                isError = nameError,
                supportingText = if (nameError) ({ Text("يرجى إدخال اسم المادة") }) else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ingredient_name"),
            )

            Text(
                text = "التصنيف",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FeedCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.accentColor.copy(alpha = 0.18f),
                            selectedLabelColor = cat.accentColor,
                        ),
                    )
                }
            }

            // Weight & Price per kg row (highlighted economic input!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        weightText = it
                        weightError = false
                    },
                    label = { Text("الوزن (كجم)") },
                    isError = weightError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ingredient_weight"),
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("سعر الكيلو ($currencySymbol)") },
                    placeholder = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Payments,
                            contentDescription = "سعر الكيلو",
                            tint = CostGreen,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ingredient_price"),
                )
            }

            // Live cost preview strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CostGreen.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, CostGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "تكلفة هذه المادة في الخلطة:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${FormatUtils.money(previewLineCost)} $currencySymbol",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CostGreen,
                    )
                }
            }

            Text(
                text = "النسب الغذائية الأساسية",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = proteinText,
                    onValueChange = { proteinText = it },
                    label = { Text("البروتين (%)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ingredient_protein"),
                )
                OutlinedTextField(
                    value = fiberText,
                    onValueChange = { fiberText = it },
                    label = { Text("الألياف (%)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ingredient_fiber"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = energyText,
                    onValueChange = { energyText = it },
                    label = { Text("الطاقة (ك.سعرة/كجم)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ingredient_energy"),
                )
                OutlinedTextField(
                    value = fatText,
                    onValueChange = { fatText = it },
                    label = { Text("الدهون (%)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ingredient_fat"),
                )
            }

            // Expandable Minerals & Moisture
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { showAdvanced = !showAdvanced }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "المعادن والرطوبة والرماد (اختياري)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    imageVector = if (showAdvanced) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = "عرض القيم الإضافية",
                )
            }

            AnimatedVisibility(visible = showAdvanced) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = calciumText,
                            onValueChange = { calciumText = it },
                            label = { Text("الكالسيوم (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = phosphorusText,
                            onValueChange = { phosphorusText = it },
                            label = { Text("الفوسفور (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = moistureText,
                            onValueChange = { moistureText = it },
                            label = { Text("الرطوبة (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = ashText,
                            onValueChange = { ashText = it },
                            label = { Text("الرماد (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text("إلغاء")
                }
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val w = FormatUtils.parseNumber(weightText)
                        if (trimmedName.isEmpty()) {
                            nameError = true
                            return@Button
                        }
                        if (w <= 0.0) {
                            weightError = true
                            return@Button
                        }
                        val saved = FeedIngredient(
                            id = initialIngredient?.id ?: UUID.randomUUID().toString(),
                            name = trimmedName,
                            category = category,
                            weightKg = w,
                            proteinPct = FormatUtils.parseNumber(proteinText).coerceIn(0.0, 100.0),
                            fiberPct = FormatUtils.parseNumber(fiberText).coerceIn(0.0, 100.0),
                            energyKcal = FormatUtils.parseNumber(energyText).coerceAtLeast(0.0),
                            fatPct = FormatUtils.parseNumber(fatText).coerceIn(0.0, 100.0),
                            calciumPct = FormatUtils.parseNumber(calciumText).coerceIn(0.0, 100.0),
                            phosphorusPct = FormatUtils.parseNumber(phosphorusText).coerceIn(0.0, 100.0),
                            moisturePct = FormatUtils.parseNumber(moistureText).coerceIn(0.0, 100.0),
                            ashPct = FormatUtils.parseNumber(ashText).coerceIn(0.0, 100.0),
                            pricePerKg = FormatUtils.parseNumber(priceText).coerceAtLeast(0.0),
                        )
                        onSave(saved)
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_ingredient_button"),
                ) {
                    Text(if (initialIngredient == null) "إضافة للخلطة" else "حفظ التعديلات")
                }
            }
        }
    }
}

@Composable
fun ScaleBatchDialog(
    currentWeightKg: Double,
    onDismiss: () -> Unit,
    onApplyScale: (Double) -> Unit,
) {
    var customText by remember { mutableStateOf(FormatUtils.decimal(currentWeightKg.coerceAtLeast(100.0), 0)) }
    val presets = listOf(100.0, 250.0, 500.0, 1000.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ضبط الوزن الكلي للخلطة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "سيتم تعديل أوزان جميع المواد بنفس النسبة المئوية تلقائياً مع ثبات التركيبة الدقيقة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    presets.forEach { target ->
                        OutlinedButton(
                            onClick = { onApplyScale(target) },
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = if (target == 1000.0) "1 طن" else "${target.toInt()}",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it },
                    label = { Text("وزن مخصص (كجم)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = FormatUtils.parseNumber(customText)
                    if (value > 0.0) onApplyScale(value)
                },
            ) {
                Text("تطبيق")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurrencyPickerDialog(
    currentSymbol: String,
    onDismiss: () -> Unit,
    onSelectCurrency: (String) -> Unit,
) {
    var customCurrency by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر العملة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FeedCatalog.currencies.forEach { opt ->
                        FilterChip(
                            selected = currentSymbol == opt.labelAr,
                            onClick = { onSelectCurrency(opt.labelAr) },
                            label = { Text("${opt.labelAr} • ${opt.fullNameAr}") },
                        )
                    }
                }
                OutlinedTextField(
                    value = customCurrency,
                    onValueChange = { customCurrency = it },
                    label = { Text("أو اكتب رمز عملة مخصص") },
                    placeholder = { Text("مثال: ل.س، د.ت، ر.ع") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customCurrency.isNotBlank()) onSelectCurrency(customCurrency.trim()) else onDismiss()
                },
            ) {
                Text("حسناً")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        },
    )
}
