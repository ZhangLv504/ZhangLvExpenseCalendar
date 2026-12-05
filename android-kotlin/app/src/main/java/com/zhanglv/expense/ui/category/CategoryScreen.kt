package com.zhanglv.expense.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.CategoryRecord
import com.zhanglv.expense.domain.TxType
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzCategoryBadge
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzRecessed
import com.zhanglv.expense.ui.home.ZzzSlotShape
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerChip
import com.zhanglv.expense.ui.theme.LedgerDialog
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.ZzzMonoTagStyle
import com.zhanglv.expense.ui.theme.ZzzSegmentedRail
import com.zhanglv.expense.ui.theme.isZzzTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    repository: LedgerRepository,
    onBack: () -> Unit,
    viewModel: CategoryViewModel = viewModel(factory = CategoryViewModelFactory(repository))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CategoryRecord?>(null) }

    Scaffold(
        topBar = {
            LedgerTopBar(
                title = "分类管理",
                subtitle = "HDD // TAGS",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (isZzzTheme) {
                LedgerButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("新增分类")
                }
            } else {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("新增分类") }
                )
            }
        }
    ) { innerPadding ->
        val zzz = isZzzTheme
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
                .padding(innerPadding)
        ) {
            if (zzz) {
                ZzzSegmentedRail(
                    options = listOf(
                        TxType.EXPENSE to "支出",
                        TxType.INCOME to "收入"
                    ),
                    selected = state.type,
                    onSelect = viewModel::setType,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            } else {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LedgerChip(
                        selected = state.type == TxType.EXPENSE,
                        onClick = { viewModel.setType(TxType.EXPENSE) },
                        label = { Text("支出") }
                    )
                    LedgerChip(
                        selected = state.type == TxType.INCOME,
                        onClick = { viewModel.setType(TxType.INCOME) },
                        label = { Text("收入") }
                    )
                }
            }

            if (state.error != null) {
                Text(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    text = state.error.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = if (zzz) 88.dp else 0.dp)
            ) {
                items(state.categories, key = { it.id }) { category ->
                    CategoryRow(
                        category = category,
                        onDelete = { pendingDelete = category }
                    )
                    if (!zzz) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        LedgerDialog(
            onDismissRequest = { showAddDialog = false },
            title = "新增分类",
            text = {
                LedgerTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "分类名称",
                    singleLine = true
                )
            },
            confirmButton = {
                LedgerButton(
                    onClick = {
                        val clean = name.trim()
                        if (clean.isNotEmpty()) {
                            viewModel.addCategory(clean)
                        }
                        showAddDialog = false
                    }
                ) { Text("新增") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("取消") }
            }
        )
    }

    pendingDelete?.let { category ->
        LedgerDialog(
            onDismissRequest = { pendingDelete = null },
            title = "删除分类「${category.name}」？",
            destructive = true,
            text = { Text("已被账目使用的分类不可删除。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeCategory(category)
                        pendingDelete = null
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun CategoryRow(category: CategoryRecord, onDelete: () -> Unit) {
    val zzz = isZzzTheme
    if (zzz) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(ZzzSlotShape)
                .background(ZzzSurface)
                .border(1.dp, ZzzBorderMuted, ZzzSlotShape)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ZzzCategoryBadge(category.name, category.type == TxType.INCOME)
            Text(
                modifier = Modifier.weight(1f),
                text = category.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = ZzzInkWhite
            )
            if (category.builtin) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ZzzRecessed)
                        .border(1.dp, ZzzBorderMetal, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "内置",
                        style = ZzzMonoTagStyle.copy(fontSize = 11.sp),
                        color = ZzzInkMuted
                    )
                }
            } else {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除分类",
                        tint = ZzzInkMuted
                    )
                }
            }
        }
        return
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = category.name,
                style = MaterialTheme.typography.bodyLarge
            )
            if (category.builtin) {
                Text(
                    text = "内置",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除分类",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
