package com.example.atry.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.atry.data.MaterialType

@Composable
fun MaterialType.badgeContainerColor(): Color = when (this) {
    MaterialType.ASSIGNMENT -> MaterialTheme.colorScheme.primaryContainer
    MaterialType.ACTIVITY -> MaterialTheme.colorScheme.secondaryContainer
    MaterialType.EXERCISE -> MaterialTheme.colorScheme.surfaceVariant
    MaterialType.PROJECT -> MaterialTheme.colorScheme.inversePrimary
    MaterialType.CUSTOM -> MaterialTheme.colorScheme.tertiaryContainer
}
