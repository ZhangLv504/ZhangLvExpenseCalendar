package com.zhanglv.expense.ui.assets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.AssetRecord
import com.zhanglv.expense.domain.Money
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzBorderMuted
import com.zhanglv.expense.ui.home.ZzzCrtScreen
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzPanelShape
import com.zhanglv.expense.ui.home.ZzzSignalOrange
import com.zhanglv.expense.ui.home.ZzzSlotShape
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.asYuan
import com.zhanglv.expense.ui.home.zzzDiagonalStripes
import com.zhanglv.expense.ui.home.zzzHardShadow
import com.zhanglv.expense.ui.home.zzzHardwareBorder
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.AppThemeStyle
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerDialog
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTextField
import com.zhanglv.expense.ui.theme.LocalAppThemeStyle
import com.zhanglv.expense.ui.theme.ZzzEmptyState
import com.zhanglv.expense.ui.theme.ZzzItalicDisplayStyle
import com.zhanglv.expense.ui.theme.ZzzMonoTagStyle
import com.zhanglv.expense.ui.theme.ZzzRecPill
import com.zhanglv.expense.ui.theme.ZzzTitleShadow

/**
 * 私密模式首页内容：资产总览 + 资产清单 + 增删改。
 * 跟随当前主题风格；数据只来自 assets 表，不参与收支统计。
 */
@Composable
fun PrivateAssetsPanel(
    repository: LedgerRepository,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AssetsViewModel = viewModel(
        key = "private-assets",
        factory = AssetsViewModelFactory(repository)
    )
) {
    val theme = LocalAppThemeStyle.current
    val zzz = theme == AppThemeStyle.ZENLESS
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<AssetRecord?>(null) }
    var deleteTarget by remember { mutableStateOf<AssetRecord?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PrivateModeBanner(zzz = zzz, onExit = onExit)

        AssetTotalCard(zzz = zzz, state = state)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LedgerSectionLabel(
                text = "资产清单",
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${state.items.size} 项",
                style = if (zzz) ZzzMonoTagStyle.copy(fontSize = 10.sp)
                else MaterialTheme.typography.labelMedium,
                color = if (zzz) ZzzInkMuted else theme.mutedText
            )
        }

        if (state.items.isEmpty()) {
            if (zzz) {
                ZzzEmptyState(text = "暂无资产记录，点击下方「添加资产」建立私密财产清单")
            } else {
                Text(
                    text = "暂无资产记录，点击下方「添加资产」建立私密财产清单",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.mutedText
                )
            }
        } else {
            state.items.forEach { asset ->
                AssetRow(
                    asset = asset,
                    zzz = zzz,
                    onEdit = {
                        editorTarget = asset
                        showEditor = true
                    },
                    onDelete = { deleteTarget = asset }
                )
            }
        }

        LedgerButton(
            onClick = {
                editorTarget = null
                showEditor = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("添加资产", modifier = Modifier.padding(start = 6.dp))
        }

        state.error?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Text(
            text = "私密资产仅保存在本机账本中，不参与收支统计；退出私密模式后不在首页展示。",
            style = MaterialTheme.typography.labelSmall,
            color = if (zzz) ZzzInkMuted else theme.mutedText
        )
    }

    if (showEditor) {
        AssetEditorDialog(
            asset = editorTarget,
            onDismiss = { showEditor = false },
            onSave = { label, amount, note ->
                viewModel.save(editorTarget?.id, label, amount, note)
                showEditor = false
            }
        )
    }

    deleteTarget?.let { target ->
        LedgerDialog(
            onDismissRequest = { deleteTarget = null },
            title = "删除这项资产？",
            destructive = true,
            text = { Text("「${target.label}」将从私密资产中移除，且不可恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(target)
                        deleteTarget = null
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun PrivateModeBanner(zzz: Boolean, onExit: () -> Unit) {
    val theme = LocalAppThemeStyle.current
    if (zzz) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .zzzHardShadow(ZzzPanelShape, 3.dp)
                .clip(ZzzPanelShape)
                .background(ZzzSurface)
                .zzzDiagonalStripes(
                    stripeColor = Color.White.copy(alpha = 0.045f),
                    spacing = 10.dp,
                    strokeWidth = 3.dp
                )
                .zzzHardwareBorder(ZzzPanelShape)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(ZzzSlotShape)
                    .background(ZzzCrtScreen)
                    .border(1.5.dp, ZzzSignalOrange, ZzzSlotShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = ZzzSignalOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "私密模式",
                    style = ZzzItalicDisplayStyle.copy(fontSize = 18.sp, shadow = ZzzTitleShadow),
                    color = ZzzInkWhite
                )
                Text(
                    text = "PRIVATE // 财产信息",
                    style = ZzzMonoTagStyle.copy(fontSize = 8.5.sp),
                    color = ZzzInkMuted
                )
            }
            ZzzRecPill(label = "LOCK", dotColor = ZzzSignalOrange)
            TextButton(onClick = onExit) {
                Text(
                    text = "退出",
                    style = ZzzMonoTagStyle.copy(fontSize = 10.sp),
                    color = ZzzAcidGreen
                )
            }
        }
        return
    }

    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.outline.copy(alpha = 0.6f), shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Default.Lock, contentDescription = null, tint = theme.selection)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "私密模式",
                style = MaterialTheme.typography.titleMedium,
                color = theme.text
            )
            Text(
                text = "财产信息仅在本机保存",
                style = MaterialTheme.typography.labelSmall,
                color = theme.mutedText
            )
        }
        TextButton(onClick = onExit) { Text("退出") }
    }
}

@Composable
private fun AssetTotalCard(zzz: Boolean, state: AssetsUiState) {
    val theme = LocalAppThemeStyle.current
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LedgerSectionLabel(
                    text = "私密资产总额",
                    modifier = Modifier.weight(1f)
                )
                if (zzz) ZzzRecPill(label = "PRIVATE", dotColor = ZzzAcidGreen)
            }
            Text(
                text = state.totalText.asYuan(),
                style = if (zzz) {
                    ZzzItalicDisplayStyle.copy(
                        fontSize = 36.sp,
                        shadow = ZzzTitleShadow,
                        fontFeatureSettings = "tnum"
                    )
                } else {
                    MaterialTheme.typography.headlineMedium
                },
                color = if (zzz) ZzzInkWhite else theme.text
            )
            Text(
                text = "共 ${state.items.size} 项 · 仅保存在本机",
                style = MaterialTheme.typography.bodySmall,
                color = if (zzz) ZzzInkMuted else theme.mutedText
            )
        }
    }
}

@Composable
private fun AssetRow(
    asset: AssetRecord,
    zzz: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val theme = LocalAppThemeStyle.current
    val shape = if (zzz) ZzzSlotShape else MaterialTheme.shapes.medium
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (zzz) ZzzSurface else theme.surface)
            .then(
                if (zzz) {
                    Modifier.zzzHardwareBorder(
                        shape = ZzzSlotShape,
                        innerColor = ZzzBorderMetal,
                        outerWidth = 1.5.dp,
                        innerWidth = 1.dp
                    )
                } else {
                    Modifier.border(1.dp, theme.outline.copy(alpha = 0.5f), shape)
                }
            )
            .clickable(onClick = onEdit)
            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (zzz) ZzzCrtScreen else theme.background)
                .border(
                    1.dp,
                    if (zzz) ZzzBorderMuted else theme.outline.copy(alpha = 0.6f),
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = if (zzz) ZzzSignalOrange else theme.selection
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = asset.label,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = if (zzz) ZzzInkWhite else theme.text
            )
            if (asset.note.isNotBlank()) {
                Text(
                    text = asset.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (zzz) ZzzInkMuted else theme.mutedText
                )
            }
        }
        Text(
            text = asset.amountText.asYuan(),
            style = if (zzz) {
                ZzzItalicDisplayStyle.copy(fontSize = 16.sp, fontFeatureSettings = "tnum")
            } else {
                MaterialTheme.typography.titleMedium
            },
            color = if (zzz) ZzzAcidGreen else theme.selection
        )
        IconButton(onClick = onEdit) {
            Icon(
                Icons.Default.Edit,
                contentDescription = "编辑资产",
                modifier = Modifier.size(17.dp),
                tint = if (zzz) ZzzInkMuted else theme.mutedText
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "删除资产",
                modifier = Modifier.size(17.dp),
                tint = if (zzz) ZzzInkMuted else theme.mutedText
            )
        }
    }
}

@Composable
private fun AssetEditorDialog(
    asset: AssetRecord?,
    onDismiss: () -> Unit,
    onSave: (label: String, amount: String, note: String) -> Unit
) {
    var label by remember(asset) { mutableStateOf(asset?.label.orEmpty()) }
    var amount by remember(asset) { mutableStateOf(asset?.amountText.orEmpty()) }
    var note by remember(asset) { mutableStateOf(asset?.note.orEmpty()) }
    var localError by remember(asset) { mutableStateOf<String?>(null) }

    LedgerDialog(
        onDismissRequest = onDismiss,
        title = if (asset == null) "添加资产" else "编辑资产",
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LedgerTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = "资产名称（如：银行存款）",
                    singleLine = true
                )
                LedgerTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = "金额（元）",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                LedgerTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "备注（可选）",
                    minLines = 2
                )
                localError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            LedgerButton(
                onClick = {
                    val cents = Money.parse(amount)
                    when {
                        label.isBlank() -> localError = "资产名称不能为空"
                        cents == null || cents < 0 -> localError = "请输入正确的金额（最多两位小数，不能为负）"
                        else -> onSave(label, amount, note)
                    }
                }
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
