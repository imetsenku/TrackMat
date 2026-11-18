package com.example.trackmat.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "material_attachments",
    foreignKeys = [
        ForeignKey(
            entity = LearningMaterial::class,
            parentColumns = ["id"],
            childColumns = ["materialId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("materialId")]
)
data class MaterialAttachment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val materialId: Int,
    val fileName: String,
    val mimeType: String,
    val storedName: String,
    val fileSize: Long,
    val createdAt: Long
)

data class AttachmentCount(
    val materialId: Int,
    val count: Int
)
