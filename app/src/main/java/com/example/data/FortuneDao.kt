package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FortuneDao {
    @Query("SELECT * FROM fortunes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FortuneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FortuneEntity): Long

    @Update
    suspend fun update(entity: FortuneEntity)

    @Query("UPDATE fortunes SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE fortunes SET feedback = :feedback WHERE id = :id")
    suspend fun setFeedback(id: Long, feedback: Int)

    @Query("DELETE FROM fortunes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PlayerProgressDao {
    @Query("SELECT * FROM player_progress WHERE id = 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getProgressOnce(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PlayerProgressEntity)
}
