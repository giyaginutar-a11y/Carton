package com.example.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "api_cache")
data class ApiCacheEntity(
    @PrimaryKey
    val key: String,
    val dataJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
