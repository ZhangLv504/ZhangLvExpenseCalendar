package com.zhanglv.expense.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth

/** 日历格子：单日收支合计（分）。 */
data class CalendarDay(
    val day: Int,
    val incomeCents: Long,
    val expenseCents: Long,
    val count: Int
) {
    val incomeText: String get() = Money.format(incomeCents)
    val expenseText: String get() = Money.format(expenseCents)
}

data class CalendarUiState(
    val year: Int = LocalDate.now().year,
    val month: Int = LocalDate.now().monthValue,
    /** 当月 1..N 日，仅含收支合计。 */
    val days: List<CalendarDay> = emptyList(),
    /** 当月 1 号前需要留空的格子数（周一为第一列）。 */
    val leadingBlanks: Int = 0,
    val selectedDay: Int? = null,
    val selectedRecords: List<TransactionRecord> = emptyList(),
    val selectedIncomeText: String = "0.00",
    val selectedExpenseText: String = "0.00"
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    repository: LedgerRepository,
    initialYear: Int,
    initialMonth: Int
) : ViewModel() {

    private val today: YearMonth = YearMonth.now()
    private val currentMonth = MutableStateFlow(
        YearMonth.of(initialYear, initialMonth).let { if (it <= today) it else today }
    )
    private val selectedDay = MutableStateFlow<Int?>(null)

    val canGoNextMonth: StateFlow<Boolean> = currentMonth
        .map { it < today }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val monthFlow = currentMonth.flatMapLatest { ym ->
        repository.observeMonth(ym.year, ym.monthValue).map { records -> ym to records }
    }

    val uiState: StateFlow<CalendarUiState> = combine(monthFlow, selectedDay) { (ym, records), day ->
        buildState(ym, records, day)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(year = initialYear, month = initialMonth)
    )

    fun previousMonth() {
        currentMonth.update { it.minusMonths(1) }
        selectedDay.value = null
    }

    fun nextMonth() {
        currentMonth.update { if (it < today) it.plusMonths(1) else it }
        selectedDay.value = null
    }

    fun selectDay(day: Int) {
        selectedDay.value = if (selectedDay.value == day) null else day
    }

    private fun buildState(
        ym: YearMonth,
        records: List<TransactionRecord>,
        selected: Int?
    ): CalendarUiState {
        val byDay = records.groupBy { it.date.dayOfMonth }
        val days = (1..ym.lengthOfMonth()).map { day ->
            val list = byDay[day].orEmpty()
            CalendarDay(
                day = day,
                incomeCents = list.filter { it.type == TxType.INCOME }.sumOf { it.amountCents },
                expenseCents = list.filter { it.type == TxType.EXPENSE }.sumOf { it.amountCents },
                count = list.size
            )
        }
        val selectedList = selected?.let { byDay[it].orEmpty() }.orEmpty()
        return CalendarUiState(
            year = ym.year,
            month = ym.monthValue,
            days = days,
            leadingBlanks = DateUtil.monthStart(ym.year, ym.monthValue).dayOfWeek.value - 1,
            selectedDay = selected,
            selectedRecords = selectedList,
            selectedIncomeText = Money.format(selectedList.filter { it.type == TxType.INCOME }.sumOf { it.amountCents }),
            selectedExpenseText = Money.format(selectedList.filter { it.type == TxType.EXPENSE }.sumOf { it.amountCents })
        )
    }
}

class CalendarViewModelFactory(
    private val repository: LedgerRepository,
    private val year: Int,
    private val month: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        CalendarViewModel(repository, year, month) as T
}
