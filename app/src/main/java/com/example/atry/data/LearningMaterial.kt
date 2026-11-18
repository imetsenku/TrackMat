package com.example.atry.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MaterialType {
    ASSIGNMENT,
    ACTIVITY
}

@Entity(tableName = "learning_materials")
data class LearningMaterial(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val type: MaterialType,
    val notes: String,
    val dueDate: Long
)
