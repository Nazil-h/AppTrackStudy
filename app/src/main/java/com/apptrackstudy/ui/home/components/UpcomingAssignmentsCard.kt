package com.apptrackstudy.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.Assignment
import com.apptrackstudy.domain.util.AssignmentReminderCalculator
import com.apptrackstudy.ui.theme.AppTrackStudyTheme
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular
import java.util.concurrent.TimeUnit

/**
 * Kartu ringkasan "Deadline terdekat" (maks 3 tugas) di tab Beranda.
 */
@Composable
fun UpcomingAssignmentsCard(
    assignments: List<Assignment>,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Deadline terdekat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier
                        .clip(ControlShape)
                        .clickable(onClick = onViewAllClick)
                        .padding(horizontal = StudyTokens.Space8, vertical = StudyTokens.Space4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lihat semua",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(StudyTokens.Space4))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space12))

            if (assignments.isEmpty()) {
                Text(
                    text = "Tidak ada tugas dengan tenggat waktu dekat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = StudyTokens.Space4)
                )
            } else {
                val now = remember(assignments) { System.currentTimeMillis() }
                Column(modifier = Modifier.fillMaxWidth()) {
                    assignments.take(3).forEachIndexed { index, assignment ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = studyColors.hairline,
                                thickness = StudyTokens.HairlineThickness
                            )
                        }
                        UpcomingAssignmentItem(
                            assignment = assignment,
                            now = now,
                            onClick = onViewAllClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingAssignmentItem(
    assignment: Assignment,
    now: Long,
    onClick: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    val remainingMillis = assignment.deadline - now
    val isOverdue = remainingMillis < 0
    val isUrgent = remainingMillis in 0..TimeUnit.HOURS.toMillis(24)

    val remainingText = remember(assignment.deadline, now) {
        AssignmentReminderCalculator.formatRemainingTime(assignment.deadline, now)
    }

    val statusColor = when {
        isOverdue -> studyColors.negative
        isUrgent -> studyColors.warning
        else -> MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ControlShape)
            .clickable(onClick = onClick)
            .drawBehind {
                val stripWidthPx = StudyTokens.IndexStripWidth.toPx()
                val verticalInset = StudyTokens.Space12.toPx()
                val barHeight = (size.height - verticalInset * 2f).coerceAtLeast(0f)
                if (barHeight > 0f) {
                    val corner = CornerRadius(stripWidthPx / 2f, stripWidthPx / 2f)
                    drawRoundRect(
                        color = statusColor,
                        topLeft = Offset(0f, verticalInset),
                        size = Size(stripWidthPx, barHeight),
                        cornerRadius = corner
                    )
                }
            }
            .padding(
                start = StudyTokens.IndexStripWidth + StudyTokens.Space12,
                top = StudyTokens.Space12,
                bottom = StudyTokens.Space12
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = assignment.title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(StudyTokens.Space12))

        Text(
            text = remainingText,
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = statusColor
        )
    }
}

@Preview(name = "Upcoming Assignments Light", showBackground = true)
@Composable
private fun UpcomingAssignmentsPreviewLight() {
    val sample = listOf(
        Assignment(id = 1, title = "Laporan Praktikum Fisika", deadline = System.currentTimeMillis() + 3600000 * 5),
        Assignment(id = 2, title = "Makalah Metodologi Penelitian", deadline = System.currentTimeMillis() + 3600000 * 36)
    )

    AppTrackStudyTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            UpcomingAssignmentsCard(assignments = sample, onViewAllClick = {})
        }
    }
}
