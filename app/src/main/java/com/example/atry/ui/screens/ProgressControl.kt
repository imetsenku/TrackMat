package com.example.atry.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.atry.data.TaskProgress
import com.example.atry.data.label
import com.example.atry.ui.theme.TrelloColors
import com.example.atry.ui.theme.TrelloText

@Composable
fun ProgressControl(
    progress: TaskProgress,
    onProgressChange: (TaskProgress) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = TaskProgress.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = progress == option,
                onClick = { onProgressChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = TrelloColors.ActionTint,
                    activeContentColor = TrelloColors.Action,
                    activeBorderColor = TrelloColors.Action,
                    inactiveContainerColor = TrelloColors.Card,
                    inactiveContentColor = TrelloColors.TextPrimary,
                    inactiveBorderColor = TrelloColors.Border
                ),
                icon = {},
                label = {
                    Text(
                        text = option.label(),
                        style = TrelloText.Badge
                    )
                }
            )
        }
    }
}
