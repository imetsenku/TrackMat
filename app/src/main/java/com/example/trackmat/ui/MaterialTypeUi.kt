package com.example.trackmat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.trackmat.data.MaterialType
import com.example.trackmat.data.displayLabel
import com.example.trackmat.ui.theme.TrelloColors
import com.example.trackmat.ui.theme.TrelloText

fun MaterialType.labelColor(): Color = when (this) {
    MaterialType.ASSIGNMENT -> TrelloColors.LabelRed
    MaterialType.ACTIVITY -> TrelloColors.LabelGreen
    MaterialType.EXERCISE -> TrelloColors.LabelYellow
    MaterialType.PROJECT -> TrelloColors.LabelBlue
    MaterialType.CUSTOM -> TrelloColors.LabelPurple
}

@Composable
fun TypeLabelBar(
    type: MaterialType,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .size(width = 36.dp, height = 8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(type.labelColor())
    )
}

@Composable
fun TypeChip(
    type: MaterialType,
    customTypeName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .clip(RoundedCornerShape(4.dp))
            .background(TrelloColors.Sunken)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TypeLabelBar(type)
        Text(
            text = type.displayLabel(customTypeName),
            style = TrelloText.Badge,
            color = TrelloColors.TextPrimary
        )
    }
}
