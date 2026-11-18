package com.example.trackmat.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.trackmat.data.LearningMaterial
import com.example.trackmat.data.label
import com.example.trackmat.ui.FilterType
import com.example.trackmat.ui.LearningMaterialViewModel
import com.example.trackmat.ui.TypeLabelBar
import com.example.trackmat.ui.dueDateColor
import com.example.trackmat.ui.menuLabel
import com.example.trackmat.ui.theme.SystemBarContent
import com.example.trackmat.ui.theme.TrelloColors
import com.example.trackmat.ui.theme.TrelloText
import java.text.SimpleDateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: LearningMaterialViewModel,
    onNavigateToDetails: (Int) -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val materials by viewModel.materials.collectAsState()
    val filterType by viewModel.filterType.collectAsState()
    val attachmentCounts by viewModel.attachmentCounts.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    ObserveUserMessage(viewModel, snackbarHostState)
    SystemBarContent(lightIcons = true)

    var showFilterMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = TrelloColors.BoardBlue,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Learning Materials",
                        style = TrelloText.BoardName,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TrelloColors.BoardBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .clickable { showFilterMenu = true }
                                .height(32.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text("Filter", style = TrelloText.Badge, color = Color.White)
                        }
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false }
                        ) {
                            FilterType.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            option.menuLabel() +
                                                if (filterType == option) " (Active)" else ""
                                        )
                                    },
                                    onClick = {
                                        viewModel.setFilterType(option)
                                        showFilterMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(8.dp),
                containerColor = TrelloColors.Action,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Material")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(TrelloColors.BoardBlue)
        ) {
            if (materials.isEmpty()) {
                Text(
                    text = "No materials found",
                    style = TrelloText.Body,
                    color = TrelloColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 48.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(TrelloColors.Sunken)
                        .padding(horizontal = 16.dp, vertical = 32.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(materials, key = { it.id }) { material ->
                        MaterialItem(
                            material = material,
                            attachmentCount = attachmentCounts[material.id] ?: 0,
                            onClick = { onNavigateToDetails(material.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MaterialItem(
    material: LearningMaterial,
    attachmentCount: Int,
    onClick: () -> Unit
) {
    val composeLocale = ComposeLocale.current
    val dateFormat = remember(composeLocale) {
        SimpleDateFormat("MMM dd, yyyy, h:mm a", java.util.Locale.getDefault())
    }
    val formattedDate = dateFormat.format(Date(material.dueDate))
    val dueColor = dueDateColor(
        material.dueDate,
        System.currentTimeMillis(),
        material.progress
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .shadow(
                elevation = 1.dp,
                shape = RoundedCornerShape(8.dp),
                ambientColor = TrelloColors.ShadowNavy,
                spotColor = TrelloColors.ShadowNavy
            )
            .clip(RoundedCornerShape(8.dp))
            .background(TrelloColors.Card)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TypeLabelBar(material.type)
        Text(
            text = material.title,
            style = TrelloText.CardTitle,
            color = TrelloColors.TextPrimary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = material.progress.label(),
            style = TrelloText.Badge,
            color = TrelloColors.TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = dueColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = formattedDate,
                style = TrelloText.Badge,
                color = dueColor,
                modifier = Modifier.weight(1f)
            )
            if (attachmentCount > 0) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = TrelloColors.TextSecondary
                )
                Text(
                    text = attachmentCount.toString(),
                    style = TrelloText.Badge,
                    color = TrelloColors.TextSecondary
                )
            }
        }
    }
}
