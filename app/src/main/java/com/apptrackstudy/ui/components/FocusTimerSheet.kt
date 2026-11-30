package com.apptrackstudy.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apptrackstudy.domain.model.FocusTimerData
import com.apptrackstudy.domain.model.TimerMode
import com.apptrackstudy.domain.model.TimerStatus
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.SheetTopShape
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular

private val WorkDurationPresets = listOf(15, 20, 25, 30, 45, 60)
private val BreakDurationPresets = listOf(3, 5, 10, 15)

/**
 * Bottom Sheet Timer Fokus Pomodoro dengan angka tabular dan kontrol tenang.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusTimerSheet(
    timerData: FocusTimerData,
    onStart: (workMin: Int, breakMin: Int) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onSwitchMode: () -> Unit,
    onUpdateDurations: (workMin: Int, breakMin: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSettings by remember { mutableStateOf(false) }
    val studyColors = LocalStudyColors.current

    val accentColor = if (timerData.mode == TimerMode.WORK) {
        MaterialTheme.colorScheme.primary
    } else {
        studyColors.positive
    }

    val animatedProgress by animateFloatAsState(
        targetValue = timerData.progress,
        animationSpec = tween(durationMillis = StudyTokens.MotionMediumMs, easing = StudyTokens.EaseOut),
        label = "timerProgressAnimation"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SheetTopShape,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudyTokens.Space24)
                .padding(bottom = StudyTokens.Space32),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (timerData.mode == TimerMode.WORK) {
                            Icons.Outlined.Timer
                        } else {
                            Icons.Outlined.Coffee
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(StudyTokens.Space8))
                    Text(
                        text = timerData.mode.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row {
                    if (timerData.status == TimerStatus.IDLE) {
                        IconButton(onClick = { showSettings = !showSettings }) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Pengaturan durasi",
                                tint = if (showSettings) accentColor else studyColors.mutedText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Tutup",
                            tint = studyColors.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (!timerData.linkedTaskTitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(StudyTokens.Space12))
                Surface(
                    shape = InnerCardShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = StudyTokens.Space12, vertical = StudyTokens.Space8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Materi:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(StudyTokens.Space8))
                        Text(
                            text = timerData.linkedTaskTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space24))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(216.dp)
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(216.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    strokeWidth = 6.dp
                )

                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(216.dp),
                    color = accentColor,
                    strokeWidth = 6.dp,
                    strokeCap = StrokeCap.Round
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = timerData.formattedTime,
                        style = MaterialTheme.typography.headlineLarge.tabular().copy(
                            fontSize = 44.sp,
                            lineHeight = 48.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(StudyTokens.Space4))
                    Text(
                        text = when (timerData.status) {
                            TimerStatus.RUNNING -> "Berjalan"
                            TimerStatus.PAUSED -> "Dijeda"
                            TimerStatus.COMPLETED -> "Selesai"
                            TimerStatus.IDLE -> if (timerData.mode == TimerMode.WORK) "Siap fokus" else "Waktunya istirahat"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space24))

            AnimatedVisibility(visible = showSettings && timerData.status == TimerStatus.IDLE) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = StudyTokens.Space20)
                ) {
                    Text(
                        text = "Durasi fokus (menit)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(StudyTokens.Space8))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(StudyTokens.Space8)) {
                        items(WorkDurationPresets) { minutes ->
                            FilterChip(
                                selected = timerData.workDurationMinutes == minutes,
                                onClick = {
                                    onUpdateDurations(minutes, timerData.breakDurationMinutes)
                                },
                                shape = ControlShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                label = {
                                    Text(
                                        text = "${minutes} mnt",
                                        style = MaterialTheme.typography.labelMedium.tabular()
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(StudyTokens.Space12))

                    Text(
                        text = "Durasi istirahat (menit)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(StudyTokens.Space8))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(StudyTokens.Space8)) {
                        items(BreakDurationPresets) { minutes ->
                            FilterChip(
                                selected = timerData.breakDurationMinutes == minutes,
                                onClick = {
                                    onUpdateDurations(timerData.workDurationMinutes, minutes)
                                },
                                shape = ControlShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                label = {
                                    Text(
                                        text = "${minutes} mnt",
                                        style = MaterialTheme.typography.labelMedium.tabular()
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (timerData.status != TimerStatus.IDLE) {
                    Surface(
                        onClick = onStop,
                        modifier = Modifier.size(48.dp),
                        shape = ControlShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Reset timer",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(StudyTokens.Space16))
                }

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .clickable {
                            when (timerData.status) {
                                TimerStatus.IDLE, TimerStatus.COMPLETED -> onStart(
                                    timerData.workDurationMinutes,
                                    timerData.breakDurationMinutes
                                )
                                TimerStatus.RUNNING -> onPause()
                                TimerStatus.PAUSED -> onResume()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (timerData.status) {
                            TimerStatus.RUNNING -> Icons.Outlined.Pause
                            else -> Icons.Outlined.PlayArrow
                        },
                        contentDescription = "Mulai atau jeda",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                if (timerData.status == TimerStatus.IDLE) {
                    Spacer(modifier = Modifier.width(StudyTokens.Space16))
                    OutlinedButton(
                        onClick = onSwitchMode,
                        shape = ControlShape,
                        border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(
                            text = if (timerData.mode == TimerMode.WORK) "Mode istirahat" else "Mode fokus",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
