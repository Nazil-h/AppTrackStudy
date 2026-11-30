package com.apptrackstudy.ui.track.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.SubjectProgress
import com.apptrackstudy.ui.components.ProgressBarWithPercentage
import com.apptrackstudy.ui.components.SlicePosition
import com.apptrackstudy.ui.components.cardSliceShell
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.getSubjectColor
import com.apptrackstudy.ui.theme.subjectIconForKey
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SubjectTargetDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"))

/**
 * Shell luar bersama untuk semua segmen kartu Subject di dalam LazyColumn ter-flatten.
 */
@Composable
internal fun SubjectSliceShell(
    position: SlicePosition,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val studyColors = LocalStudyColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .cardSliceShell(
                position = position,
                backgroundColor = MaterialTheme.colorScheme.surface,
                borderColor = studyColors.hairline,
                cornerRadius = 16.dp,
                leftAccentColor = accentColor,
                leftAccentWidth = StudyTokens.IndexStripWidth
            )
            .padding(start = StudyTokens.IndexStripWidth),
        content = content
    )
}

/**
 * Segmen header Subject (Mata Kuliah) — tampil sebagai kartu utuh saat tertutup
 * atau bagian atas kartu bersambung saat terbuka.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SubjectHeaderSlice(
    subjectProgress: SubjectProgress,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onAddSubTopicClick: () -> Unit,
    onEditSubjectClick: () -> Unit,
    onDeleteSubjectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subject = subjectProgress.subject
    val accentColor = getSubjectColor(subject.colorIndex)
    val studyColors = LocalStudyColors.current
    var showMenu by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = StudyTokens.MotionFastMs, easing = StudyTokens.EaseOut),
        label = "arrowRotationSubject"
    )

    val outerSpacingModifier = if (isExpanded) {
        modifier
    } else {
        modifier.padding(bottom = StudyTokens.Space12)
    }

    SubjectSliceShell(
        position = if (isExpanded) SlicePosition.TOP else SlicePosition.SINGLE,
        accentColor = accentColor,
        modifier = outerSpacingModifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = onToggleExpand,
                        onLongClick = { showMenu = true }
                    )
                    .padding(
                        start = StudyTokens.Space16,
                        end = StudyTokens.Space8,
                        top = StudyTokens.Space16,
                        bottom = StudyTokens.Space12
                    ),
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

                    if (subject.targetDate != null) {
                        val formattedDate = remember(subject.targetDate) {
                            Instant.ofEpochMilli(subject.targetDate)
                                .atZone(ZoneId.systemDefault())
                                .format(SubjectTargetDateFormatter)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = StudyTokens.Space4)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = studyColors.mutedText,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(StudyTokens.Space4))
                            Text(
                                text = "Target: $formattedDate",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = if (isExpanded) "Tutup mata kuliah" else "Buka mata kuliah",
                        tint = studyColors.mutedText,
                        modifier = Modifier
                            .size(20.dp)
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
                            contentDescription = "Menu opsi",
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
                                text = { Text("Tambah sub-materi") },
                                onClick = {
                                    showMenu = false
                                    onAddSubTopicClick()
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
                                text = { Text("Edit mata kuliah") },
                                onClick = {
                                    showMenu = false
                                    onEditSubjectClick()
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
                                text = { Text("Hapus mata kuliah", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showMenu = false
                                    onDeleteSubjectClick()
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

            ProgressBarWithPercentage(
                progressPercentage = subjectProgress.progressPercentage,
                completedTasks = subjectProgress.completedTasksCount,
                totalTasks = subjectProgress.totalTasksCount,
                accentColor = accentColor,
                trackHeight = 4.dp,
                modifier = Modifier.padding(
                    start = StudyTokens.Space16,
                    end = StudyTokens.Space16,
                    bottom = StudyTokens.Space16
                )
            )

            if (isExpanded) {
                HorizontalDivider(
                    color = studyColors.hairline,
                    thickness = StudyTokens.HairlineThickness,
                    modifier = Modifier.padding(horizontal = StudyTokens.Space12)
                )
            }
        }
    }
}

/**
 * Pemberitahuan kosong saat Subject dibuka dan belum memiliki sub-materi.
 */
@Composable
fun SubjectEmptyNoticeSlice(
    colorIndex: Int,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val accentColor = getSubjectColor(colorIndex)

    SubjectSliceShell(
        position = SlicePosition.MIDDLE,
        accentColor = accentColor,
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudyTokens.Space12, vertical = StudyTokens.Space8),
            shape = InnerCardShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline)
        ) {
            Text(
                text = "Belum ada sub-materi. Tambahkan sub-materi pertama di bawah.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(StudyTokens.Space12)
            )
        }
    }
}

/**
 * Footer Subject berisi tombol tambah sub-materi dan penutup bingkai kartu bagian bawah.
 */
@Composable
fun SubjectFooterSlice(
    colorIndex: Int,
    onAddSubTopicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val accentColor = getSubjectColor(colorIndex)

    SubjectSliceShell(
        position = SlicePosition.BOTTOM,
        accentColor = accentColor,
        modifier = modifier.padding(bottom = StudyTokens.Space12)
    ) {
        OutlinedButton(
            onClick = onAddSubTopicClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = StudyTokens.Space12,
                    end = StudyTokens.Space12,
                    top = StudyTokens.Space4,
                    bottom = StudyTokens.Space12
                )
                .height(40.dp),
            shape = ControlShape,
            border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(StudyTokens.Space8))
            Text(
                text = "Tambah sub-materi",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
