package com.apptrackstudy.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.StudyTask
import com.apptrackstudy.domain.model.SubTopic
import com.apptrackstudy.domain.model.SubTopicProgress
import com.apptrackstudy.domain.model.Subject
import com.apptrackstudy.domain.model.SubjectProgress
import com.apptrackstudy.ui.components.ProgressBarWithPercentage
import com.apptrackstudy.ui.components.leftIndexStrip
import com.apptrackstudy.ui.theme.AppTrackStudyTheme
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.getSubjectColor
import com.apptrackstudy.ui.theme.subjectIconForKey

/**
 * Kartu ringkasan Subject pada tab Beranda dengan signature 3dp index tab.
 */
@Composable
fun SubjectSummaryCard(
    subjectProgress: SubjectProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subject = subjectProgress.subject
    val accentColor = getSubjectColor(subject.colorIndex)
    val studyColors = LocalStudyColors.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .clickable(onClick = onClick),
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
                .leftIndexStrip(accentColor)
                .padding(start = StudyTokens.IndexStripWidth)
                .padding(StudyTokens.Space16)
        ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(StudyTokens.IconBoxSize)
                            .clip(ControlShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = subjectIconForKey(subject.emoji),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(StudyTokens.IconSize)
                        )
                    }

                    Spacer(modifier = Modifier.width(StudyTokens.Space12))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (subjectProgress.isCompleted) "Selesai" else "${subjectProgress.subTopics.size} sub-materi",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (subjectProgress.isCompleted) studyColors.positive else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Buka di Peta Belajar",
                        tint = studyColors.mutedText,
                        modifier = Modifier.size(StudyTokens.IconSize)
                    )
                }

                Spacer(modifier = Modifier.height(StudyTokens.Space12))

                ProgressBarWithPercentage(
                    progressPercentage = subjectProgress.progressPercentage,
                    completedTasks = subjectProgress.completedTasksCount,
                    totalTasks = subjectProgress.totalTasksCount,
                    accentColor = accentColor,
                    trackHeight = 4.dp,
                    showCountText = true
                )
        }
    }
}

@Preview(name = "Subject Summary Light", showBackground = true)
@Composable
private fun SubjectSummaryCardPreviewLight() {
    val sampleProgress = SubjectProgress(
        subject = Subject(
            id = 1,
            title = "Kalkulus Lanjut",
            emoji = "📐",
            colorIndex = 1
        ),
        subTopics = listOf(
            SubTopicProgress(
                subTopic = SubTopic(id = 1, subjectId = 1, title = "Bab 1: Limit"),
                tasks = listOf(
                    StudyTask(id = 1, subTopicId = 1, title = "Materi 1", isDone = true),
                    StudyTask(id = 2, subTopicId = 1, title = "Materi 2", isDone = true),
                    StudyTask(id = 3, subTopicId = 1, title = "Materi 3", isDone = false)
                )
            )
        )
    )

    AppTrackStudyTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            SubjectSummaryCard(
                subjectProgress = sampleProgress,
                onClick = {}
            )
        }
    }
}

@Preview(name = "Subject Summary Dark", showBackground = true)
@Composable
private fun SubjectSummaryCardPreviewDark() {
    val sampleProgress = SubjectProgress(
        subject = Subject(
            id = 2,
            title = "Pemrograman Kotlin",
            emoji = "💻",
            colorIndex = 0
        ),
        subTopics = listOf(
            SubTopicProgress(
                subTopic = SubTopic(id = 2, subjectId = 2, title = "Coroutines"),
                tasks = listOf(
                    StudyTask(id = 4, subTopicId = 2, title = "Flow", isDone = true),
                    StudyTask(id = 5, subTopicId = 2, title = "StateFlow", isDone = true)
                )
            )
        )
    )

    AppTrackStudyTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            SubjectSummaryCard(
                subjectProgress = sampleProgress,
                onClick = {}
            )
        }
    }
}
