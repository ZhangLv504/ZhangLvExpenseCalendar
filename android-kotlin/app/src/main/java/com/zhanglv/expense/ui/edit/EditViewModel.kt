package com.zhanglv.expense.ui.edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.domain.ReceiptRecord
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.domain.VoiceDraft
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** 新增账目使用的占位 id。 */
const val NEW_RECORD_ID = -1L

data class EditUiState(
    val recordId: Long = NEW_RECORD_ID,
    val isEditing: Boolean = false,
    val loading: Boolean = true,
    val type: TxType = TxType.EXPENSE,
    val amountText: String = "",
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val categories: List<CategoryRecord> = emptyList(),
    val selectedCategoryId: Long? = null,
    val voiceHint: String? = null,
    val receipts: List<ReceiptRecord> = emptyList(),
    val receiptError: String? = null,
    val error: String? = null,
    val saving: Boolean = false,
    val finished: Boolean = false
)

class EditViewModel(
    private val repository: LedgerRepository,
    private val recordId: Long,
    initialVoiceDraft: VoiceDraft? = null
) : ViewModel() {

    private val _state = MutableStateFlow(EditUiState(recordId = recordId))
    val uiState: StateFlow<EditUiState> = _state.asStateFlow()

    private var categoryJob: Job? = null

    init {
        if (recordId > 0) {
            loadRecord(recordId)
        } else if (initialVoiceDraft != null) {
            applyVoiceDraft(initialVoiceDraft)
        } else {
            _state.update { it.copy(loading = false) }
            observeCategories(TxType.EXPENSE)
        }
    }

    fun applyVoiceDraft(draft: VoiceDraft) {
        val parts = buildList {
            val raw = draft.rawText.trim()
            if (raw.isNotEmpty()) add("识别：「$raw」")
            if (draft.warnings.isNotEmpty()) add(draft.warnings.joinToString("；"))
        }
        val hint = parts.joinToString(" · ").ifEmpty { null }
        _state.update {
            it.copy(
                loading = false,
                type = draft.type,
                amountText = draft.amountCents?.let(Money::format).orEmpty(),
                note = draft.note,
                date = draft.date ?: LocalDate.now(),
                selectedCategoryId = null,
                voiceHint = hint,
                error = null
            )
        }
        observeCategories(
            type = draft.type,
            preferredName = draft.categoryName,
            allowFallbackFirst = false
        )
    }

    fun dismissVoiceHint() {
        _state.update { it.copy(voiceHint = null) }
    }

    fun setType(type: TxType) {
        if (_state.value.type == type) return
        _state.update { it.copy(type = type, selectedCategoryId = null, error = null) }
        observeCategories(type)
    }

    fun setAmount(text: String) {
        _state.update { it.copy(amountText = text, error = null) }
    }

    fun setNote(text: String) {
        _state.update { it.copy(note = text) }
    }

    fun setDate(date: LocalDate) {
        _state.update { it.copy(date = date) }
    }

    fun selectCategory(id: Long) {
        _state.update { it.copy(selectedCategoryId = id, error = null) }
    }

    fun addReceipt(uri: Uri) {
        val transactionId = _state.value.recordId
        if (transactionId <= 0 || !_state.value.isEditing) return
        viewModelScope.launch {
            try {
                repository.addReceipt(transactionId, uri)
                refreshReceipts(transactionId)
                _state.update { it.copy(receiptError = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(receiptError = e.message ?: "添加凭证图片失败") }
            }
        }
    }

    fun removeReceipt(receipt: ReceiptRecord) {
        viewModelScope.launch {
            try {
                repository.removeReceipt(receipt)
                refreshReceipts(receipt.transactionId)
                _state.update { it.copy(receiptError = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(receiptError = e.message ?: "删除凭证图片失败") }
            }
        }
    }

    private suspend fun refreshReceipts(transactionId: Long) {
        val receipts = repository.getReceiptsOnce(transactionId)
        _state.update { it.copy(receipts = receipts) }
    }

    fun save() {
        val snapshot = _state.value
        if (snapshot.saving) return

        val cents = Money.parse(snapshot.amountText)
        if (cents == null || cents <= 0) {
            _state.update { it.copy(error = "请输入正确的金额（最多两位小数，且须大于 0）") }
            return
        }
        val categoryId = snapshot.selectedCategoryId
        if (categoryId == null) {
            _state.update { it.copy(error = "请选择分类") }
            return
        }

        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try {
                if (snapshot.isEditing) {
                    repository.updateRecord(
                        id = snapshot.recordId,
                        type = snapshot.type,
                        amountCents = cents,
                        categoryId = categoryId,
                        note = snapshot.note,
                        date = snapshot.date
                    )
                } else {
                    repository.addRecord(
                        type = snapshot.type,
                        amountCents = cents,
                        categoryId = categoryId,
                        note = snapshot.note,
                        date = snapshot.date
                    )
                }
                _state.update { it.copy(saving = false, finished = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, error = e.message ?: "保存失败") }
            }
        }
    }

    fun delete() {
        val snapshot = _state.value
        if (!snapshot.isEditing || snapshot.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try {
                repository.deleteRecord(snapshot.recordId)
                _state.update { it.copy(saving = false, finished = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, error = e.message ?: "删除失败") }
            }
        }
    }

    private fun loadRecord(id: Long) {
        viewModelScope.launch {
            try {
                val record = repository.getRecord(id)
                if (record == null) {
                    _state.update { it.copy(loading = false, error = "账目不存在，可能已被删除") }
                    return@launch
                }
                _state.update {
                    it.copy(
                        loading = false,
                        isEditing = true,
                        type = record.type,
                        amountText = record.amountText,
                        note = record.note,
                        date = record.date,
                        selectedCategoryId = record.categoryId
                    )
                }
                observeCategories(record.type)
                refreshReceipts(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "加载失败") }
            }
        }
    }

    private fun observeCategories(
        type: TxType,
        preferredName: String? = null,
        allowFallbackFirst: Boolean = true
    ) {
        categoryJob?.cancel()
        var pendingPreferred = preferredName
        categoryJob = viewModelScope.launch {
            repository.observeCategories(type).collect { list ->
                val targetPreferred = pendingPreferred
                pendingPreferred = null
                _state.update { state ->
                    val matchedByName = targetPreferred?.let { name ->
                        list.firstOrNull { it.name == name }?.id
                    }
                    val keep = state.selectedCategoryId?.takeIf { id -> list.any { it.id == id } }
                    val fallback = if (allowFallbackFirst) list.firstOrNull()?.id else null
                    state.copy(
                        categories = list,
                        selectedCategoryId = matchedByName ?: keep ?: fallback
                    )
                }
            }
        }
    }
}

class EditViewModelFactory(
    private val repository: LedgerRepository,
    private val recordId: Long,
    private val initialVoiceDraft: VoiceDraft? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        EditViewModel(repository, recordId, initialVoiceDraft) as T
}
