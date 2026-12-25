// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.effect.glass

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ui.feice.mochi.effect.glass.engine.FrameSignal
import ui.feice.mochi.effect.glass.engine.WindowLumaCopy
import ui.feice.mochi.effect.glass.engine.adaptedContentColor

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AdaptiveGlassSamplingTest {
    @Test
    fun continuousDrawingCannotKeepAStaleCopyForever() {
        // 加载圈让窗口每 16ms 画一帧
        assertTrue(WindowLumaCopy.canReuseCopy(unchanged = false, sinceCopy = 1_500L, sinceDraw = 16L))
        assertFalse(WindowLumaCopy.canReuseCopy(unchanged = false, sinceCopy = 2_400L, sinceDraw = 16L))
    }

    @Test
    fun aStillWindowKeepsItsCopyAndASettledChangeReplacesIt() {
        assertTrue(WindowLumaCopy.canReuseCopy(unchanged = true, sinceCopy = 60_000L, sinceDraw = 60_000L))
        assertTrue(WindowLumaCopy.canReuseCopy(unchanged = false, sinceCopy = 1_000L, sinceDraw = 500L))
        assertFalse(WindowLumaCopy.canReuseCopy(unchanged = false, sinceCopy = 1_300L, sinceDraw = 500L))
    }

    @Test
    fun waitingResumesOnTheNextFrameAndCancelledWaitersAreIgnored() = runBlocking {
        val signal = FrameSignal()
        val sleeping = launch(Dispatchers.Unconfined, CoroutineStart.UNDISPATCHED) { signal.await() }
        val cancelled = launch(Dispatchers.Unconfined, CoroutineStart.UNDISPATCHED) { signal.await() }
        assertTrue(sleeping.isActive)
        cancelled.cancelAndJoin()
        signal.notifyFrame()
        assertTrue(sleeping.isCompleted && !sleeping.isCancelled)

        val next = launch(Dispatchers.Unconfined, CoroutineStart.UNDISPATCHED) { signal.await() }
        assertTrue(next.isActive)
        signal.notifyFrame()
        assertTrue(next.isCompleted)
    }

    @Test
    fun contentBesideGlassFollowsTheAdaptedTone() {
        val theme = Color(0xFF1B1B1F)
        assertEquals(theme, adaptedContentColor(theme, theme, null))
        assertEquals(MochiGlassContent.label(true), adaptedContentColor(theme, theme, true))
        assertEquals(0.94f * 0.38f, adaptedContentColor(theme.copy(alpha = 0.38f), theme, true).alpha, 0.01f)
        assertEquals(Color.Red, adaptedContentColor(Color.Red, theme, true))
    }
}
