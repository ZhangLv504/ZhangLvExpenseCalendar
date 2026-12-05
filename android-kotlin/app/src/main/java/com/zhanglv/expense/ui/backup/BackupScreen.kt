package com.zhanglv.expense.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.zhanglv.expense.domain.BackupCodec
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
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
            TopAppBar(
                title = { Text("备份与恢复") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.busy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            BackupActionCard(
                title = "导出完整备份",
                description = "将全部账目、分类与预算导出为 JSON 文件，可用于换机或留档。",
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
                description = "选择本应用导出的 JSON 备份。恢复会覆盖当前全部账目、分类与预算，且不可撤销。也支持导入旧版（Qt）备份文件。",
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
        AlertDialog(
            onDismissRequest = viewModel::cancelImport,
            title = {
                Text(if (state.pendingLegacy) "恢复旧版备份？" else "恢复备份？")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.pendingSummary)
                    if (state.pendingLegacy) {
                        Text("检测到旧版（Qt）备份，将按分类名称重建分类。")
                    }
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
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onClick, enabled = enabled) {
                Text(buttonText)
            }
        }
    }
}
