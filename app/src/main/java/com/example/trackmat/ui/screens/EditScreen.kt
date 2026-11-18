package com.example.trackmat.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.trackmat.data.MaterialType
import com.example.trackmat.data.TaskProgress
import com.example.trackmat.data.menuLabel
import com.example.trackmat.ui.LearningMaterialViewModel
import com.example.trackmat.ui.dueDateColor
import com.example.trackmat.ui.theme.SystemBarContent
import com.example.trackmat.ui.theme.TrelloColors
import com.example.trackmat.ui.theme.TrelloText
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
    onNavigateBack: () -> Unit,
    onDeleted: () -> Unit = onNavigateBack
) {
    val isEditing = id != null
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(MaterialType.ASSIGNMENT) }
    var customTypeName by remember { mutableStateOf("") }
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var dueDate by remember { mutableLongStateOf(System.currentTimeMillis() + 86400000) }
    var progress by remember { mutableStateOf(TaskProgress.NOT_STARTED) }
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
    SystemBarContent(lightIcons = false)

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
            progress = currentMaterial!!.progress
            dataLoaded = true
        }
    }

    val visibleAttachments = attachments.filter { it.id !in removedAttachmentIds }
    val canSave = title.isNotBlank() &&
        dataLoaded &&
        !isSaving &&
        (type != MaterialType.CUSTOM || customTypeName.isNotBlank())

    Scaffold(
        containerColor = TrelloColors.ListSurface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Material" else "Add Material",
                        style = TrelloText.BoardName,
                        color = TrelloColors.TextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TrelloColors.Card,
                    titleContentColor = TrelloColors.TextPrimary,
                    navigationIconContentColor = TrelloColors.TextPrimary,
                    actionIconContentColor = TrelloColors.Action
                ),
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
                                progress = progress,
                                onComplete = onNavigateBack
                            )
                        },
                        enabled = canSave
                    ) {
                        Text(
                            if (isSaving) "Saving" else "Save",
                            style = TrelloText.Button,
                            color = if (canSave) TrelloColors.Action else TrelloColors.TextTertiary
                        )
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
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FormField(label = "TITLE") {
                    TrelloTextInput(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true
                    )
                }

                FormField(label = "MATERIAL TYPE") {
                    ExposedDropdownMenuBox(
                        expanded = typeMenuExpanded,
                        onExpandedChange = { typeMenuExpanded = it }
                    ) {
                        TrelloTextInput(
                            value = type.menuLabel(),
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded)
                            }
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
                }

                FormField(label = "PROGRESS") {
                    ProgressControl(
                        progress = progress,
                        onProgressChange = { progress = it }
                    )
                }

                if (type == MaterialType.CUSTOM) {
                    FormField(label = "CUSTOM TYPE") {
                        TrelloTextInput(
                            value = customTypeName,
                            onValueChange = { customTypeName = it },
                            singleLine = true
                        )
                    }
                }

                val composeLocale = ComposeLocale.current
                val dateFormat = remember(composeLocale) {
                    SimpleDateFormat("MMM dd, yyyy, h:mm a", Locale.getDefault())
                }
                val dueColor = dueDateColor(dueDate, System.currentTimeMillis(), progress)

                TrelloCardSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Due Date", style = TrelloText.Body, color = TrelloColors.TextPrimary)
                        Text(
                            dateFormat.format(Date(dueDate)),
                            style = TrelloText.Badge,
                            color = dueColor
                        )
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

                FormField(label = "ATTACHMENTS") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .shadow(
                                1.dp,
                                RoundedCornerShape(8.dp),
                                ambientColor = TrelloColors.ShadowNavy,
                                spotColor = TrelloColors.ShadowNavy
                            )
                            .clip(RoundedCornerShape(8.dp))
                            .background(TrelloColors.Card)
                            .clickable { filePicker.launch(PICKABLE_MIME_TYPES) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+ Add files", style = TrelloText.Button, color = TrelloColors.TextSecondary)
                    }
                }

                visibleAttachments.forEach { attachment ->
                    AttachmentItem(
                        fileName = attachment.fileName,
                        mimeType = attachment.mimeType,
                        fileSize = attachment.fileSize,
                        thumbnailFile = viewModel.fileFor(attachment.storedName),
                        onRemove = { viewModel.removeExistingAttachment(attachment.id) }
                    )
                }
                pendingAttachments.forEach { pending ->
                    AttachmentItem(
                        fileName = pending.fileName,
                        mimeType = pending.mimeType,
                        fileSize = pending.fileSize,
                        onRemove = { viewModel.removePendingAttachment(pending.uri) }
                    )
                }

                FormField(label = "NOTES") {
                    TrelloTextInput(
                        value = notes,
                        onValueChange = { notes = it },
                        minHeight = 140.dp
                    )
                }

                if (isEditing && currentMaterial != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TrelloColors.Overdue)
                            .clickable {
                                viewModel.deleteMaterial(currentMaterial!!, onComplete = onDeleted)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Delete Material",
                            style = TrelloText.Button,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = TrelloText.LabelUpper, color = TrelloColors.TextSecondary)
        content()
    }
}

@Composable
private fun TrelloCardSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                1.dp,
                RoundedCornerShape(8.dp),
                ambientColor = TrelloColors.ShadowNavy,
                spotColor = TrelloColors.ShadowNavy
            )
            .clip(RoundedCornerShape(8.dp))
            .background(TrelloColors.Card)
            .then(modifier)
    ) {
        content()
    }
}

@Composable
private fun TrelloTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    readOnly: Boolean = false,
    minHeight: Dp = 0.dp,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor = if (focused) TrelloColors.Action else Color.Transparent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (minHeight > 0.dp) Modifier.height(minHeight) else Modifier)
            .shadow(
                1.dp,
                RoundedCornerShape(8.dp),
                ambientColor = TrelloColors.ShadowNavy,
                spotColor = TrelloColors.ShadowNavy
            )
            .clip(RoundedCornerShape(8.dp))
            .background(TrelloColors.Card)
            .border(2.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = singleLine,
            textStyle = TrelloText.Composer.copy(color = TrelloColors.TextPrimary),
            cursorBrush = SolidColor(TrelloColors.Action),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focused = it.isFocused }
        )
        if (trailingIcon != null) {
            trailingIcon()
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
