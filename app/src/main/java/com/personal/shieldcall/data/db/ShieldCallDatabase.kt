package com.personal.shieldcall.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.personal.shieldcall.data.db.dao.AppSettingsDao
import com.personal.shieldcall.data.db.dao.BlacklistDao
import com.personal.shieldcall.data.db.dao.BlockedCallDao
import com.personal.shieldcall.data.db.dao.SmsHistoryDao
import com.personal.shieldcall.data.db.dao.WhitelistDao
import com.personal.shieldcall.data.db.entity.AppSettingEntity
import com.personal.shieldcall.data.db.entity.BlacklistEntity
import com.personal.shieldcall.data.db.entity.BlockedCallEntity
import com.personal.shieldcall.data.db.entity.SmsHistoryEntity
import com.personal.shieldcall.data.db.entity.WhitelistEntity

@Database(
    entities = [
        BlockedCallEntity::class,
        SmsHistoryEntity::class,
        WhitelistEntity::class,
        BlacklistEntity::class,
        AppSettingEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ShieldCallDatabase : RoomDatabase() {
    abstract fun blockedCallDao(): BlockedCallDao
    abstract fun smsHistoryDao(): SmsHistoryDao
    abstract fun whitelistDao(): WhitelistDao
    abstract fun blacklistDao(): BlacklistDao
    abstract fun appSettingsDao(): AppSettingsDao
}
