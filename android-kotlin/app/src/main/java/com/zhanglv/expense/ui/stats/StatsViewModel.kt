package com.zhanglv.expense.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val year: Int = 0,
    val month: Int = 0,
    val type: TxType = TxType.EXPENSE,
    val totalText: String = "0.00",
    val totalCount: Int = 0,
    val items: List<CategoryStat> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    repository: LedgerRepository,
    private val year: Int,
    private val month: Int
) : ViewModel() {

    private val typeFlow = MutableStateFlow(TxType.EXPENSE)

    val type: StateFlow<TxType> = typeFlow

    val uiState: StateFlow<StatsUiState> = typeFlow
        .flatMapLatest { type ->
            repository.observeCategoryStats(year, month, type).map { stats ->
                StatsUiState(
                    year = year,
                    month = month,
                    type = type,
                    totalText = Money.format(stats.sumOf { it.totalCents }),
                    totalCount = stats.sumOf { it.count },
                    items = stats
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(year = year, month = month)
        )

    fun setType(type: TxType) {
        if (typeFlow.value == type) return
        typeFlow.value = type
    }
}

class StatsViewModelFactory(
    private val repository: LedgerRepository,
    private val year: Int,
    private val month: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        StatsViewModel(repository, year, month) as T
}
