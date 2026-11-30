package com.apptrackstudy.ui.track

import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.apptrackstudy.domain.model.StudyTask
import com.apptrackstudy.domain.model.SubTopicProgress
import com.apptrackstudy.domain.model.SubjectProgress
import com.apptrackstudy.ui.components.CelebrationDialog
import com.apptrackstudy.ui.components.ConfettiEffect
import com.apptrackstudy.ui.components.ConfirmDeleteDialog
import com.apptrackstudy.ui.components.EmptyStateView
import com.apptrackstudy.ui.components.JejakIlmuTopAppBar
import com.apptrackstudy.ui.components.ShimmerCardList
import com.apptrackstudy.ui.components.SubjectFormDialog
import com.apptrackstudy.ui.components.TextInputDialog
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.track.components.SubTopicEmptySlice
import com.apptrackstudy.ui.track.components.SubTopicFooterSlice
import com.apptrackstudy.ui.track.components.SubTopicHeaderSlice
import com.apptrackstudy.ui.track.components.SubTopicProgressSlice
import com.apptrackstudy.ui.track.components.SubTopicTaskSlice
import com.apptrackstudy.ui.track.components.SubjectEmptyNoticeSlice
import com.apptrackstudy.ui.track.components.SubjectFooterSlice
import com.apptrackstudy.ui.track.components.SubjectHeaderSlice
import kotlinx.coroutines.flow.collectLatest

/**
 * Tab 2: Peta Belajar (Hierarki Subject -> SubTopic -> Task ter-flatten dalam LazyColumn).
 */
@Composable
fun TrackScreen(
    modifier: Modifier = Modifier,
    onStartTaskTimerClick: (StudyTask) -> Unit = {},
    viewModel: TrackViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collectLatest { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            }
        }
    }

    Scaffold(
        topBar = {
            JejakIlmuTopAppBar(title = "Peta Belajar")
        },
        floatingActionButton = {
            if (!uiState.isLoading && uiState.hasSubjects) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.showAddSubjectDialog() },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(StudyTokens.IconSize)
                        )
                    },
                    text = {
                        Text(
                            text = "Mata kuliah",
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
                        count = 4,
                        modifier = Modifier.padding(StudyTokens.Space16)
                    )
                }

                !uiState.hasSubjects -> {
                    EmptyStateView(
                        title = "Peta belajar masih kosong",
                        description = "Tambahkan mata kuliah pertamamu lalu pecah menjadi sub-materi dan checklist belajar.",
                        icon = Icons.Outlined.AccountTree,
                        actionButtonText = "Tambah mata kuliah",
                        onActionClick = { viewModel.showAddSubjectDialog() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(StudyTokens.Space16),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(
                            items = uiState.items,
                            key = { it.key },
                            contentType = { it.contentType }
                        ) { item ->
                            val itemAnimModifier = Modifier.animateItem(
                                fadeInSpec = tween(
                                    durationMillis = StudyTokens.MotionFastMs,
                                    easing = StudyTokens.EaseOut
                                ),
                                fadeOutSpec = tween(
                                    durationMillis = 100,
                                    easing = StudyTokens.EaseOut
                                ),
                                placementSpec = tween<IntOffset>(
                                    durationMillis = StudyTokens.MotionMediumMs,
                                    easing = StudyTokens.EaseOut
                                )
                            )

                            when (item) {
                                is TrackListItem.SubjectHeader -> {
                                    val subject = item.subjectProgress.subject
                                    SubjectHeaderSlice(
                                        subjectProgress = item.subjectProgress,
                                        isExpanded = item.isExpanded,
                                        onToggleExpand = { viewModel.toggleSubjectExpanded(subject.id) },
                                        onAddSubTopicClick = {
                                            viewModel.showAddSubTopicDialog(subject.id, subject.title)
                                        },
                                        onEditSubjectClick = {
                                            viewModel.showEditSubjectDialog(subject)
                                        },
                                        onDeleteSubjectClick = {
                                            viewModel.showConfirmDeleteDialog(
                                                itemType = DeleteItemType.SUBJECT,
                                                title = subject.title,
                                                itemData = item.subjectProgress
                                            )
                                        },
                                        modifier = itemAnimModifier
                                    )
                                }

                                is TrackListItem.SubjectEmptyNotice -> {
                                    SubjectEmptyNoticeSlice(
                                        colorIndex = item.colorIndex,
                                        modifier = itemAnimModifier
                                    )
                                }

                                is TrackListItem.SubTopicHeader -> {
                                    val subTopic = item.subTopicProgress.subTopic
                                    SubTopicHeaderSlice(
                                        subTopicProgress = item.subTopicProgress,
                                        colorIndex = item.colorIndex,
                                        isExpanded = item.isExpanded,
                                        isFirst = item.isFirst,
                                        onToggleExpand = { viewModel.toggleSubTopicExpanded(subTopic.id) },
                                        onAddTaskClick = {
                                            viewModel.showAddTaskDialog(subTopic.id, subTopic.title)
                                        },
                                        onEditSubTopicClick = {
                                            viewModel.showEditSubTopicDialog(subTopic)
                                        },
                                        onDeleteSubTopicClick = {
                                            viewModel.showConfirmDeleteDialog(
                                                itemType = DeleteItemType.SUB_TOPIC,
                                                title = subTopic.title,
                                                itemData = item.subTopicProgress
                                            )
                                        },
                                        modifier = itemAnimModifier
                                    )
                                }

                                is TrackListItem.SubTopicProgressHeader -> {
                                    SubTopicProgressSlice(
                                        subTopicProgress = item.subTopicProgress,
                                        colorIndex = item.colorIndex,
                                        modifier = itemAnimModifier
                                    )
                                }

                                is TrackListItem.TaskRow -> {
                                    val task = item.task
                                    SubTopicTaskSlice(
                                        task = task,
                                        colorIndex = item.colorIndex,
                                        onToggleDone = { isDone -> viewModel.toggleTaskDone(task.id, isDone) },
                                        onEditClick = { viewModel.showEditTaskDialog(task) },
                                        onDeleteClick = {
                                            viewModel.showConfirmDeleteDialog(
                                                itemType = DeleteItemType.TASK,
                                                title = task.title,
                                                itemData = task
                                            )
                                        },
                                        onStartTimerClick = { onStartTaskTimerClick(task) },
                                        modifier = itemAnimModifier
                                    )
                                }

                                is TrackListItem.SubTopicEmptyNotice -> {
                                    SubTopicEmptySlice(
                                        colorIndex = item.colorIndex,
                                        modifier = itemAnimModifier
                                    )
                                }

                                is TrackListItem.SubTopicFooter -> {
                                    SubTopicFooterSlice(
                                        colorIndex = item.colorIndex,
                                        onAddTaskClick = {
                                            viewModel.showAddTaskDialog(item.subTopicId, item.subTopicTitle)
                                        },
                                        modifier = itemAnimModifier
                                    )
                                }

                                is TrackListItem.SubjectFooter -> {
                                    SubjectFooterSlice(
                                        colorIndex = item.colorIndex,
                                        onAddSubTopicClick = {
                                            viewModel.showAddSubTopicDialog(item.subjectId, item.subjectTitle)
                                        },
                                        modifier = itemAnimModifier
                                    )
                                }
                            }
                        }

                        item(key = "bottom_spacer", contentType = "bottom_spacer") {
                            Spacer(modifier = Modifier.height(72.dp))
                        }
                    }
                }
            }
        }

        when (val dialog = uiState.activeDialog) {
            is TrackDialogState.AddSubject -> {
                SubjectFormDialog(
                    onSave = { title, emoji, colorIndex, targetDate ->
                        viewModel.saveSubject(
                            title = title,
                            emoji = emoji,
                            colorIndex = colorIndex,
                            targetDate = targetDate
                        )
                    },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }

            is TrackDialogState.EditSubject -> {
                SubjectFormDialog(
                    initialSubject = dialog.subject,
                    onSave = { title, emoji, colorIndex, targetDate ->
                        viewModel.saveSubject(
                            id = dialog.subject.id,
                            title = title,
                            emoji = emoji,
                            colorIndex = colorIndex,
                            targetDate = targetDate
                        )
                    },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }

            is TrackDialogState.AddSubTopic -> {
                TextInputDialog(
                    dialogTitle = "Tambah sub-materi",
                    label = "Nama sub-materi (${dialog.subjectTitle})",
                    placeholder = "Bab 1 - Pengantar",
                    onConfirm = { title ->
                        viewModel.saveSubTopic(subjectId = dialog.subjectId, title = title)
                    },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }

            is TrackDialogState.EditSubTopic -> {
                TextInputDialog(
                    dialogTitle = "Edit sub-materi",
                    initialValue = dialog.subTopic.title,
                    label = "Nama sub-materi",
                    onConfirm = { title ->
                        viewModel.saveSubTopic(
                            id = dialog.subTopic.id,
                            subjectId = dialog.subTopic.subjectId,
                            title = title
                        )
                    },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }

            is TrackDialogState.AddTask -> {
                TextInputDialog(
                    dialogTitle = "Tambah materi inti",
                    label = "Checklist materi (${dialog.subTopicTitle})",
                    placeholder = "Pahami konsep dasar variabel",
                    onConfirm = { title ->
                        viewModel.saveTask(subTopicId = dialog.subTopicId, title = title)
                    },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }

            is TrackDialogState.EditTask -> {
                TextInputDialog(
                    dialogTitle = "Edit materi inti",
                    initialValue = dialog.task.title,
                    label = "Checklist materi",
                    onConfirm = { title ->
                        viewModel.saveTask(
                            id = dialog.task.id,
                            subTopicId = dialog.task.subTopicId,
                            title = title
                        )
                    },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }

            is TrackDialogState.ConfirmDelete -> {
                val deleteMessage = when (dialog.itemType) {
                    DeleteItemType.SUBJECT ->
                        "Hapus mata kuliah \"${dialog.title}\"? Seluruh sub-materi dan checklist di dalamnya juga akan terhapus."
                    DeleteItemType.SUB_TOPIC ->
                        "Hapus sub-materi \"${dialog.title}\"? Seluruh checklist di dalamnya juga akan terhapus."
                    DeleteItemType.TASK ->
                        "Hapus materi \"${dialog.title}\"?"
                }

                ConfirmDeleteDialog(
                    title = "Konfirmasi hapus",
                    message = deleteMessage,
                    onConfirm = {
                        when (dialog.itemType) {
                            DeleteItemType.SUBJECT -> {
                                viewModel.deleteSubject(dialog.itemData as SubjectProgress)
                            }
                            DeleteItemType.SUB_TOPIC -> {
                                viewModel.deleteSubTopic(dialog.itemData as SubTopicProgress)
                            }
                            DeleteItemType.TASK -> {
                                viewModel.deleteTask(dialog.itemData as StudyTask)
                            }
                        }
                    },
                    onDismiss = { viewModel.dismissDialog() }
                )
            }

            null -> {}
        }

        uiState.celebrationSubject?.let { subject ->
            CelebrationDialog(
                subject = subject,
                onDismiss = { viewModel.dismissCelebration() }
            )
            ConfettiEffect()
        }
    }
}
