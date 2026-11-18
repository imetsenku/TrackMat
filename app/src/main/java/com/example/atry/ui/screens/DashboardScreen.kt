package com.example.atry.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.atry.data.LearningMaterial
import com.example.atry.ui.FilterType
import com.example.atry.ui.LearningMaterialViewModel
import java.text.SimpleDateFormat
import java.util.*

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

    var showFilterMenu by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Learning Materials") },
                actions = {
                    IconButton(onClick = { showFilterMenu = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                    DropdownMenu(
                        expanded = showFilterMenu,
                        onDismissRequest = { showFilterMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All" + if (filterType == FilterType.ALL) " (Active)" else "") },
                            onClick = {
                                viewModel.setFilterType(FilterType.ALL)
                                showFilterMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Assignments" + if (filterType == FilterType.ASSIGNMENT) " (Active)" else "") },
                            onClick = {
                                viewModel.setFilterType(FilterType.ASSIGNMENT)
                                showFilterMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Activities" + if (filterType == FilterType.ACTIVITY) " (Active)" else "") },
                            onClick = {
                                viewModel.setFilterType(FilterType.ACTIVITY)
                                showFilterMenu = false
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add Material")
            }
        }
    ) { innerPadding ->
        if (materials.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No materials found", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                contentPadding = innerPadding,
                modifier = Modifier.fillMaxSize()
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

@Composable
fun MaterialItem(
    material: LearningMaterial,
    attachmentCount: Int,
    onClick: () -> Unit
) {
    val composeLocale = ComposeLocale.current
    val dateFormat = remember(composeLocale) {
        SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    }
    val formattedDate = dateFormat.format(Date(material.dueDate))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = material.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Badge(
                    containerColor = if (material.type == com.example.atry.data.MaterialType.ASSIGNMENT)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = material.type.name,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Due: $formattedDate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (attachmentCount > 0) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = attachmentCount.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
