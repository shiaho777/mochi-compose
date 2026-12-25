// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.basic

/** 决定网页背景何时取样、用多高的分辨率。时间都以纳秒计，和 `Choreographer` 的帧时间同一时钟。 */
internal class WebCapturePolicy {
    var scale: Float = HighScale
        private set

    private var lastDrawNs = 0L
    private var fastFrames = 0
    private var skippedSlowFrame = false
    private var lastCaptureAt = 0L
    private var lastTouchAt = 0L
    private var urgent = true

    fun reset() {
        scale = HighScale
        lastDrawNs = 0L
        fastFrames = 0
        skippedSlowFrame = false
        urgent = true
    }

    /** 滚动、尺寸或页面变化：下一帧必须取样。 */
    fun requestNow() {
        urgent = true
    }

    /** 手指碰过网页后的一段时间内，重绘可能来自网页内部滚动，按每帧取样。 */
    fun onTouch(nowNs: Long) {
        lastTouchAt = nowNs
    }

    /** 返回 `false` 时应等下一帧再问。 */
    fun shouldCapture(frameNs: Long): Boolean {
        if (lastDrawNs > SlowFrameNs && !skippedSlowFrame) {
            skippedSlowFrame = true
            return false
        }
        val touched = lastTouchAt != 0L && frameNs - lastTouchAt < TouchWindowNs
        if (!urgent && !touched && frameNs - lastCaptureAt in 0L until RedrawIntervalNs) return false
        skippedSlowFrame = false
        urgent = false
        lastCaptureAt = frameNs
        return true
    }

    /** 降档看一帧，升档要连续多帧都有余量，避免在两档之间来回切换。 */
    fun onDrawn(drawNs: Long) {
        lastDrawNs = drawNs
        when {
            drawNs > DownscaleNs -> {
                scale = FastScale
                fastFrames = 0
            }

            scale < HighScale && drawNs in 1L until UpscaleNs -> if (++fastFrames >= UpscaleFrames) {
                scale = HighScale
                fastFrames = 0
            }

            else -> fastFrames = 0
        }
    }

    internal companion object {
        const val HighScale = 0.65f
        const val FastScale = 0.50f
        const val UpscaleFrames = 12
        private const val DownscaleNs = 3_500_000L
        private const val UpscaleNs = 1_800_000L
        private const val SlowFrameNs = 4_000_000L

        /** 网页自己的动画最多约每秒取样 30 次，玻璃后面的模糊画面看不出差别 */
        private const val RedrawIntervalNs = 30_000_000L
        private const val TouchWindowNs = 1_500_000_000L
    }
}
