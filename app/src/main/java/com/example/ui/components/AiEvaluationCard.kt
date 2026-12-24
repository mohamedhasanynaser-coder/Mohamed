package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiEvaluationState
import com.example.ai.RationAiEvaluation
import com.example.data.FeedCatalog
import com.example.ui.theme.CostGreen
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.StatusGood
import com.example.ui.theme.StatusGoodBg
import com.example.ui.theme.StatusLow
import com.example.ui.theme.StatusLowBg
import com.example.ui.theme.StatusWarn
import com.example.ui.theme.StatusWarnBg

@Composable
fun AiEvaluationCard(
    aiState: AiEvaluationState,
    selectedTargetId: String,
    onSelectTargetProfile: (String) -> Unit,
    onEvaluateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, FieldGreen.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FieldGreen.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "تقييم الذكاء الاصطناعي",
                            tint = FieldGreen,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "التقييم الذكي للخلطة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "يفحص التوازن ويخبرك بما ينقصها وكيف تعدّلها",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Target selector chips right inside the card for convenience
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeedCatalog.targetProfiles.forEach { profile ->
                    FilterChip(
                        selected = selectedTargetId == profile.id,
                        onClick = { onSelectTargetProfile(profile.id) },
                        label = { Text(profile.name) },
                    )
                }
            }

            when (aiState) {
                is AiEvaluationState.Idle -> {
                    Button(
                        onClick = onEvaluateClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_evaluate_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("قيّم الخلطة الآن بالذكاء الاصطناعي")
                    }
                }

                is AiEvaluationState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FieldGreen.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                color = FieldGreen,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(26.dp),
                            )
                            Column {
                                Text(
                                    text = "جاري تحليل الخلطة ومقارنتها...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FieldGreen,
                                )
                                Text(
                                    text = "يتم فحص البروتين والطاقة والألياف والمعادن والتكلفة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                is AiEvaluationState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StatusLowBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "خطأ في التقييم",
                                    tint = StatusLow,
                                )
                                Text(
                                    text = aiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusLow,
                                )
                            }
                            OutlinedButton(
                                onClick = onEvaluateClick,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("ai_retry_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("إعادة المحاولة")
                            }
                        }
                    }
                }

                is AiEvaluationState.Success -> {
                    EvaluationResultBody(
                        evaluation = aiState.evaluation,
                        onReevaluate = onEvaluateClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun EvaluationResultBody(
    evaluation: RationAiEvaluation,
    onReevaluate: () -> Unit,
) {
    val (scoreColor, scoreBg) = when {
        evaluation.score >= 80 -> StatusGood to StatusGoodBg
        evaluation.score >= 55 -> StatusWarn to StatusWarnBg
        else -> StatusLow to StatusLowBg
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Score & Verdict banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = scoreBg,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(scoreColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${evaluation.score}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                            ),
                            color = scoreColor,
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = scoreColor,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = evaluation.ratingLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = scoreColor,
                    )
                    Text(
                        text = evaluation.verdictSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        if (evaluation.deficiencies.isNotEmpty()) {
            EvaluationSectionList(
                title = "ما ينقص الخلطة أو يحتاج انتباه",
                items = evaluation.deficiencies,
                icon = Icons.Rounded.WarningAmber,
                tint = StatusLow,
                bgColor = StatusLowBg.copy(alpha = 0.55f),
            )
        }

        if (evaluation.recommendedAdjustments.isNotEmpty()) {
            EvaluationSectionList(
                title = "تعديلات عملية مقترحة",
                items = evaluation.recommendedAdjustments,
                icon = Icons.Rounded.Lightbulb,
                tint = HarvestGold,
                bgColor = HarvestGold.copy(alpha = 0.10f),
            )
        }

        if (evaluation.strengths.isNotEmpty()) {
            EvaluationSectionList(
                title = "نقاط القوة في الخلطة",
                items = evaluation.strengths,
                icon = Icons.Rounded.CheckCircle,
                tint = StatusGood,
                bgColor = StatusGoodBg.copy(alpha = 0.55f),
            )
        }

        if (evaluation.costOptimizationTip.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CostGreen.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, CostGreen.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = "نصيحة اقتصادية",
                        tint = CostGreen,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = "نصيحة لتوفير التكلفة",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CostGreen,
                        )
                        Text(
                            text = evaluation.costOptimizationTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        OutlinedButton(
            onClick = onReevaluate,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_reevaluate_button"),
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("إعادة التقييم بعد التعديلات")
        }
    }
}

@Composable
private fun EvaluationSectionList(
    title: String,
    items: List<String>,
    icon: ImageVector,
    tint: Color,
    bgColor: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
            )
        }
        items.forEach { item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = tint,
                )
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
