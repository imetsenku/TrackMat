package com.example.trackmat.data

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.util.UUID

data class PendingAttachment(
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val fileSize: Long
)

sealed interface CopyResult {
    data class Success(
        val storedName: String,
        val fileName: String,
        val mimeType: String,
        val fileSize: Long
    ) : CopyResult

    data class Rejected(val reason: String) : CopyResult
}

class AttachmentStorage(private val context: Context) {

    private val attachmentsDir: File
        get() = File(context.filesDir, ATTACHMENTS_DIR).apply { mkdirs() }

    fun fileFor(storedName: String): File = File(attachmentsDir, storedName)

    fun inspect(uri: Uri): CopyResult {
        val metadata = queryMetadata(uri)
        val mimeType = AttachmentConstraints.resolveMimeType(metadata.mimeType, metadata.fileName)
            ?: return CopyResult.Rejected(
                AttachmentConstraints.rejectionReason(metadata.mimeType, metadata.size)
                    ?: "This file type isn't supported. Use PDF, DOCX, MP4, or an image."
            )
        val reason = AttachmentConstraints.rejectionReason(mimeType, metadata.size)
        if (reason != null) {
            return CopyResult.Rejected(reason)
        }
        return CopyResult.Success(
            storedName = "",
            fileName = metadata.fileName,
            mimeType = mimeType,
            fileSize = metadata.size ?: 0L
        )
    }

    fun copyFromUri(uri: Uri): CopyResult {
        val inspected = inspect(uri)
        if (inspected is CopyResult.Rejected) {
            return inspected
        }
        val success = inspected as CopyResult.Success
        val extension = AttachmentConstraints.extensionFor(success.mimeType, success.fileName)
        val storedName = "${UUID.randomUUID()}.$extension"
        val destination = fileFor(storedName)

        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    val copied = copyWithLimit(input, output, AttachmentConstraints.MAX_FILE_SIZE_BYTES)
                    if (copied == null) {
                        destination.delete()
                        return CopyResult.Rejected("Files must be 100 MB or smaller.")
                    }
                    CopyResult.Success(
                        storedName = storedName,
                        fileName = success.fileName,
                        mimeType = success.mimeType,
                        fileSize = copied
                    )
                }
            } ?: CopyResult.Rejected("Couldn't read this file.")
        } catch (_: IOException) {
            destination.delete()
            CopyResult.Rejected("Couldn't save this file.")
        }
    }

    fun delete(storedName: String) {
        val file = fileFor(storedName)
        if (file.exists()) {
            file.delete()
        }
    }

    fun open(context: Context, attachment: MaterialAttachment): Boolean {
        val file = fileFor(attachment.storedName)
        if (!file.exists()) {
            return false
        }
        val uri = FileProvider.getUriForFile(
            context,
            authority(context),
            file
        )
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, attachment.mimeType)
            clipData = ClipData.newRawUri(attachment.fileName, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return try {
            context.startActivity(Intent.createChooser(viewIntent, "Open ${attachment.fileName}"))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun queryMetadata(uri: Uri): FileMetadata {
        val declaredMime = context.contentResolver.getType(uri)
        var fileName = "attachment"
        var size: Long? = null
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) {
                    cursor.getString(nameIndex)?.takeIf { it.isNotBlank() }?.let { fileName = it }
                }
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    val columnSize = cursor.getLong(sizeIndex)
                    if (columnSize >= 0) {
                        size = columnSize
                    }
                }
            }
        }
        return FileMetadata(
            fileName = fileName,
            mimeType = declaredMime,
            size = size
        )
    }

    private data class FileMetadata(
        val fileName: String,
        val mimeType: String?,
        val size: Long?
    )

    companion object {
        const val ATTACHMENTS_DIR = "attachments"

        fun authority(context: Context): String = "${context.packageName}.fileprovider"

        fun copyWithLimit(
            input: java.io.InputStream,
            output: java.io.OutputStream,
            maxBytes: Long
        ): Long? {
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > maxBytes) {
                    return null
                }
                output.write(buffer, 0, read)
            }
            return total
        }
    }
}
