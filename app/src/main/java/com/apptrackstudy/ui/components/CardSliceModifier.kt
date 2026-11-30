package com.apptrackstudy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.apptrackstudy.ui.theme.StudyTokens

/**
 * Posisi segmen dalam kartu bersambung di dalam LazyColumn ter-flatten.
 */
enum class SlicePosition {
    SINGLE,
    TOP,
    MIDDLE,
    BOTTOM
}

/**
 * Menggambar latar belakang, sudut membulat selektif, garis tepi 1dp, dan opsional pita aksen kiri
 * dalam satu pass GPU (`drawBehind`) tanpa `IntrinsicSize.Min` atau pembungkus Box tambahan.
 */
fun Modifier.cardSliceShell(
    position: SlicePosition,
    backgroundColor: Color,
    borderColor: Color,
    cornerRadius: Dp = 16.dp,
    leftAccentColor: Color? = null,
    leftAccentWidth: Dp = 0.dp
): Modifier {
    val shape = when (position) {
        SlicePosition.SINGLE -> RoundedCornerShape(cornerRadius)
        SlicePosition.TOP -> RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)
        SlicePosition.MIDDLE -> RectangleShape
        SlicePosition.BOTTOM -> RoundedCornerShape(bottomStart = cornerRadius, bottomEnd = cornerRadius)
    }

    return this
        .clip(shape)
        .clipToBounds()
        .background(backgroundColor)
        .drawBehind {
            val strokePx = StudyTokens.HairlineThickness.toPx()
            val halfStroke = strokePx / 2f
            val radiusPx = cornerRadius.toPx()
            val stripWidthPx = leftAccentWidth.toPx()

            if (leftAccentColor != null && stripWidthPx > 0f) {
                drawRect(
                    color = leftAccentColor,
                    topLeft = Offset.Zero,
                    size = Size(stripWidthPx, size.height)
                )
            }

            when (position) {
                SlicePosition.SINGLE -> {
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(halfStroke, halfStroke),
                        size = Size(size.width - strokePx, size.height - strokePx),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = strokePx)
                    )
                }
                SlicePosition.TOP -> {
                    // Tinggi dilebihkan agar sisi bawah terpotong rapi oleh clipToBounds()
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(halfStroke, halfStroke),
                        size = Size(size.width - strokePx, size.height + radiusPx * 2f),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = strokePx)
                    )
                }
                SlicePosition.MIDDLE -> {
                    drawLine(
                        color = borderColor,
                        start = Offset(halfStroke, 0f),
                        end = Offset(halfStroke, size.height),
                        strokeWidth = strokePx
                    )
                    drawLine(
                        color = borderColor,
                        start = Offset(size.width - halfStroke, 0f),
                        end = Offset(size.width - halfStroke, size.height),
                        strokeWidth = strokePx
                    )
                }
                SlicePosition.BOTTOM -> {
                    // Top digeser ke atas agar sisi atas terpotong rapi oleh clipToBounds()
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(halfStroke, -radiusPx * 2f),
                        size = Size(size.width - strokePx, size.height + radiusPx * 2f - halfStroke),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = strokePx)
                    )
                }
            }
        }
}

/**
 * Menggambar pita indeks vertikal kiri pada kartu ringkas tanpa `Row(height(IntrinsicSize.Min))`.
 */
fun Modifier.leftIndexStrip(
    color: Color,
    width: Dp = StudyTokens.IndexStripWidth
): Modifier = drawBehind {
    val stripPx = width.toPx()
    drawRect(
        color = color,
        topLeft = Offset.Zero,
        size = Size(stripPx, size.height)
    )
}
