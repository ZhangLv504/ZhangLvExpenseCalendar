package com.zhanglv.expense.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.domain.PrivateUpdateReminder
import com.zhanglv.expense.domain.TransactionRecord
import com.zhanglv.expense.domain.TxType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime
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

/** 账单页（按天）状态：某一天的账目与当日收支合计（单位：分）。 */
data class LedgerDayState(
    val date: LocalDate = LocalDate.now(),
    val incomeCents: Long = 0L,
    val expenseCents: Long = 0L,
    val records: List<TransactionRecord> = emptyList()
) {
    val incomeText: String get() = Money.format(incomeCents)
    val expenseText: String get() = Money.format(expenseCents)
    val count: Int get() = records.size
}

data class HomeUiState(
    val year: Int = LocalDate.now().year,
    val month: Int = LocalDate.now().monthValue,
    val incomeText: String = "0.00",
    val expenseText: String = "0.00",
    val balanceText: String = "0.00",
    val count: Int = 0,
    val days: List<DayGroup> = emptyList(),
    /** 当月没有任何账目（不受筛选影响）。 */
    val monthEmpty: Boolean = true,
    /** 当前是否处于筛选状态（类型或关键词）。 */
    val filterActive: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: LedgerRepository) : ViewModel() {

    private data class Query(val ym: YearMonth, val type: Int, val keyword: String)

    private val today: YearMonth = YearMonth.now()
    private val todayDate: LocalDate = LocalDate.now()
    private val currentMonth = MutableStateFlow(today)
    private val filterTypeFlow = MutableStateFlow(TYPE_ALL)
    private val keywordInput = MutableStateFlow("")
    private val ledgerDay = MutableStateFlow(todayDate)

    /** 输入防抖：非空关键词延迟 260ms 再触发查询，清空立即生效。 */
    private val debouncedKeyword = keywordInput.mapLatest { keyword ->
        if (keyword.isEmpty()) keyword else {
            delay(260)
            keyword
        }
    }

    /** 搜索框的即时文本（不走防抖，供输入框回显）。 */
    val searchKeyword: StateFlow<String> = keywordInput

    val filterType: StateFlow<Int> = filterTypeFlow

    /** 是否允许前进到下一月（不超过系统当前月）。 */
    val canGoNextMonth: StateFlow<Boolean> = currentMonth
        .map { it < today }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** 是否允许前进到下一天（不超过今天）。 */
    val canGoNextDay: StateFlow<Boolean> = ledgerDay
        .map { it < todayDate }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** 每分钟刷新一次的时间流，供私密数据更新提醒判断 10:00–20:00 窗口。 */
    private val clockFlow: Flow<LocalDateTime> = flow {
        while (true) {
            emit(LocalDateTime.now())
            delay(60_000)
        }
    }

    /** 满 7 天且处于 10:00–20:00 时提示更新私密数据。 */
    val privateUpdateReminder: StateFlow<Boolean> = combine(
        repository.observeLastPrivateUpdateMs(),
        clockFlow
    ) { lastUpdatedMs, now ->
        PrivateUpdateReminder.isDue(lastUpdatedMs, now)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** 账单页按天浏览：选中日期的账目与当日合计，跟随搜索/类型筛选。 */
    val ledgerState: StateFlow<LedgerDayState> = combine(
        ledgerDay,
        filterTypeFlow,
        debouncedKeyword
    ) { day, type, keyword ->
        Triple(day, type, keyword.trim())
    }.flatMapLatest { (day, type, keyword) ->
        repository.observeDayFiltered(day, type, keyword).map { records ->
            var income = 0L
            var expense = 0L
            records.forEach { record ->
                when (record.type) {
                    TxType.INCOME -> income += record.amountCents
                    TxType.EXPENSE -> expense += record.amountCents
                }
            }
            LedgerDayState(
                date = day,
                incomeCents = income,
                expenseCents = expense,
                records = records
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LedgerDayState(date = todayDate)
    )

    private val queryFlow = combine(currentMonth, filterTypeFlow, debouncedKeyword) { ym, type, keyword ->
        Query(ym, type, keyword.trim())
    }

    val uiState: StateFlow<HomeUiState> = queryFlow
        .flatMapLatest { query ->
            combine(
                repository.observeMonth(query.ym.year, query.ym.monthValue),
                repository.observeMonthFiltered(
                    year = query.ym.year,
                    month = query.ym.monthValue,
                    type = query.type,
                    keyword = query.keyword
                )
            ) { all, filtered -> buildState(query, all, filtered) }
        }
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

    fun previousDay() {
        ledgerDay.update { it.minusDays(1) }
    }

    fun nextDay() {
        ledgerDay.update { if (it < todayDate) it.plusDays(1) else it }
    }

    fun setFilterType(type: Int) {
        if (filterTypeFlow.value == type) return
        filterTypeFlow.value = type
    }

    fun setSearchKeyword(keyword: String) {
        keywordInput.value = keyword
    }

    private fun buildState(
        query: Query,
        all: List<TransactionRecord>,
        filtered: List<TransactionRecord>
    ): HomeUiState {
        var income = 0L
        var expense = 0L
        all.forEach { record ->
            when (record.type) {
                TxType.INCOME -> income += record.amountCents
                TxType.EXPENSE -> expense += record.amountCents
            }
        }
        val days = filtered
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
            year = query.ym.year,
            month = query.ym.monthValue,
            incomeText = Money.format(income),
            expenseText = Money.format(expense),
            balanceText = Money.format(income - expense),
            count = all.size,
            days = days,
            monthEmpty = all.isEmpty(),
            filterActive = query.type != TYPE_ALL || query.keyword.isNotEmpty()
        )
    }

    companion object {
        const val TYPE_ALL = -1
    }
}

class HomeViewModelFactory(private val repository: LedgerRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(repository) as T
}
