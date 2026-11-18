package com.example.trackmat.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.unit.dp
import com.example.trackmat.ui.LearningMaterialViewModel
import com.example.trackmat.ui.TypeChip
import com.example.trackmat.ui.dueDateColor
import com.example.trackmat.ui.theme.SystemBarContent
import com.example.trackmat.ui.theme.TrelloColors
import com.example.trackmat.ui.theme.TrelloText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    id: Int,
    viewModel: LearningMaterialViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    LaunchedEffect(id) {
        viewModel.loadMaterial(id)
    }

    val currentMaterial by viewModel.currentMaterial.collectAsState()
    val observingMaterialId by viewModel.observingMaterialId.collectAsState()
    val materialLoadResolved by viewModel.materialLoadResolved.collectAsState()
    val attachments by viewModel.attachments.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveUserMessage(viewModel, snackbarHostState)
    SystemBarContent(lightIcons = false)

    val material = currentMaterial?.takeIf { it.id == id }
    LaunchedEffect(id, observingMaterialId, materialLoadResolved, material) {
        if (observingMaterialId == id && materialLoadResolved && material == null) {
            onNavigateBack()
        }
    }

    Scaffold(
        containerColor = TrelloColors.ListSurface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Material Details",
                        style = TrelloText.BoardName,
                        color = TrelloColors.TextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TrelloColors.Card,
                    titleContentColor = TrelloColors.TextPrimary,
                    navigationIconContentColor = TrelloColors.TextPrimary,
                    actionIconContentColor = TrelloColors.TextPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (material != null) {
                        IconButton(onClick = { onNavigateToEdit(id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (material == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val composeLocale = ComposeLocale.current
            val dateFormat = remember(composeLocale) {
                SimpleDateFormat("MMM dd, yyyy, h:mm a", Locale.getDefault())
            }
            val formattedDate = dateFormat.format(Date(material.dueDate))
            val dueColor = dueDateColor(
                material.dueDate,
                System.currentTimeMillis(),
                material.progress
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = material.title,
                    style = TrelloText.SheetTitle,
                    color = TrelloColors.TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TypeChip(type = material.type, customTypeName = material.customTypeName)
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = dueColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Due: $formattedDate",
                        style = TrelloText.Badge,
                        color = dueColor
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PROGRESS",
                        style = TrelloText.LabelUpper,
                        color = TrelloColors.TextSecondary
                    )
                    ProgressControl(
                        progress = material.progress,
                        onProgressChange = { viewModel.updateProgress(material, it) }
                    )
                }
                Column {
                    Text(
                        text = "NOTES",
                        style = TrelloText.LabelUpper,
                        color = TrelloColors.TextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = material.notes.ifBlank { "No notes" },
                        style = TrelloText.Body,
                        color = TrelloColors.TextPrimary
                    )
                }

                if (attachments.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ATTACHMENTS",
                            style = TrelloText.LabelUpper,
                            color = TrelloColors.TextSecondary
                        )
                        attachments.forEach { attachment ->
                            AttachmentItem(
                                fileName = attachment.fileName,
                                mimeType = attachment.mimeType,
                                fileSize = attachment.fileSize,
                                thumbnailFile = viewModel.fileFor(attachment.storedName),
                                onClick = { viewModel.openAttachment(context, attachment) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
