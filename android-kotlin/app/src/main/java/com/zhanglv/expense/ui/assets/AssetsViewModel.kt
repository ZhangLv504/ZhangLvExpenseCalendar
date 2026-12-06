package com.zhanglv.expense.ui.assets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.AssetKind
import com.zhanglv.expense.domain.AssetRecord
import com.zhanglv.expense.domain.Money
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AssetsUiState(
    val items: List<AssetRecord> = emptyList(),
    val error: String? = null
) {
    val assetItems: List<AssetRecord> get() = items.filter { it.kind == AssetKind.ASSET }
    val liabilityItems: List<AssetRecord> get() = items.filter { it.kind == AssetKind.LIABILITY }
    val assetTotalCents: Long get() = assetItems.sumOf { it.amountCents }
    val liabilityTotalCents: Long get() = liabilityItems.sumOf { it.amountCents }

    /** 净资产 = 资产合计 − 负债合计（可为负）。 */
    val totalCents: Long get() = assetTotalCents - liabilityTotalCents
    val totalText: String get() = Money.format(totalCents)
    val assetTotalText: String get() = Money.format(assetTotalCents)
    val liabilityTotalText: String get() = Money.format(liabilityTotalCents)
}

/** 私密模式的数据入口：只读写 assets 表，不参与账目统计。 */
class AssetsViewModel(private val repository: LedgerRepository) : ViewModel() {

    private val errorFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AssetsUiState> = combine(
        repository.observeAssets(),
        errorFlow
    ) { items, error ->
        AssetsUiState(items = items, error = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AssetsUiState()
    )

    /** id 为 null 表示新增；金额文本由 Money 解析为分，负数与非法格式拒绝。 */
    fun save(id: Long?, kind: AssetKind, label: String, amountText: String, note: String) {
        val cents = Money.parse(amountText)
        if (cents == null || cents < 0) {
            errorFlow.value = "请输入正确的金额（最多两位小数，不能为负）"
            return
        }
        viewModelScope.launch {
            try {
                if (id == null) {
                    repository.addAsset(kind, label, cents, note)
                } else {
                    repository.updateAsset(id, kind, label, cents, note)
                }
                errorFlow.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorFlow.value = e.message ?: "保存失败"
            }
        }
    }

    fun delete(item: AssetRecord) {
        viewModelScope.launch {
            try {
                repository.deleteAsset(item.id)
                errorFlow.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorFlow.value = e.message ?: "删除失败"
            }
        }
    }

    fun clearError() {
        errorFlow.value = null
    }
}

class AssetsViewModelFactory(
    private val repository: LedgerRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AssetsViewModel(repository) as T
}
