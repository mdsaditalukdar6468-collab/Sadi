package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        GroupSettingsEntity::class,
        MessageEntity::class,
        JoinRequestEntity::class,
        PrivateMessageEntity::class
    ],
    version = 2, // Upgraded version for Destructive Migration to apply new schemas
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun groupSettingsDao(): GroupSettingsDao
    abstract fun messageDao(): MessageDao
    abstract fun joinRequestDao(): JoinRequestDao
    abstract fun privateMessageDao(): PrivateMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "we_are_friends_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
