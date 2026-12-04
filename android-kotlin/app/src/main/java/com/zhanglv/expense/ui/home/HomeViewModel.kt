package com.zhanglv.expense.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth

/** 单日分组：当天全部账目 + 当日收支合计（单位：分）。 */
data class DayGroup(
    val date: LocalDate,
    val incomeCents: Long,
    val expenseCents: Long,
    val records: List<TransactionRecord>
) {
    val incomeText: String get() = Money.format(incomeCents)
    val expenseText: String get() = Money.format(expenseCents)
}

data class HomeUiState(
    val year: Int = LocalDate.now().year,
    val month: Int = LocalDate.now().monthValue,
    val incomeText: String = "0.00",
    val expenseText: String = "0.00",
    val count: Int = 0,
    val days: List<DayGroup> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: LedgerRepository) : ViewModel() {

    private val today: YearMonth = YearMonth.now()
    private val currentMonth = MutableStateFlow(today)

    /** 是否允许前进到下一月（不超过系统当前月）。 */
    val canGoNextMonth: StateFlow<Boolean> = currentMonth
        .map { it < today }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val uiState: StateFlow<HomeUiState> = currentMonth
        .flatMapLatest { ym ->
            repository.observeMonth(ym.year, ym.monthValue).map { records -> ym to records }
        }
        .map { (ym, records) -> buildState(ym, records) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HomeUiState(year = today.year, month = today.monthValue)
        )

    fun previousMonth() {
        currentMonth.update { it.minusMonths(1) }
    }

    fun nextMonth() {
        currentMonth.update { if (it < today) it.plusMonths(1) else it }
    }

    private fun buildState(ym: YearMonth, records: List<TransactionRecord>): HomeUiState {
        var income = 0L
        var expense = 0L
        records.forEach { record ->
            when (record.type) {
                TxType.INCOME -> income += record.amountCents
                TxType.EXPENSE -> expense += record.amountCents
            }
        }
        val days = records
            .groupBy { it.date }
            .entries
            .sortedByDescending { it.key }
            .map { (date, list) ->
                DayGroup(
                    date = date,
                    incomeCents = list.filter { it.type == TxType.INCOME }.sumOf { it.amountCents },
                    expenseCents = list.filter { it.type == TxType.EXPENSE }.sumOf { it.amountCents },
                    records = list
                )
            }
        return HomeUiState(
            year = ym.year,
            month = ym.monthValue,
            incomeText = Money.format(income),
            expenseText = Money.format(expense),
            count = records.size,
            days = days
        )
    }
}

class HomeViewModelFactory(private val repository: LedgerRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(repository) as T
}
