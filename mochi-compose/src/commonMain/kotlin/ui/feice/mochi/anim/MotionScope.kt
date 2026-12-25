// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.anim

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.plus

/**
 * 跑位移和弹性动画的协程作用域。应用开启 [LocalMochiReduceMotion] 时，里面的动画直接到位，和系统关闭动画时一样。
 * 协程里的其他逻辑照常执行。
 */
@Composable
internal fun rememberMotionScope(): CoroutineScope {
    val base = rememberCoroutineScope()
    val reduce by rememberUpdatedState(mochiReduceMotion())
    return remember(base) { base + ReducibleMotionScale(base.coroutineContext[MotionDurationScale]) { reduce } }
}

/** 开启减弱动态效果时直接到位，否则使用原来的动画。 */
@Composable
internal fun <T> AnimationSpec<T>.orSnapIfReduced(): AnimationSpec<T> = if (mochiReduceMotion()) snap() else this

internal class ReducibleMotionScale(private val system: MotionDurationScale?, private val reduce: () -> Boolean) : MotionDurationScale {
    override val scaleFactor: Float get() = if (reduce()) 0f else system?.scaleFactor ?: 1f
}
