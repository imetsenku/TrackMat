package com.example.trackmat.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.trackmat.ui.navigation.MaterialDashboard
import com.example.trackmat.ui.navigation.MaterialDetails
import com.example.trackmat.ui.navigation.MaterialEdit
import com.example.trackmat.ui.screens.DashboardScreen
import com.example.trackmat.ui.screens.DetailsScreen
import com.example.trackmat.ui.screens.EditScreen
import com.example.trackmat.ui.theme.TrelloColors
import com.example.trackmat.ui.theme.TrelloText

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(MaterialDashboard)
    val viewModel: LearningMaterialViewModel = viewModel(factory = LearningMaterialViewModel.Factory)

    // Setup ListDetailSceneStrategy
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        sceneStrategies = listOf(listDetailStrategy),
        entryProvider = entryProvider {
            entry<MaterialDashboard>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Select a material to view details",
                                style = TrelloText.Body,
                                color = TrelloColors.TextSecondary
                            )
                        }
                    }
                )
            ) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToDetails = { id ->
                        backStack.add(MaterialDetails(id))
                    },
                    onNavigateToAdd = {
                        backStack.add(MaterialEdit(null))
                    }
                )
            }

            entry<MaterialDetails>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { key ->
                DetailsScreen(
                    id = key.id,
                    viewModel = viewModel,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateToEdit = { id ->
                        backStack.add(MaterialEdit(id))
                    }
                )
            }

            entry<MaterialEdit>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { key ->
                EditScreen(
                    id = key.id,
                    viewModel = viewModel,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onDeleted = {
                        while (backStack.lastOrNull() != MaterialDashboard) {
                            backStack.removeLastOrNull() ?: break
                        }
                    }
                )
            }
        }
    )
}
