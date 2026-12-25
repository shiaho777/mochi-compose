// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.basic.parts

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt
import ui.feice.mochi.shape.LocalMochiPreviewOnly
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.mochiFocusRing

/** 让滑块可以用 Tab 选中，并显示键盘焦点框。 */
@Composable
internal fun Modifier.sliderFocus(enabled: Boolean, inset: Dp): Modifier =
    this.mochiFocusRing(MochiCapsule, inset = inset).focusable(enabled && !LocalMochiPreviewOnly.current)

/**
 * 键盘调节滑块。横向滑块响应左右方向键，竖向响应上下方向键，另一个方向留给焦点移动。
 * Page Up / Page Down 走大约十分之一，Home / End 到两端。
 *
 * @param divisions 整条分成几段，`0` 表示连续，每次按键走百分之一。
 * @param fraction 当前位置，范围 0 到 1。
 * @param onMove 位置改变时调用。
 * @param onFinished 调节过之后松开按键时调用。
 */
internal fun Modifier.sliderKeys(
    enabled: Boolean,
    rtl: Boolean,
    divisions: Int,
    fraction: () -> Float,
    onMove: (Float) -> Unit,
    vertical: Boolean = false,
    onFinished: (() -> Unit)? = null,
): Modifier {
    if (!enabled) return this
    return onKeyEvent { event ->
        val parts = if (divisions > 0) divisions else ContinuousDivisions
        val next = sliderKeyTarget(event.key, fraction(), parts, rtl, vertical, discrete = divisions > 0) ?: return@onKeyEvent false
        when (event.type) {
            KeyEventType.KeyDown -> if (next != fraction()) onMove(next)
            KeyEventType.KeyUp -> onFinished?.invoke()
        }
        true
    }
}

/** 不是滑块按键时返回 `null`。 */
internal fun sliderKeyTarget(key: Key, fraction: Float, divisions: Int, rtl: Boolean, vertical: Boolean, discrete: Boolean): Float? {
    val page = (divisions / 10f).roundToInt().coerceAtLeast(1)
    val forward = if (rtl) -1 else 1
    val move = when (key) {
        Key.DirectionRight -> if (vertical) return null else forward
        Key.DirectionLeft -> if (vertical) return null else -forward
        Key.DirectionUp -> if (vertical) 1 else return null
        Key.DirectionDown -> if (vertical) -1 else return null
        Key.PageUp -> page
        Key.PageDown -> -page
        Key.MoveHome -> return 0f
        Key.MoveEnd -> return 1f
        else -> return null
    }
    val moved = if (discrete) {
        ((fraction * divisions).roundToInt() + move) / divisions.toFloat()
    } else {
        fraction + move / divisions.toFloat()
    }
    return moved.coerceIn(0f, 1f)
}

private const val ContinuousDivisions = 100
