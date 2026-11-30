package com.apptrackstudy.ui.assignment.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.Assignment
import com.apptrackstudy.ui.profile.components.ReminderTimePickerDialog
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.SheetTopShape
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Bottom Sheet untuk menambah atau mengedit tugas kuliah.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAssignmentSheet(
    assignment: Assignment?,
    onDismiss: () -> Unit,
    onSave: (title: String, deadlineMillis: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val studyColors = LocalStudyColors.current

    var title by remember { mutableStateOf(assignment?.title.orEmpty()) }
    var titleError by remember { mutableStateOf(false) }

    val initialCalendar = remember(assignment) {
        Calendar.getInstance().apply {
            if (assignment != null) {
                timeInMillis = assignment.deadline
            } else {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }

    var selectedDeadlineMillis by remember { mutableLongStateOf(initialCalendar.timeInMillis) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")) }
    val timeFormat = remember { SimpleDateFormat("HH:mm 'WIB'", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SheetTopShape,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = StudyTokens.Space24)
                .padding(bottom = StudyTokens.Space32)
        ) {
            Text(
                text = if (assignment == null) "Tambah tugas baru" else "Edit tugas kuliah",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(StudyTokens.Space16))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError && it.isNotBlank()) titleError = false
                },
                label = { Text("Nama tugas") },
                placeholder = { Text("Makalah Metodologi Penelitian") },
                isError = titleError,
                supportingText = {
                    if (titleError) {
                        Text("Judul tugas tidak boleh kosong", color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = InnerCardShape
            )

            Spacer(modifier = Modifier.height(StudyTokens.Space16))

            Text(
                text = "Tenggat waktu",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(StudyTokens.Space8))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(InnerCardShape)
                    .clickable { showDatePicker = true },
                shape = InnerCardShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(StudyTokens.Space16),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(StudyTokens.IconSize)
                    )
                    Spacer(modifier = Modifier.width(StudyTokens.Space12))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tanggal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = dateFormat.format(Date(selectedDeadlineMillis)),
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space8))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(InnerCardShape)
                    .clickable { showTimePicker = true },
                shape = InnerCardShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(StudyTokens.Space16),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(StudyTokens.IconSize)
                    )
                    Spacer(modifier = Modifier.width(StudyTokens.Space12))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Jam",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = timeFormat.format(Date(selectedDeadlineMillis)),
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(StudyTokens.Space24))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Batal")
                }
                Spacer(modifier = Modifier.width(StudyTokens.Space8))
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                        } else {
                            onSave(title.trim(), selectedDeadlineMillis)
                        }
                    },
                    shape = ControlShape,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(if (assignment == null) "Tambah tugas" else "Simpan")
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDeadlineMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedDateMillis = datePickerState.selectedDateMillis
                        if (pickedDateMillis != null) {
                            val pickedCal = Calendar.getInstance().apply { timeInMillis = pickedDateMillis }
                            val currentCal = Calendar.getInstance().apply { timeInMillis = selectedDeadlineMillis }
                            currentCal.set(Calendar.YEAR, pickedCal.get(Calendar.YEAR))
                            currentCal.set(Calendar.MONTH, pickedCal.get(Calendar.MONTH))
                            currentCal.set(Calendar.DAY_OF_MONTH, pickedCal.get(Calendar.DAY_OF_MONTH))
                            selectedDeadlineMillis = currentCal.timeInMillis
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val currentCal = remember(selectedDeadlineMillis) {
            Calendar.getInstance().apply { timeInMillis = selectedDeadlineMillis }
        }
        ReminderTimePickerDialog(
            initialHour = currentCal.get(Calendar.HOUR_OF_DAY),
            initialMinute = currentCal.get(Calendar.MINUTE),
            onConfirm = { hour, minute ->
                val cal = Calendar.getInstance().apply { timeInMillis = selectedDeadlineMillis }
                cal.set(Calendar.HOUR_OF_DAY, hour)
                cal.set(Calendar.MINUTE, minute)
                cal.set(Calendar.SECOND, 0)
                selectedDeadlineMillis = cal.timeInMillis
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}
