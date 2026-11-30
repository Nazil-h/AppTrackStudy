package com.apptrackstudy.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.apptrackstudy.ui.components.EmptyStateView
import com.apptrackstudy.ui.components.JejakIlmuTopAppBar
import com.apptrackstudy.ui.components.OnboardingDialog
import com.apptrackstudy.ui.home.components.GreetingCard
import com.apptrackstudy.ui.home.components.SubjectSummaryCard
import com.apptrackstudy.ui.home.components.UpcomingAssignmentsCard
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular

/**
 * Tab 1: Beranda
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToTrack: () -> Unit = {},
    onNavigateToAssignments: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            JejakIlmuTopAppBar(title = "Beranda")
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
                    item(key = "greeting", contentType = "greeting") {
                        GreetingCard(
                            greetingTitle = uiState.greetingTitle,
                            greetingEmoji = uiState.greetingEmoji,
                            greetingMessage = uiState.greetingMessage,
                            stats = uiState.stats
                        )
                    }

                    item(key = "upcoming", contentType = "upcoming") {
                        UpcomingAssignmentsCard(
                            assignments = uiState.upcomingAssignments,
                            onViewAllClick = onNavigateToAssignments
                        )
                    }

                    item(key = "section_header", contentType = "section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = StudyTokens.Space4),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ringkasan target belajar",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            if (uiState.subjects.isNotEmpty()) {
                                Text(
                                    text = "${uiState.subjects.size} mata kuliah",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (uiState.subjects.isEmpty()) {
                        item(key = "empty", contentType = "empty") {
                            EmptyStateView(
                                title = "Belum ada target belajar",
                                description = "Mata kuliah yang ditambahkan di Peta Belajar akan tampil di sini sebagai ringkasan progres harianmu.",
                                icon = Icons.AutoMirrored.Outlined.MenuBook,
                                actionButtonText = "Tambah mata kuliah",
                                onActionClick = onNavigateToTrack
                            )
                        }
                    } else {
                        items(
                            items = uiState.subjects,
                            key = { it.subject.id },
                            contentType = { "subject_summary" }
                        ) { subjectProgress ->
                            SubjectSummaryCard(
                                subjectProgress = subjectProgress,
                                onClick = onNavigateToTrack
                            )
                        }
                    }

                    item(key = "spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(StudyTokens.Space16))
                    }
                }
            }

            if (uiState.showOnboardingDialog) {
                OnboardingDialog(
                    onConfirm = { name -> viewModel.completeOnboarding(name) },
                    onDismiss = { viewModel.dismissOnboardingDialog() }
                )
            }
        }
    }
}
