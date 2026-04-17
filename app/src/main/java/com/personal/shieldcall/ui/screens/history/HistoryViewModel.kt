package com.personal.shieldcall.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.shieldcall.data.repository.BlockedCallRepository
import com.personal.shieldcall.data.repository.MaintenanceRepository
import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.BlockedCallRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class HistoryUiState(
    val records: List<BlockedCallRecord> = emptyList(),
    val query: String = "",
    val reason: BlockReason? = null,
    val lastExport: File? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    blockedCallRepository: BlockedCallRepository,
    private val maintenanceRepository: MaintenanceRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val reason = MutableStateFlow<BlockReason?>(null)
    private val lastExport = MutableStateFlow<File?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        blockedCallRepository.observeAll(),
        query,
        reason,
        lastExport
    ) { records, q, r, export ->
        val filtered = records.filter { record ->
            val matchesQuery = q.isBlank() ||
                record.phoneNumber.orEmpty().contains(q, ignoreCase = true) ||
                record.normalizedNumber.orEmpty().contains(q, ignoreCase = true)
            val matchesReason = r == null || record.reason == r
            matchesQuery && matchesReason
        }
        HistoryUiState(filtered, q, r, export)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setReason(value: BlockReason?) {
        reason.value = value
    }

    fun exportCsv() {
        viewModelScope.launch {
            lastExport.value = maintenanceRepository.exportBlockedCallsCsv()
        }
    }
}
