package com.personal.shieldcall.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "blacklist",
    indices = [Index(value = ["value", "type"], unique = true)]
)
data class BlacklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val value: String,
    val type: String,
    val note: String = "",
    val createdAtEpochMillis: Long
)
