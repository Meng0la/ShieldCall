package com.personal.shieldcall.contacts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.personal.shieldcall.core.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    fun hasContactsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    suspend fun isSavedContact(phoneNumber: String?): ContactMatch = withContext(ioDispatcher) {
        if (phoneNumber.isNullOrBlank()) return@withContext ContactMatch(available = hasContactsPermission(), isSaved = false)
        if (!hasContactsPermission()) return@withContext ContactMatch(available = false, isSaved = false)

        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.PhoneLookup._ID),
            null,
            null,
            null
        )?.use { cursor ->
            ContactMatch(available = true, isSaved = cursor.moveToFirst())
        } ?: ContactMatch(available = true, isSaved = false)
    }

    suspend fun loadContactNumbers(limit: Int = 300): List<String> = withContext(ioDispatcher) {
        if (!hasContactsPermission()) return@withContext emptyList()
        val numbers = mutableListOf<String>()
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY + " ASC"
        )?.use { cursor ->
            val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext() && numbers.size < limit) {
                val number = cursor.getString(numberIndex)
                if (!number.isNullOrBlank()) numbers += number
            }
        }
        numbers.distinct()
    }
}
