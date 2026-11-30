package com.apptrackstudy.ui.assignment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.apptrackstudy.domain.model.AssignmentGroup
import com.apptrackstudy.ui.assignment.components.AddEditAssignmentSheet
import com.apptrackstudy.ui.assignment.components.AssignmentItemView
import com.apptrackstudy.ui.components.EmptyStateView
import com.apptrackstudy.ui.components.JejakIlmuTopAppBar
import com.apptrackstudy.ui.components.ShimmerCardList
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular
import kotlinx.coroutines.flow.collectLatest

/**
 * Tab 3: Tugas Kuliah
 */
@Composable
fun AssignmentScreen(
    modifier: Modifier = Modifier,
    viewModel: AssignmentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val showAddEditSheet by viewModel.showAddEditSheet.collectAsState()
    val editingAssignment by viewModel.editingAssignment.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is AssignmentEvent.ShowUndoSnackbar -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "Urungkan",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDelete(event.deletedAssignment)
                    }
                }
                is AssignmentEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            JejakIlmuTopAppBar(title = "Tugas Kuliah")
        },
        floatingActionButton = {
            if (!uiState.isLoading && uiState.totalCount > 0) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.openAddSheet() },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(StudyTokens.IconSize)
                        )
                    },
                    text = {
                        Text(
                            text = "Tugas",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = InnerCardShape,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 0.dp
                    )
                )
            }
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
            when {
                uiState.isLoading -> {
                    ShimmerCardList(
                        count = 3,
                        modifier = Modifier.padding(StudyTokens.Space16)
                    )
                }
                uiState.totalCount == 0 -> {
                    EmptyStateView(
                        title = "Belum ada tugas kuliah",
                        description = "Catat tugas, laporan praktikum, atau kuis agar tenggat waktumu tetap terpantau.",
                        icon = Icons.AutoMirrored.Outlined.Assignment,
                        actionButtonText = "Tambah tugas",
                        onActionClick = { viewModel.openAddSheet() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    val currentTimeMillis = remember(uiState.groupedAssignments) {
                        System.currentTimeMillis()
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(StudyTokens.Space16),
                        verticalArrangement = Arrangement.spacedBy(StudyTokens.Space8)
                    ) {
                        uiState.groupedAssignments.forEach { (group, assignments) ->
                            item(key = "header_${group.name}", contentType = "group_header") {
                                GroupHeader(
                                    group = group,
                                    count = assignments.size
                                )
                            }

                            items(
                                items = assignments,
                                key = { it.id },
                                contentType = { "assignment_item" }
                            ) { assignment ->
                                AssignmentItemView(
                                    assignment = assignment,
                                    onCheckedChange = { isChecked ->
                                        viewModel.toggleAssignmentDone(assignment, isChecked)
                                    },
                                    onEditClick = { viewModel.openEditSheet(assignment) },
                                    onDeleteClick = { viewModel.deleteAssignment(assignment) },
                                    currentTimeMillis = currentTimeMillis
                                )
                            }

                            item(key = "spacer_${group.name}", contentType = "group_spacer") {
                                Spacer(modifier = Modifier.height(StudyTokens.Space8))
                            }
                        }

                        item(contentType = "bottom_spacer") {
                            Spacer(modifier = Modifier.height(72.dp))
                        }
                    }
                }
            }
        }

        if (showAddEditSheet) {
            AddEditAssignmentSheet(
                assignment = editingAssignment,
                onDismiss = { viewModel.dismissAddEditSheet() },
                onSave = { title, deadlineMillis ->
                    viewModel.saveAssignment(title, deadlineMillis)
                }
            )
        }
    }
}

@Composable
private fun GroupHeader(
    group: AssignmentGroup,
    count: Int,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val headerColor = when (group) {
        AssignmentGroup.OVERDUE -> studyColors.negative
        AssignmentGroup.TODAY -> studyColors.warning
        AssignmentGroup.THIS_WEEK -> MaterialTheme.colorScheme.primary
        AssignmentGroup.LATER -> MaterialTheme.colorScheme.onBackground
        AssignmentGroup.DONE -> studyColors.positive
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = StudyTokens.Space8, bottom = StudyTokens.Space4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = group.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = headerColor
        )

        Text(
            text = "$count tugas",
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
