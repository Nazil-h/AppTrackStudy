package com.apptrackstudy.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.FocusTimerData
import com.apptrackstudy.domain.model.TimerMode
import com.apptrackstudy.domain.model.TimerStatus
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular

/**
 * Bar timer fokus ringkas di atas BottomNavBar ketika sesi fokus aktif.
 */
@Composable
fun ActiveTimerBanner(
    timerData: FocusTimerData,
    onBannerClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTimerActive = timerData.status == TimerStatus.RUNNING || timerData.status == TimerStatus.PAUSED
    val studyColors = LocalStudyColors.current

    AnimatedVisibility(
        visible = isTimerActive,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(StudyTokens.MotionMediumMs, easing = StudyTokens.EaseOut)
        ) + fadeIn(animationSpec = tween(StudyTokens.MotionMediumMs, easing = StudyTokens.EaseOut)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(StudyTokens.MotionFastMs, easing = StudyTokens.EaseOut)
        ) + fadeOut(animationSpec = tween(StudyTokens.MotionFastMs, easing = StudyTokens.EaseOut)),
        modifier = modifier
    ) {
        val accentColor = if (timerData.mode == TimerMode.WORK) {
            MaterialTheme.colorScheme.primary
        } else {
            studyColors.positive
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudyTokens.Space16, vertical = StudyTokens.Space8)
                .clip(InnerCardShape)
                .clickable(onClick = onBannerClick),
            shape = InnerCardShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .leftIndexStrip(accentColor)
                    .padding(start = StudyTokens.IndexStripWidth)
                    .padding(horizontal = StudyTokens.Space12, vertical = StudyTokens.Space8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                    Icon(
                        imageVector = if (timerData.mode == TimerMode.WORK) {
                            Icons.Outlined.Timer
                        } else {
                            Icons.Outlined.Coffee
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(StudyTokens.IconSize)
                    )

                    Spacer(modifier = Modifier.width(StudyTokens.Space12))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (!timerData.linkedTaskTitle.isNullOrBlank()) {
                                "${timerData.mode.title} · ${timerData.linkedTaskTitle}"
                            } else {
                                timerData.mode.title
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = if (timerData.status == TimerStatus.PAUSED) {
                                "${timerData.formattedTime} · Dijeda"
                            } else {
                                timerData.formattedTime
                            },
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            if (timerData.status == TimerStatus.RUNNING) onPauseClick() else onResumeClick()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (timerData.status == TimerStatus.RUNNING) {
                                Icons.Outlined.Pause
                            } else {
                                Icons.Outlined.PlayArrow
                            },
                            contentDescription = "Jeda atau lanjut timer",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
            }
        }
    }
}
