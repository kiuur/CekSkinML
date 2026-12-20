package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stalk_history")
data class StalkHistoryEntity(
    @PrimaryKey val accountKey: String,
    val userId: String,
    val zone: String,
    val nickname: String,
    val avatarUrl: String?,
    val rank: String?,
    val level: Int,
    val skinsTotal: Int,
    val regionCode: String?,
    val isFavorite: Boolean = false,
    val lastCheckedAt: Long = System.currentTimeMillis(),
    val cachedJson: String,
)
