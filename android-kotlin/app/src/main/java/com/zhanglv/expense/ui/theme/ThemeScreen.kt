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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.zhanglv.expense.ui.home.ZzzAcidGreenStripe
import com.zhanglv.expense.ui.home.ZzzBorderHard
import com.zhanglv.expense.ui.home.ZzzBorderMetal
import com.zhanglv.expense.ui.home.ZzzCrtScreen
import com.zhanglv.expense.ui.home.ZzzInkMuted
import com.zhanglv.expense.ui.home.ZzzInkWhite
import com.zhanglv.expense.ui.home.ZzzPanelShape
import com.zhanglv.expense.ui.home.ZzzPillShape
import com.zhanglv.expense.ui.home.ZzzSurface
import com.zhanglv.expense.ui.home.ZzzTagShape
import com.zhanglv.expense.ui.home.rememberZzzStripePhase
import com.zhanglv.expense.ui.home.zzzDiagonalStripes
import com.zhanglv.expense.ui.home.zzzHardShadow
import com.zhanglv.expense.ui.home.zzzHardwareBorder
import com.zhanglv.expense.ui.home.zzzWallpaper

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
                subtitle = "SYS // THEME",
                onBack = onBack
            )
        }
    ) { padding ->
        val zzz = isZzzTheme
        val stripePhase = if (zzz) rememberZzzStripePhase() else 0f
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (zzz) Modifier.zzzWallpaper() else Modifier)
                .padding(padding)
                .selectableGroup(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(AppThemeStyle.entries, key = { it.id }) { style ->
                ThemeOption(
                    style = style,
                    selected = current == style,
                    stripePhase = stripePhase,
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
    stripePhase: Float,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val zzz = isZzzTheme
    val shape = if (zzz) ZzzPanelShape else MaterialTheme.shapes.medium
    val outline = when {
        selected && zzz -> ZzzAcidGreen
        selected -> colors.secondary
        zzz -> ZzzBorderMetal
        else -> colors.outlineVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (zzz && selected) Modifier.zzzHardShadow(shape, 3.dp) else Modifier)
            .clip(shape)
            .background(if (zzz) ZzzSurface else colors.surface)
            .then(
                if (zzz) {
                    Modifier.zzzHardwareBorder(
                        shape = shape,
                        outerColor = if (selected) ZzzAcidGreen else ZzzBorderHard,
                        innerColor = if (selected) ZzzAcidGreen.copy(alpha = 0.5f) else ZzzBorderMetal
                    )
                } else {
                    Modifier.border(
                        width = if (selected) 2.dp else 1.dp,
                        color = outline,
                        shape = shape
                    )
                }
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 76.dp)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (zzz && selected) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(ZzzAcidGreen)
                    .zzzDiagonalStripes(
                        stripeColor = ZzzAcidGreenStripe,
                        spacing = 8.dp,
                        strokeWidth = 3.dp,
                        phase = stripePhase
                    )
            )
        }
        val sampleShape = if (zzz) ZzzTagShape else RoundedCornerShape(6.dp)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(sampleShape)
                .background(style.background, sampleShape)
                .border(1.dp, colors.outline, sampleShape),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    Modifier
                        .width(12.dp)
                        .height(20.dp)
                        .background(style.accent, RoundedCornerShape(2.dp))
                )
                Box(
                    Modifier
                        .width(12.dp)
                        .height(20.dp)
                        .background(style.selection, RoundedCornerShape(2.dp))
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    style.displayName,
                    style = if (zzz) ZzzItalicDisplayStyle.copy(fontSize = 18.sp) else MaterialTheme.typography.titleMedium,
                    color = if (zzz) ZzzInkWhite else colors.onSurface
                )
                if (zzz && selected) {
                    Box(
                        modifier = Modifier
                            .clip(ZzzPillShape)
                            .background(ZzzCrtScreen)
                            .border(1.dp, ZzzAcidGreen, ZzzPillShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = ZzzMonoTagStyle.copy(fontSize = 9.sp),
                            color = ZzzAcidGreen
                        )
                    }
                }
            }
            Text(
                style.description,
                style = MaterialTheme.typography.bodySmall,
                color = if (zzz) ZzzInkMuted else colors.onSurfaceVariant
            )
        }
        RadioButton(selected = selected, onClick = null)
    }
}