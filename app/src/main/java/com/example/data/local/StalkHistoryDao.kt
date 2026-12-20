package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StalkHistoryDao {
    @Query("SELECT * FROM stalk_history ORDER BY isFavorite DESC, lastCheckedAt DESC")
    fun observeAll(): Flow<List<StalkHistoryEntity>>

    @Query("SELECT * FROM stalk_history WHERE accountKey = :key LIMIT 1")
    suspend fun getByKey(key: String): StalkHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: StalkHistoryEntity)

    @Query("UPDATE stalk_history SET isFavorite = :favorite WHERE accountKey = :key")
    suspend fun setFavorite(key: String, favorite: Boolean)

    @Query("DELETE FROM stalk_history WHERE accountKey = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM stalk_history")
    suspend fun clearAll()
}
