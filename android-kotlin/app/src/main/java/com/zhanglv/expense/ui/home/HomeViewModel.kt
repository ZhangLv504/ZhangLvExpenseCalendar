package com.zhanglv.expense.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.Money
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

/** 首页状态：金额一律以元字符串提供给 UI，不暴露浮点。 */
data class HomeUiState(
    val year: Int = 0,
    val month: Int = 0,
    val incomeText: String = "0.00",
    val expenseText: String = "0.00",
    val count: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repository: LedgerRepository) : ViewModel() {

    private val yearMonth = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<HomeUiState> = yearMonth
        .flatMapLatest { ym ->
            repository.monthSummary(ym.year, ym.monthValue).map { summary -> ym to summary }
        }
        .map { (ym, summary) ->
            HomeUiState(
                year = ym.year,
                month = ym.monthValue,
                incomeText = Money.format(summary.incomeCents),
                expenseText = Money.format(summary.expenseCents),
                count = summary.count
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = YearMonth.now().let { ym ->
                HomeUiState(year = ym.year, month = ym.monthValue)
            }
        )
}

class HomeViewModelFactory(private val repository: LedgerRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(repository) as T
}
