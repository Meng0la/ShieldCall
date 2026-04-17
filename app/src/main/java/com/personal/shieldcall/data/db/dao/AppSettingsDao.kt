package com.personal.shieldcall.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.personal.shieldcall.data.db.entity.AppSettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AppSettingEntity)

    @Query("SELECT * FROM app_settings ORDER BY key ASC")
    fun observeAll(): Flow<List<AppSettingEntity>>

    @Query("SELECT * FROM app_settings ORDER BY key ASC")
    suspend fun getAllOnce(): List<AppSettingEntity>

    @Query("DELETE FROM app_settings")
    suspend fun clear()
}
