package com.apptrackstudy.ui.assignment.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.Assignment
import com.apptrackstudy.domain.util.AssignmentReminderCalculator
import com.apptrackstudy.ui.components.leftIndexStrip
import com.apptrackstudy.ui.theme.AppTrackStudyTheme
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

private val AssignmentDeadlineFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

/**
 * Kartu item tugas kuliah dengan penanda index status 3dp dan angka sisa waktu tabular.
 */
@Composable
fun AssignmentItemView(
    assignment: Assignment,
    onCheckedChange: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentTimeMillis: Long = remember(assignment.id, assignment.deadline, assignment.isDone) {
        System.currentTimeMillis()
    }
) {
    val studyColors = LocalStudyColors.current
    val remainingMillis = assignment.deadline - currentTimeMillis
    val isOverdue = !assignment.isDone && remainingMillis < 0
    val isUrgent = !assignment.isDone && remainingMillis in 0..TimeUnit.HOURS.toMillis(24)

    val deadlineFormatted = remember(assignment.deadline) {
        Instant.ofEpochMilli(assignment.deadline)
            .atZone(ZoneId.systemDefault())
            .format(AssignmentDeadlineFormatter)
    }
    val remainingText = remember(assignment.deadline, assignment.isDone, currentTimeMillis) {
        if (assignment.isDone) {
            "Selesai"
        } else {
            AssignmentReminderCalculator.formatRemainingTime(assignment.deadline, currentTimeMillis)
        }
    }

    var menuExpanded by remember { mutableStateOf(false) }

    val statusColor = when {
        assignment.isDone -> studyColors.hairline
        isOverdue -> studyColors.negative
        isUrgent -> studyColors.warning
        else -> MaterialTheme.colorScheme.primary
    }

    val statusTextColor = when {
        assignment.isDone -> studyColors.positive
        isOverdue -> studyColors.negative
        isUrgent -> studyColors.warning
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (assignment.isDone) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .leftIndexStrip(statusColor)
                .padding(start = StudyTokens.IndexStripWidth)
                .padding(
                    start = StudyTokens.Space8,
                    end = StudyTokens.Space4,
                    top = StudyTokens.Space12,
                    bottom = StudyTokens.Space12
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
                Checkbox(
                    checked = assignment.isDone,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        checkmarkColor = Color.White,
                        uncheckedColor = if (isOverdue) studyColors.negative else studyColors.mutedText
                    ),
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.width(StudyTokens.Space8))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = assignment.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (assignment.isDone) FontWeight.Normal else FontWeight.Medium,
                        textDecoration = if (assignment.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (assignment.isDone) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )

                    Spacer(modifier = Modifier.height(StudyTokens.Space4))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = deadlineFormatted,
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = " · ",
                            style = MaterialTheme.typography.bodySmall,
                            color = studyColors.mutedText
                        )

                        Text(
                            text = remainingText,
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = statusTextColor
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "Opsi tugas",
                            tint = studyColors.mutedText,
                            modifier = Modifier.size(StudyTokens.IconSize)
                        )
                    }

                    if (menuExpanded) {
                        DropdownMenu(
                            expanded = true,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(StudyTokens.IconSize)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onEditClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(StudyTokens.IconSize)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                }
                            )
                        }
                    }
                }
        }
    }
}

@Preview(name = "Assignment Item Light", showBackground = true)
@Composable
private fun AssignmentItemPreviewLight() {
    val sample = Assignment(
        id = 1,
        title = "Makalah Metodologi Penelitian",
        deadline = System.currentTimeMillis() + 3600000 * 18
    )
    AppTrackStudyTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            AssignmentItemView(
                assignment = sample,
                onCheckedChange = {},
                onEditClick = {},
                onDeleteClick = {}
            )
        }
    }
}
