package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ApiCacheDao {
    @Query("SELECT * FROM api_cache WHERE `key` = :key LIMIT 1")
    suspend fun getCache(key: String): ApiCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putCache(entity: ApiCacheEntity)

    @Query("DELETE FROM api_cache WHERE `key` = :key")
    suspend fun deleteCache(key: String)

    @Query("DELETE FROM api_cache WHERE timestamp < :expirationTimestamp")
    suspend fun purgeExpired(expirationTimestamp: Long)
}
