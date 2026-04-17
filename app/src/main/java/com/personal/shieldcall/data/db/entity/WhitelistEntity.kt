package com.personal.shieldcall.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "whitelist",
    indices = [Index(value = ["value", "type"], unique = true)]
)
data class WhitelistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val value: String,
    val type: String,
    val note: String = "",
    val neverBlock: Boolean = true,
    val createdAtEpochMillis: Long
)
