package com.zhanglv.expense.ui.charts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.MonthPoint
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ChartsUiState(
    val year: Int = 0,
    val month: Int = 0,
    val trend: List<MonthPoint> = emptyList(),
    val dailyExpenseCents: List<Long> = emptyList(),
    val categories: List<CategoryStat> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChartsViewModel(
    repository: LedgerRepository,
    private val year: Int,
    private val month: Int
) : ViewModel() {

    val uiState: StateFlow<ChartsUiState> = combine(
        repository.observeMonthSeries(year, month, TREND_MONTHS),
        repository.observeMonth(year, month),
        repository.observeCategoryStats(year, month, TxType.EXPENSE)
    ) { trend, records, categories ->
        val days = DateUtil.daysInMonth(year, month)
        val daily = LongArray(days)
        records.forEach { record ->
            if (record.type == TxType.EXPENSE) {
                daily[record.date.dayOfMonth - 1] += record.amountCents
            }
        }
        ChartsUiState(
            year = year,
            month = month,
            trend = trend,
            dailyExpenseCents = daily.toList(),
            categories = categories
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChartsUiState(year = year, month = month)
    )

    companion object {
        const val TREND_MONTHS = 6
    }
}

class ChartsViewModelFactory(
    private val repository: LedgerRepository,
    private val year: Int,
    private val month: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        ChartsViewModel(repository, year, month) as T
}
