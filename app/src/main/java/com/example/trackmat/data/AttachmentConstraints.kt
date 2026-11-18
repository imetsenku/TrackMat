package com.example.trackmat.data

object AttachmentConstraints {
    const val MAX_FILE_SIZE_BYTES = 100L * 1024 * 1024

    private val allowedExactMimeTypes = setOf(
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "video/mp4",
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp",
        "image/gif",
        "image/heic",
        "image/heif"
    )

    fun normalizeMimeType(mimeType: String?): String? {
        return mimeType
            ?.lowercase()
            ?.substringBefore(';')
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    fun mimeTypeFromFileName(fileName: String): String? {
        val extension = fileName.substringAfterLast('.', missingDelimiterValue = "")
            .lowercase()
        return when (extension) {
            "pdf" -> "application/pdf"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "mp4" -> "video/mp4"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "heic" -> "image/heic"
            "heif" -> "image/heif"
            else -> null
        }
    }

    fun resolveMimeType(declaredMimeType: String?, fileName: String): String? {
        val declared = normalizeMimeType(declaredMimeType)
        if (isAllowedMimeType(declared)) {
            return if (declared == "image/jpg") "image/jpeg" else declared
        }
        return mimeTypeFromFileName(fileName)
    }

    fun isAllowedMimeType(mimeType: String?): Boolean {
        val mime = normalizeMimeType(mimeType) ?: return false
        return mime in allowedExactMimeTypes
    }

    fun isAllowedSize(sizeBytes: Long): Boolean {
        return sizeBytes >= 0 && sizeBytes <= MAX_FILE_SIZE_BYTES
    }

    fun extensionFor(mimeType: String, fileName: String): String {
        val fromName = fileName.substringAfterLast('.', missingDelimiterValue = "")
        if (fromName.isNotBlank() && fromName.length <= 5) {
            return fromName.lowercase()
        }
        return when (normalizeMimeType(mimeType)) {
            "application/pdf" -> "pdf"
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx"
            "video/mp4" -> "mp4"
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            "image/heic" -> "heic"
            "image/heif" -> "heif"
            else -> "bin"
        }
    }

    fun rejectionReason(mimeType: String?, sizeBytes: Long?): String? {
        if (!isAllowedMimeType(mimeType)) {
            return "This file type isn't supported. Use PDF, DOCX, MP4, or an image."
        }
        if (sizeBytes != null && !isAllowedSize(sizeBytes)) {
            return "Files must be 100 MB or smaller."
        }
        return null
    }
}
