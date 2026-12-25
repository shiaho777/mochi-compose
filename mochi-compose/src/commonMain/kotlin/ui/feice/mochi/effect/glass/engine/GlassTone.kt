// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.effect.glass.engine

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import ui.feice.mochi.effect.glass.MochiGlassContent
import ui.feice.mochi.theme.MochiTheme

/** 把玻璃自适应后的明暗交给叠在它旁边、不在它 content 里的图标和文字。没翻转时 [adapted] 是 `null`。 */
@Stable
internal class GlassTone {
    var adapted: Boolean? by mutableStateOf(null)

    // 没翻转过就直接用原色，切主题时不多一段渐变
    internal var everAdapted = false
}

/** [base] 是主题的文字色（可带透明度）时跟着玻璃翻明暗；调用方自己指定的颜色保持不变。 */
@Composable
internal fun GlassTone.contentColor(base: Color): Color {
    val dark = adapted
    if (dark != null) everAdapted = true
    val target = adaptedContentColor(base, MochiTheme.colorScheme.onSurface, dark)
    if (!everAdapted) return target
    return animateColorAsState(target, tween(180, easing = AdaptContentEasing), label = "glassTone").value
}

internal fun adaptedContentColor(base: Color, themeContent: Color, dark: Boolean?): Color {
    if (dark == null || base.copy(alpha = 1f) != themeContent.copy(alpha = 1f)) return base
    val label = MochiGlassContent.label(dark)
    return label.copy(alpha = label.alpha * base.alpha)
}
