// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.basic.parts

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import ui.feice.mochi.anim.MochiMotionTokens

/** 从远处接手拖动时，拇指和手指之间的距离。它单独收敛到 0，手指的每次移动仍然 1:1 生效。 */
internal class DragCatchUp {
    var offset by mutableFloatStateOf(0f)
        private set
    private var job: Job? = null

    fun begin(gap: Float, scope: CoroutineScope, reduceMotion: Boolean) {
        clear()
        if (reduceMotion || gap == 0f) return
        offset = gap
        job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            AnimationState(gap).animateTo(0f, MochiMotionTokens.QuickSettle) { offset = value }
        }
    }

    fun clear() {
        job?.cancel()
        job = null
        offset = 0f
    }
}
