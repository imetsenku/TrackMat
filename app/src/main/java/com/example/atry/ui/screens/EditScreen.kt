package com.example.atry.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.unit.dp
import com.example.atry.data.MaterialType
import com.example.atry.data.menuLabel
import com.example.atry.ui.LearningMaterialViewModel
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale

private val PICKABLE_MIME_TYPES = arrayOf(
    "application/pdf",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "video/mp4",
    "image/*"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    id: Int?,
    viewModel: LearningMaterialViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditing = id != null
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(MaterialType.ASSIGNMENT) }
    var customTypeName by remember { mutableStateOf("") }
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var dueDate by remember { mutableLongStateOf(System.currentTimeMillis() + 86400000) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingUtcDateMillis by remember { mutableLongStateOf(0L) }
    var dataLoaded by remember { mutableStateOf(!isEditing) }

    val currentMaterial by viewModel.currentMaterial.collectAsState()
    val attachments by viewModel.attachments.collectAsState()
    val pendingAttachments by viewModel.pendingAttachments.collectAsState()
    val removedAttachmentIds by viewModel.removedAttachmentIds.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    ObserveUserMessage(viewModel, snackbarHostState)

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        viewModel.queueAttachments(uris)
    }

    LaunchedEffect(id) {
        if (id != null) {
            viewModel.clearAttachmentEdits()
            viewModel.loadMaterial(id)
        } else {
            viewModel.clearCurrentMaterial()
        }
    }

    LaunchedEffect(currentMaterial) {
        if (isEditing && currentMaterial != null && currentMaterial?.id == id) {
            title = currentMaterial!!.title
            notes = currentMaterial!!.notes
            type = currentMaterial!!.type
            customTypeName = currentMaterial!!.customTypeName
            dueDate = currentMaterial!!.dueDate
            dataLoaded = true
        }
    }

    val visibleAttachments = attachments.filter { it.id !in removedAttachmentIds }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Material" else "Add Material") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.saveMaterial(
                                id = id,
                                title = title,
                                notes = notes,
                                type = type,
                                customTypeName = customTypeName,
                                dueDate = dueDate,
                                onComplete = onNavigateBack
                            )
                        },
                        enabled = title.isNotBlank() &&
                            dataLoaded &&
                            !isSaving &&
                            (type != MaterialType.CUSTOM || customTypeName.isNotBlank())
                    ) {
                        Text(if (isSaving) "Saving" else "Save")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!dataLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = typeMenuExpanded,
                    onExpandedChange = { typeMenuExpanded = it }
                ) {
                    OutlinedTextField(
                        value = type.menuLabel(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Material Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = typeMenuExpanded,
                        onDismissRequest = { typeMenuExpanded = false }
                    ) {
                        MaterialType.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.menuLabel()) },
                                onClick = {
                                    type = option
                                    typeMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                if (type == MaterialType.CUSTOM) {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = customTypeName,
                        onValueChange = { customTypeName = it },
                        label = { Text("Custom type") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val composeLocale = ComposeLocale.current
                val dateFormat = remember(composeLocale) {
                    SimpleDateFormat("MMM dd, yyyy, h:mm a", Locale.getDefault())
                }

                OutlinedCard(onClick = { showDatePicker = true }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Due Date")
                        Text(dateFormat.format(Date(dueDate)))
                    }
                }

                if (showDatePicker) {
                    val datePickerState = rememberDatePickerState(
                        initialSelectedDateMillis = utcMidnightMillisForLocalDate(dueDate)
                    )
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    pendingUtcDateMillis = datePickerState.selectedDateMillis
                                        ?: utcMidnightMillisForLocalDate(dueDate)
                                    showDatePicker = false
                                    showTimePicker = true
                                }
                            ) {
                                Text("OK")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) {
                                Text("Cancel")
                            }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                if (showTimePicker) {
                    val localTime = Instant.ofEpochMilli(dueDate)
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                    val timePickerState = rememberTimePickerState(
                        initialHour = localTime.hour,
                        initialMinute = localTime.minute,
                        is24Hour = false
                    )
                    TimePickerDialog(
                        onDismissRequest = { showTimePicker = false },
                        title = { Text("Select time") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    dueDate = combineUtcDateAndLocalTime(
                                        utcDateMillis = pendingUtcDateMillis,
                                        hour = timePickerState.hour,
                                        minute = timePickerState.minute
                                    )
                                    showTimePicker = false
                                }
                            ) {
                                Text("OK")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showTimePicker = false }) {
                                Text("Cancel")
                            }
                        }
                    ) {
                        TimePicker(state = timePickerState)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Attachments", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { filePicker.launch(PICKABLE_MIME_TYPES) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add files")
                }

                visibleAttachments.forEach { attachment ->
                    Spacer(modifier = Modifier.height(8.dp))
                    AttachmentItem(
                        fileName = attachment.fileName,
                        mimeType = attachment.mimeType,
                        fileSize = attachment.fileSize,
                        thumbnailFile = viewModel.fileFor(attachment.storedName),
                        onRemove = { viewModel.removeExistingAttachment(attachment.id) }
                    )
                }
                pendingAttachments.forEach { pending ->
                    Spacer(modifier = Modifier.height(8.dp))
                    AttachmentItem(
                        fileName = pending.fileName,
                        mimeType = pending.mimeType,
                        fileSize = pending.fileSize,
                        onRemove = { viewModel.removePendingAttachment(pending.uri) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    minLines = 3
                )

                if (isEditing && currentMaterial != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.deleteMaterial(currentMaterial!!, onComplete = onNavigateBack)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete Material")
                    }
                }
            }
        }
    }
}

private fun utcMidnightMillisForLocalDate(epochMillis: Long): Long {
    val localDate = Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
    return localDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}

private fun combineUtcDateAndLocalTime(utcDateMillis: Long, hour: Int, minute: Int): Long {
    val date = Instant.ofEpochMilli(utcDateMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
    return date.atTime(LocalTime.of(hour, minute))
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}
