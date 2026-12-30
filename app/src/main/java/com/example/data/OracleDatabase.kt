package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FortuneEntity::class], version = 1, exportSchema = false)
abstract class OracleDatabase : RoomDatabase() {
    abstract fun fortuneDao(): FortuneDao

    companion object {
        @Volatile
        private var INSTANCE: OracleDatabase? = null

        fun getInstance(context: Context): OracleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OracleDatabase::class.java,
                    "oracle_archive.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
