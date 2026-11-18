package com.example.trackmat.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningMaterialDao {
    @Query("SELECT * FROM learning_materials")
    fun getAllMaterials(): Flow<List<LearningMaterial>>

    @Query("SELECT * FROM learning_materials WHERE id = :id")
    fun getMaterialById(id: Int): Flow<LearningMaterial?>

    @Query("SELECT * FROM learning_materials WHERE type = :type")
    fun getMaterialsByType(type: MaterialType): Flow<List<LearningMaterial>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: LearningMaterial): Long

    @Update
    suspend fun updateMaterial(material: LearningMaterial)

    @Delete
    suspend fun deleteMaterial(material: LearningMaterial)

    @Query("SELECT * FROM material_attachments WHERE materialId = :materialId ORDER BY createdAt ASC")
    fun getAttachmentsForMaterial(materialId: Int): Flow<List<MaterialAttachment>>

    @Query("SELECT * FROM material_attachments WHERE materialId = :materialId ORDER BY createdAt ASC")
    suspend fun getAttachmentsForMaterialOnce(materialId: Int): List<MaterialAttachment>

    @Query("SELECT materialId, COUNT(*) as count FROM material_attachments GROUP BY materialId")
    fun getAttachmentCounts(): Flow<List<AttachmentCount>>

    @Insert
    suspend fun insertAttachment(attachment: MaterialAttachment)

    @Delete
    suspend fun deleteAttachment(attachment: MaterialAttachment)
}
