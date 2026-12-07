package com.zhanglv.expense.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhanglv.expense.data.LedgerRepository
import com.zhanglv.expense.domain.BackupCipher
import com.zhanglv.expense.domain.BackupCodec
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzRecessed
import com.zhanglv.expense.ui.home.zzzWallpaper
import com.zhanglv.expense.ui.theme.LedgerButton
import com.zhanglv.expense.ui.theme.LedgerDialog
import com.zhanglv.expense.ui.theme.LedgerPanel
import com.zhanglv.expense.ui.theme.LedgerSectionLabel
import com.zhanglv.expense.ui.theme.LedgerTopBar
import com.zhanglv.expense.ui.theme.isZzzTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    repository: LedgerRepository,
    onBack: () -> Unit,
    viewModel: BackupViewModel = viewModel(factory = BackupViewModelFactory(repository))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.setBusy(true)
                try {
                    withContext(Dispatchers.IO) {
                        val data = repository.exportBackup()
                        val json = BackupCodec.build(data)
                        val encrypted = BackupCipher.encrypt(json)
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(encrypted.toByteArray(Charsets.UTF_8))
                        } ?: throw IllegalStateException("无法写入所选文件")
                    }
                    viewModel.postMessage("备份已导出")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    viewModel.postMessage(e.message ?: "导出失败")
                } finally {
                    viewModel.setBusy(false)
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.setBusy(true)
                val raw = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                            ?: throw IllegalStateException("无法读取所选文件")
                    }
                }
                viewModel.setBusy(false)
                raw.onSuccess { viewModel.prepareImport(it) }
                    .onFailure { viewModel.postMessage(it.message ?: "读取失败") }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LedgerTopBar(
                title = "备份与恢复",
                subtitle = "HDD // ARCHIVE",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        val zzz = isZzzTheme
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.busy) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (zzz) ZzzAcidGreen else ProgressIndicatorDefaults.linearColor,
                    trackColor = if (zzz) ZzzRecessed else ProgressIndicatorDefaults.linearTrackColor
                )
            }

            BackupActionCard(
                title = "导出完整备份",
                description = "将全部账目、分类、预算与私密资产加密后导出为 JSON 备份，可用于换机或留档。",
                buttonText = "导出备份",
                enabled = !state.busy,
                onClick = {
                    val name = "zhanglv-backup-" +
                        SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".json"
                    exportLauncher.launch(name)
                }
            )

            BackupActionCard(
                title = "从备份恢复",
                description = "选择本应用导出的加密备份（兼容旧版明文备份）。恢复会覆盖当前全部账目、分类、预算与私密资产，且不可撤销。",
                buttonText = "选择备份文件",
                enabled = !state.busy,
                onClick = {
                    importLauncher.launch(arrayOf("*/*"))
                }
            )

            Text(
                text = "提示：恢复前建议先导出当前备份。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    val pending = state.pending
    if (pending != null) {
        LedgerDialog(
            onDismissRequest = viewModel::cancelImport,
            title = "恢复备份？",
            destructive = true,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.pendingSummary)
                    Text("恢复将覆盖当前全部数据，且不可撤销。")
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmImport) { Text("继续恢复") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelImport) { Text("取消") }
            }
        )
    }
}

@Composable
private fun BackupActionCard(
    title: String,
    description: String,
    buttonText: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    LedgerPanel(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LedgerSectionLabel(title)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LedgerButton(onClick = onClick, enabled = enabled) {
                Text(buttonText)
            }
        }
    }
}
