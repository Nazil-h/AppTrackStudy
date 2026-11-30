package com.apptrackstudy.ui.track.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Timer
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.StudyTask
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens

/**
 * Baris checklist Task (Materi Inti) ringan untuk virtualisasi LazyColumn tanpa alokasi animasi per baris.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskItemView(
    task: StudyTask,
    accentColor: Color,
    onToggleDone: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onStartTimerClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    var showMenu by remember { mutableStateOf(false) }

    val textColor = if (task.isDone) {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ControlShape)
            .combinedClickable(
                onClick = { onToggleDone(!task.isDone) },
                onLongClick = { showMenu = true }
            )
            .padding(vertical = StudyTokens.Space4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.isDone,
            onCheckedChange = onToggleDone,
            colors = CheckboxDefaults.colors(
                checkedColor = accentColor,
                checkmarkColor = Color.White,
                uncheckedColor = studyColors.mutedText
            ),
            modifier = Modifier.size(36.dp)
        )

        Spacer(modifier = Modifier.width(StudyTokens.Space8))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = StudyTokens.Space4)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    fontWeight = if (task.isDone) FontWeight.Normal else FontWeight.Medium
                ),
                color = textColor
            )
        }

        IconButton(
            onClick = onStartTimerClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = "Mulai timer untuk ${task.title}",
                tint = if (task.isDone) {
                    studyColors.mutedText.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(StudyTokens.IconSize)
            )
        }

        Box {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "Menu opsi materi",
                    tint = studyColors.mutedText,
                    modifier = Modifier.size(StudyTokens.IconSize)
                )
            }

            if (showMenu) {
                DropdownMenu(
                    expanded = true,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Mulai timer fokus") },
                        onClick = {
                            showMenu = false
                            onStartTimerClick()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(StudyTokens.IconSize)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit materi") },
                        onClick = {
                            showMenu = false
                            onEditClick()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(StudyTokens.IconSize)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Hapus materi", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            showMenu = false
                            onDeleteClick()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(StudyTokens.IconSize)
                            )
                        }
                    )
                }
            }
        }
    }
}
