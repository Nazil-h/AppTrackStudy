package com.apptrackstudy.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.ProgressTrackShape
import com.apptrackstudy.ui.theme.StudyTokens

/**
 * Modifier shimmer netral yang membaca progres animasi hanya di fase Draw (drawBehind).
 */
fun Modifier.shimmerEffect(progressProvider: (() -> Float)? = null): Modifier = composed {
    val fallbackState: State<Float>? = if (progressProvider == null) {
        val transition = rememberInfiniteTransition(label = "shimmerTransition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmerProgress"
        )
    } else {
        null
    }

    val baseColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val highlightColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    drawBehind {
        val fraction = progressProvider?.invoke() ?: fallbackState?.value ?: 0f
        val distance = (size.width + size.height).coerceAtLeast(300f)
        val offset = -distance * 0.5f + (fraction * distance * 2f)

        val brush = Brush.linearGradient(
            colors = listOf(baseColor, highlightColor, baseColor),
            start = Offset(offset, offset),
            end = Offset(offset + distance * 0.5f, offset + distance * 0.5f)
        )
        drawRect(brush = brush)
    }
}

@Composable
fun ShimmerCardItem(
    modifier: Modifier = Modifier,
    progressProvider: (() -> Float)? = null
) {
    val studyColors = LocalStudyColors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                        .shimmerEffect(progressProvider)
                )
                Spacer(modifier = Modifier.width(StudyTokens.Space12))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmerEffect(progressProvider)
                    )
                    Spacer(modifier = Modifier.height(StudyTokens.Space8))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmerEffect(progressProvider)
                    )
                }
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space16))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(ProgressTrackShape)
                    .shimmerEffect(progressProvider)
            )
        }
    }
}

@Composable
fun ShimmerCardList(
    count: Int = 3,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmerListTransition")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerListProgress"
    )
    val provider = { progress.value }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(StudyTokens.Space12)
    ) {
        repeat(count) {
            ShimmerCardItem(progressProvider = provider)
        }
    }
}
