package com.zhanglv.expense.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryUiState(
    val type: TxType = TxType.EXPENSE,
    val categories: List<CategoryRecord> = emptyList(),
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryViewModel(private val repository: LedgerRepository) : ViewModel() {

    private val typeFlow = MutableStateFlow(TxType.EXPENSE)
    private val errorFlow = MutableStateFlow<String?>(null)

    private val categoriesFlow = typeFlow.flatMapLatest { type ->
        repository.observeCategories(type).map { list -> type to list }
    }

    val uiState: StateFlow<CategoryUiState> = combine(categoriesFlow, errorFlow) { (type, list), error ->
        CategoryUiState(type = type, categories = list, error = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoryUiState()
    )

    fun setType(type: TxType) {
        if (typeFlow.value == type) return
        typeFlow.value = type
        errorFlow.value = null
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            try {
                repository.addCategory(typeFlow.value, name)
                errorFlow.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorFlow.value = e.message ?: "新增分类失败"
            }
        }
    }

    fun removeCategory(category: CategoryRecord) {
        viewModelScope.launch {
            try {
                repository.removeCategory(category.id)
                errorFlow.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorFlow.value = e.message ?: "删除分类失败"
            }
        }
    }

    fun clearError() {
        errorFlow.value = null
    }
}

class CategoryViewModelFactory(
    private val repository: LedgerRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        CategoryViewModel(repository) as T
}
