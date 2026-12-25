// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.basic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebCapturePolicyTest {
    private val frame = 16_666_667L
    private val policy = WebCapturePolicy()

    private fun captures(frames: Int, from: Long, each: () -> Unit = {}): Int = (0 until frames).count {
        each()
        policy.shouldCapture(from + it * frame)
    }

    @Test
    fun pageAnimationsAreCapturedEveryOtherFrame() {
        assertTrue(policy.shouldCapture(frame))
        assertEquals(30, captures(60, from = 2 * frame))
    }

    @Test
    fun scrollingAndTouchKeepEveryFrame() {
        assertEquals(60, captures(60, from = frame) { policy.requestNow() })
        val start = 100 * frame
        policy.onTouch(start)
        assertEquals(60, captures(60, from = start))
        assertTrue(captures(60, from = start + 2_000_000_000L) <= 31)
    }

    @Test
    fun qualityReturnsOnlyAfterAFastStreak() {
        policy.onDrawn(3_600_000L)
        assertEquals(WebCapturePolicy.FastScale, policy.scale, 0f)
        repeat(WebCapturePolicy.UpscaleFrames - 1) { policy.onDrawn(1_000_000L) }
        policy.onDrawn(2_500_000L)
        repeat(WebCapturePolicy.UpscaleFrames - 1) { policy.onDrawn(1_000_000L) }
        assertEquals(WebCapturePolicy.FastScale, policy.scale, 0f)
        policy.onDrawn(1_000_000L)
        assertEquals(WebCapturePolicy.HighScale, policy.scale, 0f)
    }

    @Test
    fun aSlowFrameSkipsOnceThenCaptures() {
        policy.shouldCapture(frame)
        policy.onDrawn(5_000_000L)
        policy.requestNow()
        assertFalse(policy.shouldCapture(2 * frame))
        assertTrue(policy.shouldCapture(3 * frame))
    }
}
