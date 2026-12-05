package com.zhanglv.expense.ui.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.theme.LocalThemePalette
import com.zhanglv.expense.ui.theme.components.AppScaffold
import com.zhanglv.expense.ui.theme.components.PrimaryButton
import com.zhanglv.expense.ui.theme.components.ThemeAlertDialog
import com.zhanglv.expense.ui.theme.components.ThemeChip
import com.zhanglv.expense.ui.theme.components.ThemeTextField

@Composable
fun CategoryScreen(
    repository: LedgerRepository,
    onBack: () -> Unit,
    viewModel: CategoryViewModel = viewModel(factory = CategoryViewModelFactory(repository))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CategoryRecord?>(null) }
    val palette = LocalThemePalette.current

    AppScaffold(
        title = "分类管理",
        onBack = onBack,
        bottomBar = {
            Surface(color = palette.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    PrimaryButton(
                        text = "新增分类",
                        onClick = { showAddDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemeChip(
                    text = "支出",
                    selected = state.type == TxType.EXPENSE,
                    onClick = { viewModel.setType(TxType.EXPENSE) }
                )
                ThemeChip(
                    text = "收入",
                    selected = state.type == TxType.INCOME,
                    onClick = { viewModel.setType(TxType.INCOME) }
                )
            }

            if (state.error != null) {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    text = state.error.orEmpty(),
                    color = palette.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.categories, key = { it.id }) { category ->
                    CategoryRow(
                        category = category,
                        onDelete = { pendingDelete = category }
                    )
                    HorizontalDivider(color = palette.outlineVariant)
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        ThemeAlertDialog(
            title = "新增分类",
            text = "同类型下分类名称不可重复。",
            confirmLabel = "新增",
            onConfirm = {
                val clean = name.trim()
                if (clean.isNotEmpty()) {
                    viewModel.addCategory(clean)
                }
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
            extra = {
                ThemeTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "分类名称",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }

    pendingDelete?.let { category ->
        ThemeAlertDialog(
            title = "删除分类「${category.name}」？",
            text = "已被账目使用的分类不可删除。",
            confirmLabel = "删除",
            confirmColor = palette.error,
            onConfirm = {
                viewModel.removeCategory(category)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun CategoryRow(category: CategoryRecord, onDelete: () -> Unit) {
    val palette = LocalThemePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = category.name,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.onSurface
        )
        if (category.builtin) {
            Text(
                text = "内置",
                style = MaterialTheme.typography.labelSmall,
                color = palette.onSurfaceVariant
            )
        } else {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除分类",
                    tint = palette.onSurfaceVariant
                )
            }
        }
    }
}
