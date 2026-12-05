package com.zhanglv.expense.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 主按钮形状：单切角 / 胶囊 / 圆角。 */
enum class ButtonShape { CUT_CORNER, CAPSULE, ROUNDED }

/** 筛选与页签的表达方式。 */
enum class ChipStyle { STICKER, SIDE_BAR, ARC_NODE, UNDERLINE, BOOKMARK }

/** 分组头（按天分组、章节标题）的表达方式。 */
enum class HeaderStyle { BLOCK, RULE, TICK, MIST, CHAPTER }

/**
 * 一套风格的形状与尺寸。数值取自各自 skill 的「控件规格」，
 * 尺寸是可调整的起点；斜切与倾斜只作用于底板，文字基线与触控热区保持水平。
 */
data class ThemeMetrics(
    /** 间距基线（4 dp 或 8 dp）。 */
    val spacingUnit: Dp,
    /** 控件内边距。 */
    val contentPadding: Dp,
    /** 主按钮高度。 */
    val buttonHeight: Dp,
    val buttonShape: ButtonShape,
    /** 切角大小或圆角半径，取决于 buttonShape。 */
    val buttonCut: Dp,
    /** 主按钮描边宽度；0 表示不描边。 */
    val buttonBorder: Dp,
    /** 卡片圆角。 */
    val cardRadius: Dp,
    /** 关键卡片单切角大小；0 表示不切角。 */
    val cardCut: Dp,
    val chipRadius: Dp,
    /** 描边粗细。 */
    val borderWidth: Dp,
    /** 按下压缩比例；1f 表示只换底色不压缩。 */
    val pressScale: Float,
    val chipStyle: ChipStyle,
    val headerStyle: HeaderStyle,
    /** 页头是否带细分隔线。 */
    val headerDivider: Boolean
) {

    fun toShapes(): Shapes = Shapes(
        extraSmall = RoundedCornerShape(chipRadius),
        small = RoundedCornerShape(chipRadius),
        medium = RoundedCornerShape(cardRadius),
        large = RoundedCornerShape(cardRadius),
        extraLarge = RoundedCornerShape(cardRadius)
    )
}
