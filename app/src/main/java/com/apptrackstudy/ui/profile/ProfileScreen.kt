package com.apptrackstudy.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.apptrackstudy.data.preferences.UserPreferencesRepository
import com.apptrackstudy.ui.components.ConfirmDeleteDialog
import com.apptrackstudy.ui.components.JejakIlmuTopAppBar
import com.apptrackstudy.ui.components.TextInputDialog
import com.apptrackstudy.ui.profile.components.AboutAppDialog
import com.apptrackstudy.ui.profile.components.BadgeGridSection
import com.apptrackstudy.ui.profile.components.ProfileHeader
import com.apptrackstudy.ui.profile.components.ReminderTimePickerDialog
import com.apptrackstudy.ui.profile.components.StatCardsSection
import com.apptrackstudy.ui.profile.components.ThemeSelectionDialog
import com.apptrackstudy.ui.profile.components.UserLevelCard
import com.apptrackstudy.ui.profile.components.WeeklyActivityChart
import com.apptrackstudy.ui.theme.CardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

/**
 * Tab 4: Profil & Pengaturan
 */
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val studyColors = LocalStudyColors.current

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            JejakIlmuTopAppBar(title = "Profil")
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(StudyTokens.Space16),
                    verticalArrangement = Arrangement.spacedBy(StudyTokens.Space16)
                ) {
                    item(key = "profile_header", contentType = "profile_header") {
                        ProfileHeader(
                            userName = uiState.userName,
                            onEditNameClick = { viewModel.showEditNameDialog() }
                        )
                    }

                    item(key = "user_level", contentType = "user_level") {
                        UserLevelCard(userLevel = uiState.userLevel)
                    }

                    item(key = "stat_cards", contentType = "stat_cards") {
                        StatCardsSection(
                            stats = uiState.stats,
                            onTimeAssignments = uiState.onTimeAssignments
                        )
                    }

                    item(key = "weekly_chart", contentType = "weekly_chart") {
                        WeeklyActivityChart(activities = uiState.weeklyActivities)
                    }

                    item(key = "badge_grid", contentType = "badge_grid") {
                        BadgeGridSection(badges = uiState.userLevel.badges)
                    }

                    item(key = "settings_section", contentType = "settings_section") {
                        Text(
                            text = "Pengaturan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = StudyTokens.Space8)
                        )

                        val themeLabel = when (uiState.themeMode) {
                            UserPreferencesRepository.THEME_LIGHT -> "Mode terang"
                            UserPreferencesRepository.THEME_DARK -> "Mode gelap"
                            else -> "Ikuti sistem"
                        }

                        val formattedReminderTime = remember(uiState.reminderHour, uiState.reminderMinute) {
                            String.format(
                                Locale.getDefault(),
                                "%02d:%02d WIB",
                                uiState.reminderHour,
                                uiState.reminderMinute
                            )
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = CardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingClickableItem(
                                    icon = Icons.Outlined.DarkMode,
                                    title = "Mode tema",
                                    subtitle = themeLabel,
                                    onClick = { viewModel.showThemeSelectionDialog() }
                                )

                                HorizontalDivider(
                                    color = studyColors.hairline,
                                    thickness = StudyTokens.HairlineThickness
                                )

                                SettingSwitchItem(
                                    icon = Icons.Outlined.Notifications,
                                    title = "Pengingat belajar harian",
                                    subtitle = if (uiState.dailyReminderEnabled) {
                                        "Aktif setiap $formattedReminderTime"
                                    } else {
                                        "Nonaktif"
                                    },
                                    isChecked = uiState.dailyReminderEnabled,
                                    onCheckedChange = { viewModel.toggleDailyReminder(it) }
                                )

                                if (uiState.dailyReminderEnabled) {
                                    HorizontalDivider(
                                        color = studyColors.hairline,
                                        thickness = StudyTokens.HairlineThickness
                                    )

                                    SettingClickableItem(
                                        icon = Icons.Outlined.AccessTime,
                                        title = "Jam pengingat",
                                        subtitle = formattedReminderTime,
                                        onClick = { viewModel.showReminderTimeDialog() }
                                    )
                                }

                                HorizontalDivider(
                                    color = studyColors.hairline,
                                    thickness = StudyTokens.HairlineThickness
                                )

                                SettingClickableItem(
                                    icon = Icons.Outlined.Info,
                                    title = "Tentang aplikasi",
                                    subtitle = "Jejak Ilmu v1.0.1",
                                    onClick = { viewModel.showAboutDialog() }
                                )

                                HorizontalDivider(
                                    color = studyColors.hairline,
                                    thickness = StudyTokens.HairlineThickness
                                )

                                SettingClickableItem(
                                    icon = Icons.Outlined.DeleteForever,
                                    title = "Reset semua data",
                                    subtitle = "Hapus seluruh mata kuliah dan progres",
                                    isDestructive = true,
                                    onClick = { viewModel.showConfirmResetDialog() }
                                )
                            }
                        }
                    }

                    item(key = "profile_spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(StudyTokens.Space16))
                    }
                }
            }

            when (uiState.activeDialog) {
                is ProfileDialogState.EditName -> {
                    TextInputDialog(
                        dialogTitle = "Ganti nama panggilan",
                        initialValue = uiState.userName,
                        label = "Nama",
                        placeholder = "Masukkan nama baru",
                        onConfirm = { newName -> viewModel.updateUserName(newName) },
                        onDismiss = { viewModel.dismissDialog() }
                    )
                }

                is ProfileDialogState.ThemeSelection -> {
                    ThemeSelectionDialog(
                        currentTheme = uiState.themeMode,
                        onSelectTheme = { mode -> viewModel.updateThemeMode(mode) },
                        onDismiss = { viewModel.dismissDialog() }
                    )
                }

                is ProfileDialogState.EditReminderTime -> {
                    ReminderTimePickerDialog(
                        initialHour = uiState.reminderHour,
                        initialMinute = uiState.reminderMinute,
                        onConfirm = { hour, minute ->
                            viewModel.updateReminderTime(hour, minute)
                        },
                        onDismiss = { viewModel.dismissDialog() }
                    )
                }

                is ProfileDialogState.ConfirmResetData -> {
                    ConfirmDeleteDialog(
                        title = "Reset semua data",
                        message = "Semua mata kuliah, sub-materi, tugas, dan riwayat checklist akan dihapus permanen.",
                        onConfirm = { viewModel.resetAllData() },
                        onDismiss = { viewModel.dismissDialog() }
                    )
                }

                is ProfileDialogState.AboutApp -> {
                    AboutAppDialog(
                        onDismiss = { viewModel.dismissDialog() }
                    )
                }

                null -> {}
            }
        }
    }
}

@Composable
private fun SettingClickableItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val studyColors = LocalStudyColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = StudyTokens.Space16, vertical = StudyTokens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(StudyTokens.IconSize)
        )

        Spacer(modifier = Modifier.width(StudyTokens.Space16))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = if (isDestructive) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = studyColors.mutedText,
            modifier = Modifier.size(StudyTokens.IconSize)
        )
    }
}

@Composable
private fun SettingSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StudyTokens.Space16, vertical = StudyTokens.Space8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(StudyTokens.IconSize)
        )

        Spacer(modifier = Modifier.width(StudyTokens.Space16))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
