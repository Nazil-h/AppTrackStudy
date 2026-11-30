package com.apptrackstudy.ui.track.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.StudyTask
import com.apptrackstudy.domain.model.SubTopicProgress
import com.apptrackstudy.ui.components.ProgressBarWithPercentage
import com.apptrackstudy.ui.components.SlicePosition
import com.apptrackstudy.ui.components.cardSliceShell
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.getSubjectColor
import com.apptrackstudy.ui.theme.tabular

/**
 * Pembungkus bersama segmen SubTopic di dalam bingkai kartu Subject induk.
 */
@Composable
private fun SubTopicSliceShell(
    position: SlicePosition,
    accentColor: Color,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val studyColors = LocalStudyColors.current
    SubjectSliceShell(
        position = SlicePosition.MIDDLE,
        accentColor = accentColor,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = StudyTokens.Space12,
                    end = StudyTokens.Space12,
                    top = topPadding,
                    bottom = bottomPadding
                )
                .cardSliceShell(
                    position = position,
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                    borderColor = studyColors.hairline,
                    cornerRadius = 12.dp
                ),
            content = content
        )
    }
}

/**
 * Segmen header SubTopic (Sub-materi).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SubTopicHeaderSlice(
    subTopicProgress: SubTopicProgress,
    colorIndex: Int,
    isExpanded: Boolean,
    isFirst: Boolean,
    onToggleExpand: () -> Unit,
    onAddTaskClick: () -> Unit,
    onEditSubTopicClick: () -> Unit,
    onDeleteSubTopicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subTopic = subTopicProgress.subTopic
    val accentColor = getSubjectColor(colorIndex)
    val studyColors = LocalStudyColors.current
    var showMenu by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = StudyTokens.MotionFastMs, easing = StudyTokens.EaseOut),
        label = "arrowRotationSubTopic"
    )

    SubTopicSliceShell(
        position = if (isExpanded) SlicePosition.TOP else SlicePosition.SINGLE,
        accentColor = accentColor,
        topPadding = if (isFirst) StudyTokens.Space8 else StudyTokens.Space4,
        bottomPadding = if (isExpanded) 0.dp else StudyTokens.Space4,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onToggleExpand,
                    onLongClick = { showMenu = true }
                )
                .padding(
                    start = StudyTokens.Space12,
                    end = StudyTokens.Space4,
                    top = StudyTokens.Space8,
                    bottom = StudyTokens.Space8
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )

            Spacer(modifier = Modifier.width(StudyTokens.Space12))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subTopic.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subTopicProgress.totalTasksCount > 0) {
                    Text(
                        text = "${subTopicProgress.completedTasksCount}/${subTopicProgress.totalTasksCount} selesai (${subTopicProgress.progressPercentage.toInt()}%)",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = if (subTopicProgress.isCompleted) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onToggleExpand,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "Tutup sub-materi" else "Buka sub-materi",
                    tint = studyColors.mutedText,
                    modifier = Modifier
                        .size(StudyTokens.IconSize)
                        .rotate(arrowRotation)
                )
            }

            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Menu opsi sub-materi",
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
                            text = { Text("Tambah materi inti") },
                            onClick = {
                                showMenu = false
                                onAddTaskClick()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(StudyTokens.IconSize)
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Edit sub-materi") },
                            onClick = {
                                showMenu = false
                                onEditSubTopicClick()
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
                            text = { Text("Hapus sub-materi", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                showMenu = false
                                onDeleteSubTopicClick()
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
}

/**
 * Segmen progress bar & garis pemisah sebelum daftar task SubTopic.
 */
@Composable
fun SubTopicProgressSlice(
    subTopicProgress: SubTopicProgress,
    colorIndex: Int,
    modifier: Modifier = Modifier
) {
    val accentColor = getSubjectColor(colorIndex)
    val studyColors = LocalStudyColors.current

    SubTopicSliceShell(
        position = SlicePosition.MIDDLE,
        accentColor = accentColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudyTokens.Space12)
        ) {
            ProgressBarWithPercentage(
                progressPercentage = subTopicProgress.progressPercentage,
                completedTasks = subTopicProgress.completedTasksCount,
                totalTasks = subTopicProgress.totalTasksCount,
                accentColor = accentColor,
                trackHeight = 4.dp,
                showCountText = false,
                modifier = Modifier.padding(vertical = StudyTokens.Space4)
            )
            Spacer(modifier = Modifier.height(StudyTokens.Space4))
            HorizontalDivider(
                color = studyColors.hairline,
                thickness = StudyTokens.HairlineThickness
            )
            Spacer(modifier = Modifier.height(StudyTokens.Space4))
        }
    }
}

/**
 * Segmen baris tunggal Task (Materi Inti) di dalam LazyColumn ter-flatten dengan garis tree 1dp.
 */
@Composable
fun SubTopicTaskSlice(
    task: StudyTask,
    colorIndex: Int,
    onToggleDone: (Boolean) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onStartTimerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = getSubjectColor(colorIndex)
    val studyColors = LocalStudyColors.current
    val guideColor = studyColors.hairline

    SubTopicSliceShell(
        position = SlicePosition.MIDDLE,
        accentColor = accentColor,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudyTokens.Space12)
                .drawBehind {
                    val lineX = StudyTokens.Space8.toPx()
                    val strokePx = StudyTokens.HairlineThickness.toPx()
                    drawLine(
                        color = guideColor,
                        start = Offset(lineX, 0f),
                        end = Offset(lineX, size.height),
                        strokeWidth = strokePx
                    )
                }
                .padding(start = StudyTokens.Space16)
        ) {
            TaskItemView(
                task = task,
                accentColor = accentColor,
                onToggleDone = onToggleDone,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
                onStartTimerClick = onStartTimerClick
            )
        }
    }
}

/**
 * Segmen pemberitahuan saat SubTopic belum memiliki checklist materi inti.
 */
@Composable
fun SubTopicEmptySlice(
    colorIndex: Int,
    modifier: Modifier = Modifier
) {
    val accentColor = getSubjectColor(colorIndex)

    SubTopicSliceShell(
        position = SlicePosition.MIDDLE,
        accentColor = accentColor,
        modifier = modifier
    ) {
        Text(
            text = "Belum ada checklist materi inti.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = StudyTokens.Space12, vertical = StudyTokens.Space8)
        )
    }
}

/**
 * Footer SubTopic berisi tombol tambah materi dan penutup bingkai sub-panel bagian bawah.
 */
@Composable
fun SubTopicFooterSlice(
    colorIndex: Int,
    onAddTaskClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = getSubjectColor(colorIndex)

    SubTopicSliceShell(
        position = SlicePosition.BOTTOM,
        accentColor = accentColor,
        bottomPadding = StudyTokens.Space4,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = StudyTokens.Space12,
                    end = StudyTokens.Space12,
                    bottom = StudyTokens.Space8
                ),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onAddTaskClick,
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(StudyTokens.Space4))
                Text(
                    text = "Tambah materi",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
