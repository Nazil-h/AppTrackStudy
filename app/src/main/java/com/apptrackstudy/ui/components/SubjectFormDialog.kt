package com.apptrackstudy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apptrackstudy.domain.model.Subject
import com.apptrackstudy.ui.theme.ControlShape
import com.apptrackstudy.ui.theme.InnerCardShape
import com.apptrackstudy.ui.theme.LocalStudyColors
import com.apptrackstudy.ui.theme.StudySubjectIconOptions
import com.apptrackstudy.ui.theme.StudyTokens
import com.apptrackstudy.ui.theme.SubjectColors
import com.apptrackstudy.ui.theme.getSubjectColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dialog form untuk menambah atau mengedit Mata Kuliah (Subject).
 * Menggunakan pemilih ikon vektor konsisten sambil menyimpan kunci string yang kompatibel dengan DB.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectFormDialog(
    initialSubject: Subject? = null,
    onSave: (title: String, emoji: String, colorIndex: Int, targetDate: Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditMode = initialSubject != null
    var title by remember { mutableStateOf(initialSubject?.title ?: "") }
    var selectedIconKey by remember { mutableStateOf(initialSubject?.emoji ?: StudySubjectIconOptions.first().key) }
    var selectedColorIndex by remember { mutableIntStateOf(initialSubject?.colorIndex ?: 0) }
    var targetDate by remember { mutableStateOf(initialSubject?.targetDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isTitleError by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val studyColors = LocalStudyColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditMode) "Edit mata kuliah" else "Tambah mata kuliah",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (isTitleError && it.isNotBlank()) isTitleError = false
                    },
                    label = { Text("Nama mata kuliah") },
                    placeholder = { Text("Algoritma & Pemrograman") },
                    singleLine = true,
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) {
                            Text(
                                text = "Nama mata kuliah wajib diisi",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = InnerCardShape
                )

                Spacer(modifier = Modifier.height(StudyTokens.Space16))

                Text(
                    text = "Ikon mata kuliah",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(StudyTokens.Space8))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(StudyTokens.Space8),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(StudySubjectIconOptions.size) { index ->
                        val option = StudySubjectIconOptions[index]
                        val isSelected = option.key == selectedIconKey
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(ControlShape)
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .border(
                                    width = StudyTokens.HairlineThickness,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else studyColors.hairline,
                                    shape = ControlShape
                                )
                                .clickable { selectedIconKey = option.key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.label,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(StudyTokens.IconSize)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(StudyTokens.Space16))

                Text(
                    text = "Warna penanda",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(StudyTokens.Space8))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(StudyTokens.Space8),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(SubjectColors) { index, color ->
                        val isSelected = index == selectedColorIndex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { selectedColorIndex = index },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Terpilih",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(StudyTokens.Space16))

                Text(
                    text = "Target selesai (opsional)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(StudyTokens.Space8))
                if (targetDate != null) {
                    val formattedDate = remember(targetDate) {
                        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID"))
                        sdf.format(Date(targetDate!!))
                    }
                    Surface(
                        shape = ControlShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = StudyTokens.Space12, vertical = StudyTokens.Space8),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = getSubjectColor(selectedColorIndex),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(StudyTokens.Space8))
                                Text(
                                    text = formattedDate,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { targetDate = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Hapus tanggal target",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        shape = ControlShape,
                        border = BorderStroke(StudyTokens.HairlineThickness, studyColors.hairline)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(StudyTokens.Space8))
                        Text(
                            text = "Pilih tanggal target",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.trim().isBlank()) {
                        isTitleError = true
                    } else {
                        onSave(title.trim(), selectedIconKey, selectedColorIndex, targetDate)
                    }
                }
            ) {
                Text(
                    text = "Simpan",
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = targetDate ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        targetDate = datePickerState.selectedDateMillis
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.Medium)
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
}
