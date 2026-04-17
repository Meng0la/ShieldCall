package com.personal.shieldcall.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sms_history",
    indices = [
        Index("normalizedNumber"),
        Index("attemptedAtEpochMillis"),
        Index("status")
    ]
)
data class SmsHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneNumber: String,
    val normalizedNumber: String,
    val message: String,
    val attemptedAtEpochMillis: Long,
    val status: String,
    val errorMessage: String? = null
)
