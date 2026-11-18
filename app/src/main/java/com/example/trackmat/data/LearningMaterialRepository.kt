package com.example.trackmat.data

import android.net.Uri
import kotlinx.coroutines.flow.Flow

class LearningMaterialRepository(
    private val dao: LearningMaterialDao,
    private val attachmentStorage: AttachmentStorage
) {

    fun getAllMaterials(): Flow<List<LearningMaterial>> {
        return dao.getAllMaterials()
    }

    fun getMaterialById(id: Int): Flow<LearningMaterial?> {
        return dao.getMaterialById(id)
    }

    fun getMaterialsByType(type: MaterialType): Flow<List<LearningMaterial>> {
        return dao.getMaterialsByType(type)
    }

    fun getAttachmentsForMaterial(materialId: Int): Flow<List<MaterialAttachment>> {
        return dao.getAttachmentsForMaterial(materialId)
    }

    fun getAttachmentCounts(): Flow<List<AttachmentCount>> {
        return dao.getAttachmentCounts()
    }

    suspend fun insertMaterial(material: LearningMaterial): Long {
        return dao.insertMaterial(material)
    }

    suspend fun updateMaterial(material: LearningMaterial) {
        dao.updateMaterial(material)
    }

    suspend fun deleteMaterial(material: LearningMaterial) {
        val attachments = dao.getAttachmentsForMaterialOnce(material.id)
        attachments.forEach { attachmentStorage.delete(it.storedName) }
        dao.deleteMaterial(material)
    }

    fun inspectUri(uri: Uri): CopyResult {
        return attachmentStorage.inspect(uri)
    }

    fun fileFor(storedName: String) = attachmentStorage.fileFor(storedName)

    fun openAttachment(context: android.content.Context, attachment: MaterialAttachment): Boolean {
        return attachmentStorage.open(context, attachment)
    }

    suspend fun addAttachmentsFromUris(materialId: Int, uris: List<Uri>): List<String> {
        val errors = mutableListOf<String>()
        uris.forEach { uri ->
            when (val result = attachmentStorage.copyFromUri(uri)) {
                is CopyResult.Success -> {
                    dao.insertAttachment(
                        MaterialAttachment(
                            materialId = materialId,
                            fileName = result.fileName,
                            mimeType = result.mimeType,
                            storedName = result.storedName,
                            fileSize = result.fileSize,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                }
                is CopyResult.Rejected -> errors += result.reason
            }
        }
        return errors
    }

    suspend fun deleteAttachments(attachments: List<MaterialAttachment>) {
        attachments.forEach { attachment ->
            attachmentStorage.delete(attachment.storedName)
            dao.deleteAttachment(attachment)
        }
    }
}
