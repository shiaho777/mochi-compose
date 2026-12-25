// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.effect.glass.engine

import kotlin.coroutines.resume
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine

/** 等待窗口的下一次绘制。没有人等待时，[notifyFrame] 几乎没有开销，可以每帧调用。 */
internal class FrameSignal {
    private val lock = Any()
    private var waiters = ArrayList<CancellableContinuation<Unit>>(2)

    @Volatile
    private var waiting = false

    suspend fun await() = suspendCancellableCoroutine { continuation ->
        synchronized(lock) {
            waiters += continuation
            waiting = true
        }
        continuation.invokeOnCancellation {
            synchronized(lock) {
                waiters -= continuation
                waiting = waiters.isNotEmpty()
            }
        }
    }

    fun notifyFrame() {
        if (!waiting) return
        val woken = synchronized(lock) {
            waiting = false
            waiters.also { waiters = ArrayList(2) }
        }
        woken.forEach { if (it.isActive) it.resume(Unit) }
    }
}
