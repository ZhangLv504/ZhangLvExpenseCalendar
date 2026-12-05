package com.zhanglv.expense.ui.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.data.legacy.LegacyBackupImporter
import com.zhanglv.expense.domain.BackupCodec
import com.zhanglv.expense.domain.BackupData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BackupUiState(
    val busy: Boolean = false,
    val message: String? = null,
    val pending: BackupData? = null,
    val pendingSummary: String = "",
    val pendingLegacy: Boolean = false
)

class BackupViewModel(private val repository: LedgerRepository) : ViewModel() {

    private val _state = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _state.asStateFlow()

    /** 解析备份文本：自动识别新版（generator=kotlin）与临时兼容的旧版 Qt 备份。 */
    fun prepareImport(raw: String) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            try {
                val legacy = LegacyBackupImporter.isLegacyFormat(raw)
                val data = if (legacy) LegacyBackupImporter.parse(raw) else BackupCodec.parse(raw)
                _state.value = BackupUiState(
                    pending = data,
                    pendingSummary = "分类 ${data.categories.size} 个 · 账目 ${data.transactions.size} 笔 · 预算 ${data.budgets.size} 条",
                    pendingLegacy = legacy
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = BackupUiState(message = e.message ?: "备份解析失败")
            }
        }
    }

    fun cancelImport() {
        _state.update { it.copy(pending = null, pendingSummary = "", pendingLegacy = false) }
    }

    fun confirmImport() {
        val data = _state.value.pending ?: return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, pending = null) }
            try {
                repository.importBackup(data)
                _state.value = BackupUiState(
                    message = "已恢复：账目 ${data.transactions.size} 笔、分类 ${data.categories.size} 个、预算 ${data.budgets.size} 条"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = BackupUiState(message = e.message ?: "恢复失败")
            }
        }
    }

    fun postMessage(text: String) {
        _state.update { it.copy(message = text) }
    }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    fun setBusy(busy: Boolean) {
        _state.update { it.copy(busy = busy) }
    }
}

class BackupViewModelFactory(private val repository: LedgerRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        BackupViewModel(repository) as T
}
