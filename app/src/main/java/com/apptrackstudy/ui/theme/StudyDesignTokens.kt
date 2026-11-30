package com.apptrackstudy.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/**
 * Token ritme ruang (skala 4dp), kurva gerak tunggal, dan gaya angka tabular.
 */
object StudyTokens {
    val Space4 = 4.dp
    val Space8 = 8.dp
    val Space12 = 12.dp
    val Space16 = 16.dp
    val Space20 = 20.dp
    val Space24 = 24.dp
    val Space32 = 32.dp

    val IndexStripWidth = 3.dp
    val HairlineThickness = 1.dp
    val IconSize = 18.dp
    val IconBoxSize = 36.dp

    val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    const val MotionFastMs = 150
    const val MotionMediumMs = 220
    const val MotionSlowMs = 320
}

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
