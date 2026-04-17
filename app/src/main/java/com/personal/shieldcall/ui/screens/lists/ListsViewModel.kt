package com.personal.shieldcall.ui.screens.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.shieldcall.contacts.ContactRepository
import com.personal.shieldcall.data.repository.BlockedCallRepository
import com.personal.shieldcall.data.repository.ListRepository
import com.personal.shieldcall.domain.model.EntryType
import com.personal.shieldcall.domain.model.ListEntry
import com.personal.shieldcall.domain.rules.PhoneNumberNormalizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListsViewModel @Inject constructor(
    private val listRepository: ListRepository,
    private val contactRepository: ContactRepository,
    private val blockedCallRepository: BlockedCallRepository,
    private val normalizer: PhoneNumberNormalizer
) : ViewModel() {
    val whitelist: StateFlow<List<ListEntry>> = listRepository.observeWhitelist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val blacklist: StateFlow<List<ListEntry>> = listRepository.observeBlacklist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addWhitelist(value: String, type: EntryType, note: String, neverBlock: Boolean) {
        viewModelScope.launch { listRepository.addWhitelist(value, type, note, neverBlock) }
    }

    fun addBlacklist(value: String, type: EntryType, note: String) {
        viewModelScope.launch { listRepository.addBlacklist(value, type, note) }
    }

    fun deleteWhitelist(id: Long) = viewModelScope.launch { listRepository.deleteWhitelist(id) }
    fun deleteBlacklist(id: Long) = viewModelScope.launch { listRepository.deleteBlacklist(id) }

    fun importContactsToWhitelist() {
        viewModelScope.launch {
            contactRepository.loadContactNumbers().forEach { number ->
                listRepository.addWhitelist(number, EntryType.NUMBER, "Importado dos contatos", true)
            }
        }
    }

    fun importBlockedLogToBlacklist() {
        viewModelScope.launch {
            blockedCallRepository.getAllOnce()
                .mapNotNull { it.normalizedNumber ?: normalizer.normalize(it.phoneNumber) }
                .distinct()
                .forEach { listRepository.addBlacklist(it, EntryType.NUMBER, "Importado do histórico") }
        }
    }
}
