package com.example.trackmat.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TrelloScheme = lightColorScheme(
    primary = TrelloColors.Action,
    onPrimary = Color.White,
    primaryContainer = TrelloColors.ActionTint,
    onPrimaryContainer = TrelloColors.Action,
    background = TrelloColors.ListSurface,
    onBackground = TrelloColors.TextPrimary,
    surface = TrelloColors.Card,
    onSurface = TrelloColors.TextPrimary,
    surfaceVariant = TrelloColors.ListSurface,
    onSurfaceVariant = TrelloColors.TextSecondary,
    outline = TrelloColors.Border,
    outlineVariant = TrelloColors.Divider,
    error = TrelloColors.Overdue,
    onError = Color.White
)

@Composable
fun TrackMatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TrelloScheme,
        typography = TrelloTypography,
        content = content
    )
}

@Composable
fun SystemBarContent(lightIcons: Boolean) {
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !lightIcons
        controller.isAppearanceLightNavigationBars = !lightIcons
    }
}
