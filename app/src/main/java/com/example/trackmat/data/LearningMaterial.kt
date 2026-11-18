package com.example.trackmat.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MaterialType {
    ASSIGNMENT,
    ACTIVITY,
    EXERCISE,
    PROJECT,
    CUSTOM
}

fun MaterialType.menuLabel(): String = when (this) {
    MaterialType.ASSIGNMENT -> "Assignment"
    MaterialType.ACTIVITY -> "Activity"
    MaterialType.EXERCISE -> "Exercise"
    MaterialType.PROJECT -> "Project"
    MaterialType.CUSTOM -> "Custom Material Type"
}

fun MaterialType.displayLabel(customTypeName: String): String = when (this) {
    MaterialType.CUSTOM -> customTypeName.trim().ifBlank { "Custom" }
    else -> menuLabel()
}

enum class TaskProgress {
    NOT_STARTED,
    IN_PROGRESS,
    FINISHED
}

fun TaskProgress.label(): String = when (this) {
    TaskProgress.NOT_STARTED -> "Not started"
    TaskProgress.IN_PROGRESS -> "In progress"
    TaskProgress.FINISHED -> "Finished"
}

@Entity(tableName = "learning_materials")
data class LearningMaterial(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val type: MaterialType,
    val customTypeName: String = "",
    val notes: String,
    val dueDate: Long,
    val progress: TaskProgress = TaskProgress.NOT_STARTED
)
