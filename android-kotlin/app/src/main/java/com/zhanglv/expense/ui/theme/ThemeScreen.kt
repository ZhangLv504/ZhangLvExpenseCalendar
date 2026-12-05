package com.zhanglv.expense.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhanglv.expense.ui.home.ZzzAcidGreen
import com.zhanglv.expense.ui.home.ZzzInfoPanelShape
import com.zhanglv.expense.ui.home.ZzzStickerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeScreen(
    current: AppThemeStyle,
    onSelect: (AppThemeStyle) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LedgerTopBar(
                title = "主题风格",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .selectableGroup(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(AppThemeStyle.entries, key = { it.id }) { style ->
                ThemeOption(
                    style = style,
                    selected = current == style,
                    onClick = { onSelect(style) }
                )
            }
        }
    }
}

@Composable
private fun ThemeOption(
    style: AppThemeStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val zzz = isZzzTheme
    val shape = if (zzz) ZzzInfoPanelShape else MaterialTheme.shapes.medium
    val outline = when {
        selected && zzz -> ZzzAcidGreen
        selected -> colors.secondary
        else -> colors.outlineVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (zzz) ZzzPanelInk else colors.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = outline,
                shape = shape
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 76.dp)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val sampleShape = if (zzz) ZzzStickerShape else RoundedCornerShape(6.dp)
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(style.background, sampleShape)
                .border(1.dp, colors.outline, sampleShape),
            contentAlignment = Alignment.Center
        ) {
            val accentShape = if (zzz) ZzzStickerShape else RoundedCornerShape(3.dp)
            Box(Modifier.size(18.dp).background(style.accent, accentShape))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                style.displayName,
                style = if (zzz) ZzzDisplayStyle.copy(fontSize = 18.sp) else MaterialTheme.typography.titleMedium
            )
            Text(
                style.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        RadioButton(selected = selected, onClick = null)
    }
}