package com.mistakechallenge.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mistakechallenge.data.db.dao.MistakeDao
import com.mistakechallenge.data.db.dao.ProjectDao
import com.mistakechallenge.data.db.entity.Mistake
import com.mistakechallenge.data.db.entity.Project

@Database(
    entities = [Project::class, Mistake::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao
    abstract fun mistakeDao(): MistakeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mistake_challenge_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
