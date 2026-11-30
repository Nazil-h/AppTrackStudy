package com.apptrackstudy.ui.profile.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.DailyActivity
import com.apptrackstudy.ui.theme.AppTrackStudyTheme
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular

/**
 * Grafik batang aktivitas 7 hari terakhir di atas garis grid tipis dengan satu aksen untuk hari ini.
 * State animasi dibaca di fase Draw (Canvas) agar tidak memicu rekomposisi tiap frame.
 */
@Composable
fun WeeklyActivityChart(
    activities: List<DailyActivity>,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val totalThisWeek = remember(activities) { activities.sumOf { it.completedCount } }
    val maxCount = remember(activities) {
        (activities.maxOfOrNull { it.completedCount } ?: 0).coerceAtLeast(1)
    }

    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(activities) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = StudyTokens.MotionSlowMs, easing = StudyTokens.EaseOut)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(StudyTokens.Space20)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Aktivitas 7 hari terakhir",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Checklist materi selesai per hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "$totalThisWeek selesai",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space20))

            val primaryColor = MaterialTheme.colorScheme.primary
            val mutedBarColor = studyColors.mutedText.copy(alpha = 0.28f)
            val gridLineColor = studyColors.hairline

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val currentAnim = animationProgress.value
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val strokePx = 1.dp.toPx()

                    listOf(0f, canvasHeight * 0.5f, canvasHeight - strokePx).forEach { yPos ->
                        drawLine(
                            color = gridLineColor,
                            start = Offset(0f, yPos),
                            end = Offset(canvasWidth, yPos),
                            strokeWidth = strokePx
                        )
                    }

                    val barCount = activities.size.coerceAtLeast(1)
                    val slotWidth = canvasWidth / barCount
                    val barWidth = (slotWidth * 0.46f).coerceAtMost(24.dp.toPx())
                    val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                    activities.forEachIndexed { index, activity ->
                        val x = (index * slotWidth) + ((slotWidth - barWidth) / 2f)
                        val barColor = if (activity.isToday) primaryColor else mutedBarColor

                        val heightFraction = (activity.completedCount.toFloat() / maxCount.toFloat())
                            .coerceIn(0f, 1f) * currentAnim

                        val barHeight = (canvasHeight * heightFraction).coerceAtLeast(
                            if (activity.completedCount > 0) 6.dp.toPx() else 0f
                        )
                        val barTop = canvasHeight - barHeight

                        if (barHeight > 0f) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(x, barTop),
                                size = Size(barWidth, barHeight),
                                cornerRadius = corner
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space8))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                activities.forEach { activity ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (activity.completedCount > 0) "${activity.completedCount}" else "0",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            fontWeight = if (activity.isToday) FontWeight.Medium else FontWeight.Normal,
                            color = if (activity.isToday) MaterialTheme.colorScheme.primary else studyColors.mutedText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (activity.isToday) "Hari ini" else activity.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (activity.isToday) FontWeight.Medium else FontWeight.Normal,
                            color = if (activity.isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(name = "Weekly Chart Light", showBackground = true)
@Composable
private fun WeeklyActivityChartPreviewLight() {
    val now = java.time.LocalDate.now()
    val sample = listOf(
        DailyActivity(now.minusDays(6), "Sab", 1, false),
        DailyActivity(now.minusDays(5), "Min", 0, false),
        DailyActivity(now.minusDays(4), "Sen", 2, false),
        DailyActivity(now.minusDays(3), "Sel", 4, false),
        DailyActivity(now.minusDays(2), "Rab", 1, false),
        DailyActivity(now.minusDays(1), "Kam", 5, false),
        DailyActivity(now, "Jum", 3, true)
    )
    AppTrackStudyTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            WeeklyActivityChart(activities = sample)
        }
    }
}
