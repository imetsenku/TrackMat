package com.example.atry.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.atry.ui.LearningMaterialViewModel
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

    Surface(
        modifier = clickModifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatFileSize(fileSize),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Close, contentDescription = "Remove $fileName")
                }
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
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Icon(
            imageVector = iconForMime(mimeType),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

fun iconForMime(mimeType: String) = when {
    mimeType == "application/pdf" -> Icons.Default.PictureAsPdf
    mimeType == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" ->
        Icons.Default.Description
    mimeType.startsWith("video/") -> Icons.Default.Videocam
    mimeType.startsWith("image/") -> Icons.Default.Image
    else -> Icons.Default.AttachFile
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
