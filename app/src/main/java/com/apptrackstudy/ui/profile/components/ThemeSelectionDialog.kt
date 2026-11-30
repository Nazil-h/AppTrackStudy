package com.apptrackstudy.ui.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.apptrackstudy.data.preferences.UserPreferencesRepository
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.StudyTokens

/**
 * Dialog pemilihan mode tema aplikasi (Sistem / Terang / Gelap).
 */
@Composable
fun ThemeSelectionDialog(
    currentTheme: String,
    onSelectTheme: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val themeOptions = listOf(
        ThemeOption(
            id = UserPreferencesRepository.THEME_SYSTEM,
            title = "Ikuti sistem",
            description = "Menyesuaikan pengaturan perangkat",
            icon = Icons.Outlined.BrightnessAuto
        ),
        ThemeOption(
            id = UserPreferencesRepository.THEME_LIGHT,
            title = "Mode terang",
            description = "Latar kertas hangat untuk siang hari",
            icon = Icons.Outlined.LightMode
        ),
        ThemeOption(
            id = UserPreferencesRepository.THEME_DARK,
            title = "Mode gelap",
            description = "Latar arang hangat untuk malam hari",
            icon = Icons.Outlined.DarkMode
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Mode tema",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                themeOptions.forEach { option ->
                    val isSelected = currentTheme == option.id

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ControlShape)
                            .clickable { onSelectTheme(option.id) }
                            .padding(vertical = StudyTokens.Space8, horizontal = StudyTokens.Space4),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectTheme(option.id) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        Spacer(modifier = Modifier.width(StudyTokens.Space8))

                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(StudyTokens.IconSize)
                        )

                        Spacer(modifier = Modifier.width(StudyTokens.Space12))

                        Column {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = option.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface
    )
}

private data class ThemeOption(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)
