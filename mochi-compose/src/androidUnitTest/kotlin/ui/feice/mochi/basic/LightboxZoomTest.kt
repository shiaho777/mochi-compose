// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.basic

import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Recomposer
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.width
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ui.feice.mochi.theme.MochiTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h720dp-port-mdpi")
class LightboxZoomTest {
    @get:Rule val rule = createComposeRule()

    private val clock = BroadcastFrameClock()
    private val scope = CoroutineScope(Job() + Dispatchers.Unconfined + clock)
    private var now = 0L

    private fun transform() = LightboxTransform(scope).apply {
        viewport = Size(360f, 720f)
        media = Rect(0f, 225f, 360f, 495f)
    }

    private fun frames(count: Int, each: () -> Unit = {}) = repeat(count) {
        now += 16_000_000L
        clock.sendFrame(now)
        each()
    }

    @After fun tearDown() = scope.cancel()

    @Test
    fun pinchKeepsTheContentUnderTheFingers() {
        val t = transform()
        val from = Offset(120f, 300f)
        val to = Offset(130f, 320f)
        t.pinch(from, to, 2f)
        assertEquals(2f, t.zoom, 0.001f)
        val c = t.media.center
        val shown = Offset(c.x + t.panX + (from.x - c.x) * t.zoom, c.y + t.panY + (from.y - c.y) * t.zoom)
        assertEquals(to.x, shown.x, 0.01f)
        assertEquals(to.y, shown.y, 0.01f)
    }

    @Test
    fun zoomResistsPastItsLimitsAndSettlesBack() {
        val t = transform()
        val center = t.media.center
        t.pinch(center, center, 10f)
        assertTrue(t.zoom > LightboxTransform.MaxZoom && t.zoom < 10f)
        t.release(Offset.Zero, exponentialDecay(), reduceMotion = false)
        frames(120)
        assertEquals(LightboxTransform.MaxZoom, t.zoom, 0.001f)

        t.snapHome()
        t.pinch(center, center, 0.5f)
        assertTrue(t.zoom in 0.5f..0.99f)
        t.release(Offset.Zero, exponentialDecay(), reduceMotion = false)
        frames(120)
        assertEquals(1f, t.zoom, 0.001f)
    }

    @Test
    fun panStretchesPastTheEdgeAndReversesAlongTheSamePath() {
        val t = transform()
        t.pinch(t.media.center, t.media.center, 2f)
        val max = t.maxPan().x
        t.panBy(Offset(max, 0f))
        assertEquals(max, t.panX, 0.01f)
        t.panBy(Offset(100f, 0f))
        assertTrue(t.panX > max && t.panX < max + 60f)
        t.panBy(Offset(-100f, 0f))
        assertEquals(max, t.panX, 0.05f)
        t.panBy(Offset(100f, 0f))
        t.release(Offset.Zero, exponentialDecay(), reduceMotion = false)
        frames(120)
        assertEquals(max, t.panX, 0.5f)
    }

    @Test
    fun flingGlidesBouncesAtTheEdgeAndLeavesItWhenThrownInward() {
        val t = transform()
        t.pinch(t.media.center, t.media.center, 3f)
        val max = t.maxPan().x
        t.release(Offset(4000f, 0f), exponentialDecay(), reduceMotion = false)
        var peak = 0f
        frames(160) { peak = maxOf(peak, t.panX) }
        assertTrue("peak=$peak max=$max", peak > max + 1f)
        assertEquals(max, t.panX, 0.5f)

        t.release(Offset(-600f, 0f), exponentialDecay(), reduceMotion = false)
        frames(160)
        assertTrue("panX=${t.panX}", t.panX < max - 20f)
    }

    @Test
    fun reducedMotionSettlesImmediatelyWithoutGliding() {
        val t = transform()
        t.pinch(t.media.center, t.media.center, 8f)
        t.release(Offset(4000f, 0f), exponentialDecay(), reduceMotion = true)
        assertEquals(LightboxTransform.MaxZoom, t.zoom, 0f)
        assertTrue(abs(t.panX) <= t.maxPan().x)
    }

    @Test
    fun pinchGestureZoomsWithoutDismissing() {
        val state = openLightbox()
        val before = rule.onNodeWithTag("photo").getBoundsInRoot().width
        rule.onRoot().performTouchInput {
            down(0, Offset(center.x - 40f, center.y))
            down(1, Offset(center.x + 40f, center.y))
            repeat(8) {
                updatePointerBy(0, Offset(-8f, 0f))
                updatePointerBy(1, Offset(8f, 0f))
                move()
            }
            up(0)
            up(1)
        }
        rule.waitForIdle()
        assertNotNull(state.activeKey)
        assertTrue(rule.onNodeWithTag("photo").getBoundsInRoot().width > before * 1.8f)
    }

    @Test
    fun draggingFollowsWithoutRecomposingAndStillDismisses() {
        val state = openLightbox()
        rule.onRoot().performTouchInput {
            down(center)
            repeat(4) { moveBy(Offset(0f, 8f)) }
        }
        rule.waitForIdle()
        val recomposer = Recomposer.runningRecomposers.value.single()
        val before = recomposer.changeCount
        rule.onRoot().performTouchInput {
            repeat(10) { moveBy(Offset(0f, 4f)) }
        }
        rule.waitForIdle()
        assertEquals(before, recomposer.changeCount)
        rule.onRoot().performTouchInput {
            repeat(10) { moveBy(Offset(0f, 12f)) }
            up()
        }
        rule.waitForIdle()
        assertNull(state.activeKey)
    }

    private fun openLightbox(): MochiLightboxState {
        val state = MochiLightboxState()
        rule.setContent {
            MochiTheme(systemBarAppearance = false) {
                MochiLightbox(state, backdrop = null) {
                    Box(Modifier.fillMaxSize().testTag("photo"))
                }
            }
        }
        rule.runOnIdle { state.open("photo") }
        rule.waitForIdle()
        return state
    }
}
