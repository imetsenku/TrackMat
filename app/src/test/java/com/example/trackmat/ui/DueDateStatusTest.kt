package com.example.trackmat.ui

import com.example.trackmat.data.TaskProgress
import com.example.trackmat.ui.theme.TrelloColors
import org.junit.Assert.assertEquals
import org.junit.Test

class DueDateStatusTest {

    private val now = 1_700_000_000_000L

    @Test
    fun overdueWhenDueDateIsBeforeNow() {
        assertEquals(DueDateStatus.OVERDUE, dueDateStatus(now - 1, now))
    }

    @Test
    fun dueSoonWhenWithinTwentyFourHoursInclusive() {
        assertEquals(DueDateStatus.DUE_SOON, dueDateStatus(now, now))
        assertEquals(DueDateStatus.DUE_SOON, dueDateStatus(now + DUE_SOON_WINDOW_MS, now))
    }

    @Test
    fun laterWhenMoreThanTwentyFourHoursAway() {
        assertEquals(DueDateStatus.LATER, dueDateStatus(now + DUE_SOON_WINDOW_MS + 1, now))
    }

    @Test
    fun finishedUsesSecondaryTextEvenWhenOverdueOrDueSoon() {
        assertEquals(
            TrelloColors.TextSecondary,
            dueDateColor(now - 1, now, TaskProgress.FINISHED)
        )
        assertEquals(
            TrelloColors.TextSecondary,
            dueDateColor(now + 1, now, TaskProgress.FINISHED)
        )
    }

    @Test
    fun unfinishedKeepsDueDateColor() {
        assertEquals(
            TrelloColors.Overdue,
            dueDateColor(now - 1, now, TaskProgress.NOT_STARTED)
        )
        assertEquals(
            TrelloColors.DueSoon,
            dueDateColor(now + 1, now, TaskProgress.IN_PROGRESS)
        )
    }
}
