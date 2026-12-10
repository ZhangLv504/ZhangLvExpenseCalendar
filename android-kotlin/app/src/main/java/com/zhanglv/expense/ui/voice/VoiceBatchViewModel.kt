package com.zhanglv.expense.ui.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.domain.NewTransaction
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.domain.VoiceDraftBatch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

internal data class VoiceBatchItem(
    val id: Int,
    val type: TxType,
    val amountText: String,
    val categoryId: Long?,
    val date: LocalDate,
    val note: String,
    val warnings: List<String>
)

internal data class VoiceBatchState(
    val rawText: String = "",
    val items: List<VoiceBatchItem> = emptyList(),
    val categories: List<CategoryRecord> = emptyList(),
    val loading: Boolean = true,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val invalidItemId: Int? = null,
    val error: String? = null
)

internal class VoiceBatchViewModel(
    private val repository: LedgerRepository,
    batch: VoiceDraftBatch?
) : ViewModel() {
    private val _state = MutableStateFlow(VoiceBatchState(rawText = batch?.rawText.orEmpty()))
    val state = _state.asStateFlow()

    init {
        if (batch == null) {
            _state.update { it.copy(loading = false, error = "草稿已失效，请返回后重新录入") }
        } else {
            loadBatch(batch)
        }
    }

    private fun loadBatch(batch: VoiceDraftBatch) {
        viewModelScope.launch {
            try {
                val categories = repository.getAllCategoriesOnce()
                val items = batch.drafts.mapIndexed { index, draft ->
                    val category = categories.firstOrNull { it.type == draft.type && it.name == draft.categoryName }
                    VoiceBatchItem(
                        id = index,
                        type = draft.type,
                        amountText = draft.amountCents?.let(Money::format).orEmpty(),
                        categoryId = category?.id,
                        date = draft.date ?: LocalDate.now(),
                        note = draft.note,
                        warnings = draft.warnings
                    )
                }
                _state.update { it.copy(items = items, categories = categories, loading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "加载草稿失败") }
            }
        }
    }

    fun updateItem(item: VoiceBatchItem) {
        _state.update { state ->
            if (state.saving || state.saved) state else state.copy(
                items = state.items.map { if (it.id == item.id) item else it },
                invalidItemId = null,
                error = null
            )
        }
    }

    fun removeItem(id: Int) {
        _state.update { state ->
            if (state.saving || state.saved) state else state.copy(
                items = state.items.filterNot { it.id == id },
                invalidItemId = null,
                error = null
            )
        }
    }

    fun save() {
        val snapshot = _state.value
        if (snapshot.saving || snapshot.saved || snapshot.items.isEmpty()) return

        val records = snapshot.items.mapIndexed { index, item ->
            val amount = Money.parse(item.amountText)?.takeIf { it > 0L }
                ?: return invalid(item.id, "请填写第 ${index + 1} 笔的有效金额")
            val category = snapshot.categories.firstOrNull { it.id == item.categoryId && it.type == item.type }
                ?: return invalid(item.id, "请选择第 ${index + 1} 笔的分类")
            NewTransaction(item.type, amount, category.id, item.note, item.date)
        }

        _state.update { it.copy(saving = true, invalidItemId = null, error = null) }
        viewModelScope.launch {
            try {
                repository.addRecords(records)
                _state.update { it.copy(saving = false, saved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, error = e.message ?: "批量保存失败") }
            }
        }
    }

    private fun invalid(id: Int, message: String) {
        _state.update { it.copy(invalidItemId = id, error = message) }
    }
}

internal class VoiceBatchViewModelFactory(
    private val repository: LedgerRepository,
    private val batch: VoiceDraftBatch?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        VoiceBatchViewModel(repository, batch) as T
}
