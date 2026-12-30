package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.domain.OracleRarityMap

@Database(
    entities = [FortuneEntity::class, PlayerProgressEntity::class],
    version = 2,
    exportSchema = false
)
abstract class OracleDatabase : RoomDatabase() {
    abstract fun fortuneDao(): FortuneDao
    abstract fun playerProgressDao(): PlayerProgressDao

    companion object {
        @Volatile
        private var INSTANCE: OracleDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE fortunes ADD COLUMN feedback INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE fortunes ADD COLUMN comboId TEXT")
                db.execSQL("ALTER TABLE fortunes ADD COLUMN maxRarity TEXT NOT NULL DEFAULT 'COMMON'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS player_progress (
                        id INTEGER NOT NULL PRIMARY KEY,
                        unlockedCharmIdsCsv TEXT NOT NULL,
                        discoveredComboIdsCsv TEXT NOT NULL,
                        lastVisitDate TEXT NOT NULL,
                        streakDays INTEGER NOT NULL,
                        lastGiftDate TEXT NOT NULL,
                        rollsUsedToday INTEGER NOT NULL,
                        lastRollDate TEXT NOT NULL,
                        ritualEnabled INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                val starterCsv = OracleRarityMap.starterCommonIds.joinToString(",")
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO player_progress
                    (id, unlockedCharmIdsCsv, discoveredComboIdsCsv, lastVisitDate, streakDays, lastGiftDate, rollsUsedToday, lastRollDate, ritualEnabled)
                    VALUES (1, '$starterCsv', '', '', 1, '', 0, '', 1)
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): OracleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OracleDatabase::class.java,
                    "oracle_archive.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
