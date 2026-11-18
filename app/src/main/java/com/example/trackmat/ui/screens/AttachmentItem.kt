package com.example.trackmat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.trackmat.ui.LearningMaterialViewModel
import com.example.trackmat.ui.theme.TrelloColors
import com.example.trackmat.ui.theme.TrelloText
import java.io.File
import java.util.Locale

@Composable
fun AttachmentItem(
    fileName: String,
    mimeType: String,
    fileSize: Long,
    modifier: Modifier = Modifier,
    thumbnailFile: File? = null,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null
) {
    val clickModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Row(
        modifier = clickModifier
            .fillMaxWidth()
            .shadow(
                1.dp,
                RoundedCornerShape(8.dp),
                ambientColor = TrelloColors.ShadowNavy,
                spotColor = TrelloColors.ShadowNavy
            )
            .clip(RoundedCornerShape(8.dp))
            .background(TrelloColors.Card)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AttachmentPreview(
            fileName = fileName,
            mimeType = mimeType,
            thumbnailFile = thumbnailFile
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fileName,
                style = TrelloText.CardTitle,
                color = TrelloColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatFileSize(fileSize),
                style = TrelloText.Caption,
                color = TrelloColors.TextTertiary
            )
        }
        if (onRemove != null) {
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Remove $fileName",
                    tint = TrelloColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun AttachmentPreview(
    fileName: String,
    mimeType: String,
    thumbnailFile: File?
) {
    if (mimeType.startsWith("image/") && thumbnailFile != null && thumbnailFile.exists()) {
        AsyncImage(
            model = thumbnailFile,
            contentDescription = fileName,
            modifier = Modifier
                .size(width = 40.dp, height = 32.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        val isPdf = mimeType == "application/pdf"
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 32.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (isPdf) TrelloColors.LabelRed else TrelloColors.LabelBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isPdf) "PDF" else "FILE",
                style = TrelloText.Caption,
                color = Color.White
            )
        }
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kilobytes = bytes / 1024.0
    if (kilobytes < 1024) {
        return String.format(Locale.US, "%.1f KB", kilobytes)
    }
    return String.format(Locale.US, "%.1f MB", kilobytes / 1024.0)
}

@Composable
fun ObserveUserMessage(
    viewModel: LearningMaterialViewModel,
    snackbarHostState: SnackbarHostState
) {
    val userMessage by viewModel.userMessage.collectAsState()
    LaunchedEffect(userMessage) {
        val message = userMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeUserMessage()
    }
}
