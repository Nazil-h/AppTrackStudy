package com.apptrackstudy.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

data class StudyIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Daftar ikon studi vektor yang dipetakan ke kunci emoji legacy
 * agar kompatibel penuh dengan database Room yang sudah ada tanpa menampilkan emoji di UI.
 */
val StudySubjectIconOptions: List<StudyIconOption> = listOf(
    StudyIconOption("📚", "Buku", Icons.AutoMirrored.Outlined.MenuBook),
    StudyIconOption("💻", "Komputer", Icons.Outlined.Code),
    StudyIconOption("📐", "Matematika", Icons.Outlined.Calculate),
    StudyIconOption("🧪", "Kimia", Icons.Outlined.Science),
    StudyIconOption("🔬", "Biologi", Icons.Outlined.Biotech),
    StudyIconOption("📊", "Statistika", Icons.Outlined.BarChart),
    StudyIconOption("🎨", "Desain", Icons.Outlined.Palette),
    StudyIconOption("⚖️", "Hukum", Icons.Outlined.Balance),
    StudyIconOption("🩺", "Kesehatan", Icons.Outlined.MedicalServices),
    StudyIconOption("📝", "Catatan", Icons.Outlined.EditNote),
    StudyIconOption("💡", "Konsep", Icons.Outlined.Lightbulb),
    StudyIconOption("🌍", "Sosial", Icons.Outlined.Public),
    StudyIconOption("🧠", "Psikologi", Icons.Outlined.Psychology),
    StudyIconOption("🎯", "Target", Icons.Outlined.TrackChanges),
    StudyIconOption("📖", "Literatur", Icons.Outlined.AutoStories),
    StudyIconOption("🚀", "Proyek", Icons.Outlined.RocketLaunch)
)

fun subjectIconForKey(key: String): ImageVector {
    return StudySubjectIconOptions.firstOrNull { it.key == key }?.icon
        ?: Icons.AutoMirrored.Outlined.MenuBook
}

fun badgeIconForId(badgeId: String): ImageVector {
    return when (badgeId) {
        "first_step" -> Icons.Outlined.Flag
        "focus_fighter" -> Icons.Outlined.Timer
        "diligent_student" -> Icons.AutoMirrored.Outlined.MenuBook
        "streak_master" -> Icons.Outlined.LocalFireDepartment
        "deadline_slayer" -> Icons.Outlined.Bolt
        "deep_focus" -> Icons.Outlined.Psychology
        "scholar" -> Icons.Outlined.WorkspacePremium
        else -> Icons.Outlined.WorkspacePremium
    }
}

fun timePeriodIcon(emojiKey: String): ImageVector {
    return when (emojiKey) {
        "🌅" -> Icons.Outlined.WbTwilight
        "☀️" -> Icons.Outlined.WbSunny
        "🌇" -> Icons.Outlined.WbTwilight
        "🌙" -> Icons.Outlined.NightsStay
        "🌌" -> Icons.Outlined.DarkMode
        else -> Icons.Outlined.AutoStories
    }
}
