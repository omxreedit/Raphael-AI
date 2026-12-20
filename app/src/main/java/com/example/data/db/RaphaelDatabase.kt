package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConversationEntity::class,
        MessageEntity::class,
        MemoryEntity::class,
        TaskEntity::class,
        FileRecordEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class RaphaelDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun memoryDao(): MemoryDao
    abstract fun taskDao(): TaskDao
    abstract fun fileRecordDao(): FileRecordDao

    companion object {
        @Volatile
        private var instance: RaphaelDatabase? = null

        fun getInstance(context: Context): RaphaelDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RaphaelDatabase::class.java,
                    "raphael_core.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
            }
    }
}
