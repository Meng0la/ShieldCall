package com.personal.shieldcall.domain.model

data class ListEntry(
    val id: Long = 0,
    val value: String,
    val type: EntryType,
    val note: String = "",
    val neverBlock: Boolean = false
)
