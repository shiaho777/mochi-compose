// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 放进固定尺寸里的文字（圆圈、滚轮的一格）跟随系统字号放大时，不超过 [max]。
 * 只限制放大的部分，不会比默认字号更小。
 */
internal fun TextStyle.limitScaledFont(max: Dp, density: Density): TextStyle {
    if (density.fontScale <= 1f || !fontSize.isSp) return this
    return with(density) {
        val actual = fontSize.toDp()
        if (actual <= max) return@with this@limitScaledFont
        // 大字号的缩放不是线性的，所以先算出目标尺寸，再换算回 sp
        val target = maxOf(max, fontSize.value.dp)
        copy(
            fontSize = target.toSp(),
            lineHeight = if (lineHeight.isSp) (lineHeight.toDp() * (target / actual)).toSp() else lineHeight,
        )
    }
}
