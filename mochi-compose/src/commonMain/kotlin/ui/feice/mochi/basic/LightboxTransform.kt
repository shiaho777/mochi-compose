// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.basic

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateTo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import ui.feice.mochi.anim.MochiMotionTokens
import ui.feice.mochi.effect.content.forPixels

/**
 * 图片查看器的缩放和平移。手势直接写入数值，动画只在松手后运行；新的手势接手时先停掉动画，从当前画面继续。
 * 平移以图片中心为原点，与 `graphicsLayer` 的缩放中心一致。
 */
internal class LightboxTransform(private val scope: CoroutineScope) {
    var zoom by mutableFloatStateOf(1f)
        private set
    var panX by mutableFloatStateOf(0f)
        private set
    var panY by mutableFloatStateOf(0f)
        private set

    /** 未缩放时图片在容器里的位置。 */
    var media: Rect = Rect.Zero
    var viewport: Size = Size.Zero

    private var job: Job? = null

    /** 惯性或边缘回弹正在进行，按下手指就应停住。 */
    var flinging = false
        private set

    val zoomed: Boolean get() = zoom > ZoomedThreshold

    fun maxPan(atZoom: Float = zoom): Offset = Offset(
        ((media.width * atZoom - viewport.width) / 2f).coerceAtLeast(0f),
        ((media.height * atZoom - viewport.height) / 2f).coerceAtLeast(0f),
    )

    fun stop() {
        job?.cancel()
        job = null
        flinging = false
    }

    fun snapHome() {
        stop()
        zoom = 1f
        panX = 0f
        panY = 0f
    }

    /** 单指平移。越过边缘后阻力逐渐变大。 */
    fun panBy(delta: Offset) {
        val max = maxPan()
        panX = band(unband(panX, max.x, viewport.width) + delta.x, max.x, viewport.width)
        panY = band(unband(panY, max.y, viewport.height) + delta.y, max.y, viewport.height)
    }

    /** 双指缩放。两指中心按住的画面位置始终留在两指中心下方。 */
    fun pinch(from: Offset, to: Offset, scale: Float) {
        if (!scale.isFinite() || scale <= 0f) return
        val next = dampZoom(undampZoom(zoom) * scale)
        val pan = panFor(from, to, next)
        zoom = next
        panX = pan.x
        panY = pan.y
    }

    fun toggleZoom(at: Offset, reduceMotion: Boolean) {
        if (zoom > 1.05f) {
            animate(1f, Offset.Zero, MochiMotionTokens.Control, reduceMotion)
        } else {
            val target = MochiLightboxDefaults.DoubleTapZoom
            animate(target, panFor(at, at, target).within(maxPan(target)), MochiMotionTokens.Pop, reduceMotion)
        }
    }

    /** 松手后回到允许的范围；速度足够时继续滑行。 */
    fun release(velocity: Offset, decay: DecayAnimationSpec<Float>, reduceMotion: Boolean) {
        val target = when {
            zoom < SnapHomeZoom -> 1f
            zoom > MaxZoom -> MaxZoom
            else -> zoom
        }
        if (target != zoom || reduceMotion) {
            // 收回倍率时以容器中心为准，正在看的位置不会跑掉。
            val center = Offset(viewport.width / 2f, viewport.height / 2f)
            val pan = if (target == 1f) Offset.Zero else panFor(center, center, target).within(maxPan(target))
            if (target != zoom || pan != Offset(panX, panY)) animate(target, pan, MochiMotionTokens.Control, reduceMotion)
            return
        }
        val max = maxPan()
        stop()
        flinging = true
        job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            coroutineScope {
                launch { glide(panX, velocity.x, max.x, decay) { panX = it } }
                launch { glide(panY, velocity.y, max.y, decay) { panY = it } }
            }
            flinging = false
        }
    }

    /** 关闭查看器时回到原始大小。 */
    suspend fun animateHome() {
        stop()
        animateTo(1f, Offset.Zero, MochiMotionTokens.Settle)
    }

    private fun animate(targetZoom: Float, pan: Offset, spec: FiniteAnimationSpec<Float>, reduceMotion: Boolean) {
        stop()
        if (reduceMotion) {
            zoom = targetZoom
            panX = pan.x
            panY = pan.y
        } else {
            job = scope.launch(start = CoroutineStart.UNDISPATCHED) { animateTo(targetZoom, pan, spec) }
        }
    }

    // 倍率和位移共用同一段进度，途中焦点沿直线移动。
    private suspend fun animateTo(targetZoom: Float, pan: Offset, spec: FiniteAnimationSpec<Float>) {
        val z0 = zoom
        val x0 = panX
        val y0 = panY
        AnimationState(0f).animateTo(1f, spec) {
            zoom = z0 + (targetZoom - z0) * value
            panX = x0 + (pan.x - x0) * value
            panY = y0 + (pan.y - y0) * value
        }
    }

    private fun panFor(from: Offset, to: Offset, nextZoom: Float): Offset {
        val c = media.center
        val k = nextZoom / zoom
        return Offset(
            to.x - c.x - (from.x - c.x - panX) * k,
            to.y - c.y - (from.y - c.y - panY) * k,
        )
    }

    private suspend fun glide(start: Float, velocity: Float, max: Float, decay: DecayAnimationSpec<Float>, set: (Float) -> Unit) {
        var position = start
        var speed = velocity
        if (abs(start) <= max) {
            if (max <= 0f) return
            if (speed == 0f) return
            AnimationState(start, speed).animateDecay(decay) {
                position = value.coerceIn(-max, max)
                set(position)
                speed = this.velocity
                // 从边缘向内滑时，起点也等于边界，只有继续向外才算碰到边
                if (abs(value) >= max && value * speed > 0f) cancelAnimation()
            }
            if (abs(position) < max) return
        }
        // 剩余速度交给弹簧，碰到边缘时轻轻越过再收回，不会硬停。
        val edge = max * sign(position)
        AnimationState(position, speed).animateTo(edge, EdgeSpring) { set(value) }
    }

    internal companion object {
        const val MaxZoom = 5f
        private const val ZoomedThreshold = 1.02f
        private const val SnapHomeZoom = 1.05f
        private const val EdgeStiffness = 0.55f
        private val EdgeSpring = MochiMotionTokens.Control.forPixels()

        private fun Offset.within(max: Offset) = Offset(x.coerceIn(-max.x, max.x), y.coerceIn(-max.y, max.y))

        /** 超出 [max] 的距离按双曲线压缩，最多接近 [extent]。 */
        fun band(raw: Float, max: Float, extent: Float): Float {
            val over = abs(raw) - max
            if (over <= 0f || extent <= 0f) return raw.coerceIn(-max, max)
            return sign(raw) * (max + extent * over * EdgeStiffness / (extent + over * EdgeStiffness))
        }

        fun unband(shown: Float, max: Float, extent: Float): Float {
            val over = (abs(shown) - max).coerceAtMost(extent * 0.98f)
            if (over <= 0f || extent <= 0f) return shown
            return sign(shown) * (max + extent * over / (EdgeStiffness * (extent - over)))
        }

        fun dampZoom(raw: Float): Float = when {
            raw < 1f -> raw.pow(0.5f)
            raw > MaxZoom -> MaxZoom * (raw / MaxZoom).pow(0.35f)
            else -> raw
        }

        fun undampZoom(shown: Float): Float = when {
            shown < 1f -> shown.pow(2f)
            shown > MaxZoom -> MaxZoom * (shown / MaxZoom).pow(1f / 0.35f)
            else -> shown
        }
    }
}
