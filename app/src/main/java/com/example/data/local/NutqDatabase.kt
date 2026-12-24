package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TopicEntity::class,
        StudyTermEntity::class,
        VoicePreferencesEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class NutqDatabase : RoomDatabase() {
    abstract fun topicDao(): TopicDao
    abstract fun studyTermDao(): StudyTermDao
    abstract fun voicePreferencesDao(): VoicePreferencesDao

    companion object {
        private const val DB_NAME = "nutq_studio.db"

        @Volatile
        private var instance: NutqDatabase? = null

        fun getInstance(context: Context): NutqDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NutqDatabase::class.java,
                    DB_NAME,
                ).build().also { instance = it }
            }
        }
    }
}
