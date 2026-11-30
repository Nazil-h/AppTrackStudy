package com.apptrackstudy.ui.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.StudyStats
import com.apptrackstudy.ui.theme.AppTrackStudyTheme
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular

/**
 * Ringkasan metrik belajar terstruktur dalam satu buku catatan angka tabular tanpa ikon dekoratif.
 */
@Composable
fun StatCardsSection(
    stats: StudyStats,
    onTimeAssignments: Int = 0,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Statistik belajar",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = StudyTokens.Space8)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = CardShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                StatPairRow(
                    leftLabel = "Progres total",
                    leftValue = "${stats.overallProgressPercentage.toInt()}%",
                    leftMeta = "${stats.completedTasks} dari ${stats.totalTasks} materi",
                    leftAccent = true,
                    rightLabel = "Streak belajar",
                    rightValue = "${stats.streakDays} hari",
                    rightMeta = "Aktif berturut-turut"
                )

                HorizontalDivider(
                    color = studyColors.hairline,
                    thickness = StudyTokens.HairlineThickness
                )

                StatPairRow(
                    leftLabel = "Materi selesai",
                    leftValue = stats.completedTasks.toString(),
                    leftMeta = "Checklist tuntas",
                    rightLabel = "Total materi",
                    rightValue = stats.totalTasks.toString(),
                    rightMeta = "Semua mata kuliah"
                )

                HorizontalDivider(
                    color = studyColors.hairline,
                    thickness = StudyTokens.HairlineThickness
                )

                StatPairRow(
                    leftLabel = "Mata kuliah",
                    leftValue = stats.totalSubjects.toString(),
                    leftMeta = "Terdaftar aktif",
                    rightLabel = "Tugas tepat waktu",
                    rightValue = onTimeAssignments.toString(),
                    rightMeta = "Selesai sebelum batas"
                )
            }
        }
    }
}

@Composable
private fun StatPairRow(
    leftLabel: String,
    leftValue: String,
    leftMeta: String,
    rightLabel: String,
    rightValue: String,
    rightMeta: String,
    leftAccent: Boolean = false
) {
    val studyColors = LocalStudyColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        StatCell(
            label = leftLabel,
            value = leftValue,
            meta = leftMeta,
            useAccent = leftAccent,
            modifier = Modifier.weight(1f)
        )

        VerticalDivider(
            color = studyColors.hairline,
            thickness = StudyTokens.HairlineThickness,
            modifier = Modifier.fillMaxHeight()
        )

        StatCell(
            label = rightLabel,
            value = rightValue,
            meta = rightMeta,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    meta: String,
    modifier: Modifier = Modifier,
    useAccent: Boolean = false
) {
    Column(
        modifier = modifier.padding(StudyTokens.Space16)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(StudyTokens.Space4))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.tabular(),
            fontWeight = FontWeight.Medium,
            color = if (useAccent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(StudyTokens.Space4))
        Text(
            text = meta,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = LocalStudyColors.current.mutedText,
            maxLines = 1
        )
    }
}

@Preview(name = "Stat Cards Light", showBackground = true)
@Composable
private fun StatCardsSectionPreviewLight() {
    val sampleStats = StudyStats(
        totalTasks = 24,
        completedTasks = 16,
        totalSubjects = 4,
        completedToday = 5,
        streakDays = 7
    )

    AppTrackStudyTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            StatCardsSection(stats = sampleStats, onTimeAssignments = 3)
        }
    }
}
