package com.zhanglv.expense.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zhanglv.expense.data.AppSettings
import com.zhanglv.expense.ui.theme.components.AppScaffold
import kotlinx.coroutines.launch

/** 主题风格选择页：五套风格，点选立即生效并持久化。 */
@Composable
fun ThemeScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val current by settings.themeStyle.collectAsStateWithLifecycle()
    val palette = LocalThemePalette.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    AppScaffold(
        title = "主题风格",
        onBack = onBack,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "选择界面风格，切换后立即生效。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurfaceVariant
                )
            }
            items(AppThemeStyle.entries, key = { it.id }) { style ->
                ThemeStyleRow(
                    style = style,
                    selected = style == current,
                    onClick = {
                        settings.setThemeStyle(style)
                        scope.launch {
                            snackbarHostState.showSnackbar("已切换为${style.displayName}风格")
                        }
                    }
                )
            }
            item {
                Text(
                    text = "主题仅影响界面外观，不影响账目数据。",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ThemeStyleRow(
    style: AppThemeStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalThemePalette.current
    val shape = cardShapeFor(LocalThemeMetrics.current)
    val swatchShape = RoundedCornerShape(4.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) palette.primary else palette.outlineVariant,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(
                style.palette.background,
                style.palette.surface,
                style.palette.primary,
                style.palette.onSurfaceVariant
            ).forEach { color ->
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(swatchShape)
                        .background(color)
                        .border(1.dp, palette.outlineVariant, swatchShape)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = style.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = palette.onSurface
            )
            Text(
                text = style.tagline,
                style = MaterialTheme.typography.labelMedium,
                color = palette.onSurfaceVariant
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "当前风格",
                tint = palette.primary
            )
        }
    }
}
