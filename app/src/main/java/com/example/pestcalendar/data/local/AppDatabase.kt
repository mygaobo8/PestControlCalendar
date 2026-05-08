package com.example.pestcalendar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DatasetMetaEntity::class,
        CropEntity::class,
        PestEntity::class,
        ControlNodeEntity::class,
        SourceEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pestDao(): PestDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pest_calendar.db"
                ).fallbackToDestructiveMigration().build().also { db ->
                    instance = db
                }
            }
        }
    }
}
