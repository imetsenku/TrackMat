package com.example.atry.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [LearningMaterial::class, MaterialAttachment::class],
    version = 2,
    exportSchema = false
)
abstract class LearningMaterialDatabase : RoomDatabase() {
    abstract fun learningMaterialDao(): LearningMaterialDao

    companion object {
        @Volatile
        private var INSTANCE: LearningMaterialDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS material_attachments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        materialId INTEGER NOT NULL,
                        fileName TEXT NOT NULL,
                        mimeType TEXT NOT NULL,
                        storedName TEXT NOT NULL,
                        fileSize INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(materialId) REFERENCES learning_materials(id) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_material_attachments_materialId ON material_attachments (materialId)"
                )
            }
        }

        fun getDatabase(context: Context): LearningMaterialDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LearningMaterialDatabase::class.java,
                    "learning_material_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
