package com.apptrackstudy.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.StudyStats
import com.apptrackstudy.ui.theme.AppTrackStudyTheme
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular
import com.apptrackstudy.ui.theme.timePeriodIcon

/**
 * Ringkasan harian Beranda: konteks waktu, pesan singkat tenang,
 * dan dua angka tabular sejajar untuk progres hari ini dan streak belajar.
 */
@Composable
fun GreetingCard(
    greetingTitle: String,
    greetingEmoji: String,
    greetingMessage: String,
    stats: StudyStats,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val periodIcon = timePeriodIcon(greetingEmoji)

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
                .padding(StudyTokens.Space20)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(StudyTokens.IconBoxSize)
                        .clip(ControlShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = periodIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(StudyTokens.IconSize)
                    )
                }

                Spacer(modifier = Modifier.width(StudyTokens.Space12))

                Text(
                    text = greetingTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space12))

            Text(
                text = greetingMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(StudyTokens.Space16))

            HorizontalDivider(
                color = studyColors.hairline,
                thickness = StudyTokens.HairlineThickness
            )

            Spacer(modifier = Modifier.height(StudyTokens.Space16))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${stats.completedToday}",
                        style = MaterialTheme.typography.headlineSmall.tabular(),
                        fontWeight = FontWeight.Medium,
                        color = if (stats.completedToday > 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Spacer(modifier = Modifier.height(StudyTokens.Space4))
                    Text(
                        text = "Materi selesai hari ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                VerticalDivider(
                    color = studyColors.hairline,
                    thickness = StudyTokens.HairlineThickness,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = StudyTokens.Space16)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${stats.streakDays} hari",
                        style = MaterialTheme.typography.headlineSmall.tabular(),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(StudyTokens.Space4))
                    Text(
                        text = "Streak belajar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(name = "Greeting Card Light", showBackground = true)
@Composable
private fun GreetingCardPreviewLight() {
    AppTrackStudyTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            GreetingCard(
                greetingTitle = "Selamat Pagi, Haidar",
                greetingEmoji = "🌅",
                greetingMessage = "Awali pagi ini dengan satu sesi fokus singkat untuk materi prioritasmu, Haidar.",
                stats = StudyStats(completedToday = 3, streakDays = 5)
            )
        }
    }
}

@Preview(name = "Greeting Card Dark", showBackground = true)
@Composable
private fun GreetingCardPreviewDark() {
    AppTrackStudyTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            GreetingCard(
                greetingTitle = "Selamat Malam, Haidar",
                greetingEmoji = "🌙",
                greetingMessage = "Tinjau ringkasan materi hari ini sebentar sebelum beristirahat, Haidar.",
                stats = StudyStats(completedToday = 5, streakDays = 7)
            )
        }
    }
}
