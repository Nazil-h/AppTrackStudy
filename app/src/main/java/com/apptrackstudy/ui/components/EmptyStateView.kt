package com.apptrackstudy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apptrackstudy.ui.theme.AppTrackStudyTheme
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens

/**
 * Komponen empty state tenang tanpa dekorasi berlapis.
 */
@Composable
fun EmptyStateView(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionButtonText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val studyColors = LocalStudyColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = StudyTokens.Space32, vertical = StudyTokens.Space32),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = InnerCardShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(StudyTokens.Space16))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(StudyTokens.Space8))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (actionButtonText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(StudyTokens.Space20))
            Button(
                onClick = onActionClick,
                shape = ControlShape,
                modifier = Modifier.height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(StudyTokens.IconSize)
                )
                Spacer(modifier = Modifier.width(StudyTokens.Space8))
                Text(
                    text = actionButtonText,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Preview(name = "Empty State Light", showBackground = true)
@Composable
private fun EmptyStatePreviewLight() {
    AppTrackStudyTheme(darkTheme = false) {
        Surface {
            EmptyStateView(
                title = "Belum ada target belajar",
                description = "Mata kuliah yang ditambahkan di Peta Belajar akan tampil di sini.",
                actionButtonText = "Tambah mata kuliah"
            )
        }
    }
}

@Preview(name = "Empty State Dark", showBackground = true)
@Composable
private fun EmptyStatePreviewDark() {
    AppTrackStudyTheme(darkTheme = true) {
        Surface {
            EmptyStateView(
                title = "Belum ada tugas",
                description = "Catat tugas kuliah dan tenggat waktunya di sini.",
                actionButtonText = "Tambah tugas"
            )
        }
    }
}
