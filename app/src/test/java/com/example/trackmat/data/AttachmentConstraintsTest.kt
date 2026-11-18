package com.example.trackmat.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class AttachmentConstraintsTest {

    @Test
    fun acceptsSupportedMimeTypes() {
        assertTrue(AttachmentConstraints.isAllowedMimeType("application/pdf"))
        assertTrue(
            AttachmentConstraints.isAllowedMimeType(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            )
        )
        assertTrue(AttachmentConstraints.isAllowedMimeType("video/mp4"))
        assertTrue(AttachmentConstraints.isAllowedMimeType("image/jpeg"))
        assertTrue(AttachmentConstraints.isAllowedMimeType("image/png"))
        assertTrue(AttachmentConstraints.isAllowedMimeType("IMAGE/WEBP"))
    }

    @Test
    fun rejectsUnsupportedMimeTypes() {
        assertFalse(AttachmentConstraints.isAllowedMimeType("application/zip"))
        assertFalse(AttachmentConstraints.isAllowedMimeType("text/plain"))
        assertFalse(AttachmentConstraints.isAllowedMimeType(null))
        assertFalse(AttachmentConstraints.isAllowedMimeType(""))
    }

    @Test
    fun resolvesMimeTypeFromFileNameWhenPickerIsGeneric() {
        val mime = AttachmentConstraints.resolveMimeType(
            declaredMimeType = "application/octet-stream",
            fileName = "lecture.docx"
        )
        assertEquals(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            mime
        )
    }

    @Test
    fun rejectsFilesOverSizeLimit() {
        assertTrue(AttachmentConstraints.isAllowedSize(0))
        assertTrue(AttachmentConstraints.isAllowedSize(AttachmentConstraints.MAX_FILE_SIZE_BYTES))
        assertFalse(AttachmentConstraints.isAllowedSize(AttachmentConstraints.MAX_FILE_SIZE_BYTES + 1))
        assertEquals(
            "Files must be 100 MB or smaller.",
            AttachmentConstraints.rejectionReason("application/pdf", AttachmentConstraints.MAX_FILE_SIZE_BYTES + 1)
        )
        assertNull(AttachmentConstraints.rejectionReason("application/pdf", 1024L))
    }

    @Test
    fun copyWithLimitStopsWhenFileIsTooLarge() {
        val tooBig = ByteArray(16)
        val copied = AttachmentStorage.copyWithLimit(
            input = ByteArrayInputStream(tooBig),
            output = ByteArrayOutputStream(),
            maxBytes = 8
        )
        assertNull(copied)
    }

    @Test
    fun copyWithLimitCopiesWholeStreamWhenUnderLimit() {
        val data = ByteArray(16) { it.toByte() }
        val output = ByteArrayOutputStream()
        val copied = AttachmentStorage.copyWithLimit(
            input = ByteArrayInputStream(data),
            output = output,
            maxBytes = 16
        )
        assertEquals(16L, copied)
        assertTrue(output.toByteArray().contentEquals(data))
    }
}
