package com.apptrackstudy.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Konfigurasi bentuk sudut (Shapes) pada skala 4dp dengan nested radius konsisten:
 * - extraSmall (4dp): progress bar, badge kecil, index bar
 * - small (8dp): tombol, baris list, kontrol dalam
 * - medium (12dp): input, sub-kartu bersarang (16 - 4 = 12)
 * - large (16dp): kartu utama
 * - extraLarge (20dp): dialog & bottom sheet
 */
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

val ControlShape = RoundedCornerShape(8.dp)
val CardShape = RoundedCornerShape(16.dp)
val InnerCardShape = RoundedCornerShape(12.dp)
val SheetTopShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
val ProgressTrackShape = RoundedCornerShape(4.dp)
