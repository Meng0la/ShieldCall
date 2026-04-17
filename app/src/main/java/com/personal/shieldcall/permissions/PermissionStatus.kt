package com.personal.shieldcall.permissions

data class PermissionStatus(
    val callScreeningRoleHeld: Boolean,
    val callScreeningRoleAvailable: Boolean,
    val contactsGranted: Boolean,
    val smsGranted: Boolean,
    val notificationsGranted: Boolean
)
