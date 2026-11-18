package com.example.trackmat.ui

import androidx.compose.ui.graphics.Color
import com.example.trackmat.data.TaskProgress
import com.example.trackmat.ui.theme.TrelloColors

enum class DueDateStatus {
    OVERDUE,
    DUE_SOON,
    LATER
}

const val DUE_SOON_WINDOW_MS = 24L * 60L * 60L * 1000L

fun dueDateStatus(dueDateMillis: Long, nowMillis: Long): DueDateStatus = when {
    dueDateMillis < nowMillis -> DueDateStatus.OVERDUE
    dueDateMillis - nowMillis <= DUE_SOON_WINDOW_MS -> DueDateStatus.DUE_SOON
    else -> DueDateStatus.LATER
}

fun DueDateStatus.color(): Color = when (this) {
    DueDateStatus.OVERDUE -> TrelloColors.Overdue
    DueDateStatus.DUE_SOON -> TrelloColors.DueSoon
    DueDateStatus.LATER -> TrelloColors.TextSecondary
}

fun dueDateColor(dueDateMillis: Long, nowMillis: Long, progress: TaskProgress): Color {
    if (progress == TaskProgress.FINISHED) return TrelloColors.TextSecondary
    return dueDateStatus(dueDateMillis, nowMillis).color()
}
