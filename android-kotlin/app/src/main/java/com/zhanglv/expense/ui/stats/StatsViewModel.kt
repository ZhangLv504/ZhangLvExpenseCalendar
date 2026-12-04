package com.zhanglv.expense.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryStat
import com.zhanglv.expense.domain.DateUtil
import com.zhanglv.expense.domain.LedgerException
import com.zhanglv.expense.domain.Money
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

data class StatsUiState(
    val year: Int = 0,
    val month: Int = 0,
    val type: TxType = TxType.EXPENSE,
    val totalText: String = "0.00",
    val totalCount: Int = 0,
    val items: List<CategoryStat> = emptyList(),
    val balanceText: String = "0.00",
    val dailyAverageText: String = "0.00",
    val budgetSet: Boolean = false,
    val budgetText: String = "",
    val budgetPercent: Int = 0,
    val budgetOver: Boolean = false,
    val budgetHint: String = "",
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val repository: LedgerRepository,
    private val year: Int,
    private val month: Int
) : ViewModel() {

    private data class Totals(val incomeCents: Long, val expenseCents: Long)

    private data class Detail(val type: TxType, val stats: List<CategoryStat>, val budgetCents: Long?)

    private val typeFlow = MutableStateFlow(TxType.EXPENSE)
    private val errorFlow = MutableStateFlow<String?>(null)

    private val totalsFlow = repository.observeMonth(year, month).map { records ->
        var income = 0L
        var expense = 0L
        records.forEach { record ->
            when (record.type) {
                TxType.INCOME -> income += record.amountCents
                TxType.EXPENSE -> expense += record.amountCents
            }
        }
        Totals(income, expense)
    }

    private val detailFlow = typeFlow.flatMapLatest { type ->
        combine(
            repository.observeCategoryStats(year, month, type),
            repository.observeBudget(year, month, type)
        ) { stats, budgetCents -> Detail(type, stats, budgetCents) }
    }

    val uiState: StateFlow<StatsUiState> = combine(totalsFlow, detailFlow, errorFlow) { totals, detail, error ->
        buildState(totals, detail, error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState(year = year, month = month)
    )

    fun setType(type: TxType) {
        if (typeFlow.value == type) return
        typeFlow.value = type
        errorFlow.value = null
    }

    /** 空串表示清除预算。 */
    fun setBudget(amountText: String) {
        val text = amountText.trim()
        viewModelScope.launch {
            try {
                if (text.isEmpty()) {
                    repository.clearBudget(year, month, typeFlow.value)
                } else {
                    val cents = Money.parse(text) ?: throw LedgerException("请输入正确的预算金额")
                    repository.setBudget(year, month, typeFlow.value, cents)
                }
                errorFlow.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorFlow.value = e.message ?: "保存预算失败"
            }
        }
    }

    fun clearBudget() {
        setBudget("")
    }

    fun clearError() {
        errorFlow.value = null
    }

    private fun buildState(totals: Totals, detail: Detail, error: String?): StatsUiState {
        val total = detail.stats.sumOf { it.totalCents }
        val count = detail.stats.sumOf { it.count }
        val used = if (detail.type == TxType.EXPENSE) totals.expenseCents else totals.incomeCents
        val budget = detail.budgetCents

        // 先除后乘，避免 used*100 溢出 Long；整数百分比，可 >100
        val percent = if (budget != null && budget > 0) {
            ((used / budget) * 100 + (used % budget) * 100 / budget).toInt()
        } else {
            0
        }
        val over = budget != null && used > budget
        val hint = when {
            budget == null -> "未设置本月预算"
            over -> "已超支 " + Money.format(used - budget)
            else -> "剩余 " + Money.format(budget - used) + "（已用 $percent%）"
        }
        val days = DateUtil.daysInMonth(year, month)
        val dailyAverage = if (days > 0) totals.expenseCents / days else 0L

        return StatsUiState(
            year = year,
            month = month,
            type = detail.type,
            totalText = Money.format(total),
            totalCount = count,
            items = detail.stats,
            balanceText = Money.format(totals.incomeCents - totals.expenseCents),
            dailyAverageText = Money.format(dailyAverage),
            budgetSet = budget != null,
            budgetText = budget?.let { Money.format(it) }.orEmpty(),
            budgetPercent = percent,
            budgetOver = over,
            budgetHint = hint,
            error = error
        )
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
