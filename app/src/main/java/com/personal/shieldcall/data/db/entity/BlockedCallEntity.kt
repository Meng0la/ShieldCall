package com.personal.shieldcall.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "blocked_calls",
    indices = [
        Index("normalizedNumber"),
        Index("occurredAtEpochMillis"),
        Index("reason")
    ]
)
data class BlockedCallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneNumber: String?,
    val normalizedNumber: String?,
    val occurredAtEpochMillis: Long,
    val reason: String,
    val appliedRule: String,
    val action: String,
    val smsStatus: String,
    val errorMessage: String? = null
)
