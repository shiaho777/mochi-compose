// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.basic

import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ui.feice.mochi.theme.MochiTheme

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SliderInteractionTest {
    @get:Rule val rule = createComposeRule()

    private fun show(direction: LayoutDirection = LayoutDirection.Ltr, content: @Composable () -> Unit) = rule.setContent {
        MochiTheme(systemBarAppearance = false) {
            CompositionLocalProvider(LocalLayoutDirection provides direction, content = content)
        }
    }

    private fun press(keys: List<Key>) {
        val node = rule.onNodeWithTag("slider")
        node.performSemanticsAction(SemanticsActions.RequestFocus)
        keys.forEach { key ->
            node.performKeyInput { pressKey(key) }
            rule.waitForIdle()
        }
    }

    @Test
    fun arrowKeysMoveTheSliderAndCanLeaveADetent() {
        val value = mutableFloatStateOf(0.5f)
        var finished = 0
        show {
            MochiSlider(
                value.floatValue,
                { value.floatValue = it },
                Modifier.testTag("slider"),
                detents = listOf(0.5f),
                onValueChangeFinished = { finished++ },
            )
        }
        press(listOf(Key.DirectionRight, Key.DirectionRight))
        assertEquals(0.52f, value.floatValue, 0.0001f)
        press(listOf(Key.PageDown))
        assertEquals(0.42f, value.floatValue, 0.0001f)
        press(listOf(Key.MoveEnd))
        assertEquals(1f, value.floatValue, 0f)
        assertEquals(4, finished)
    }

    @Test
    fun arrowKeysFollowTheLayoutDirection() {
        val value = mutableIntStateOf(2)
        show(LayoutDirection.Rtl) { MochiStepSlider(value.intValue, { value.intValue = it }, 5, Modifier.testTag("slider")) }
        press(listOf(Key.DirectionRight))
        assertEquals(1, value.intValue)
        press(listOf(Key.DirectionLeft, Key.DirectionLeft))
        assertEquals(3, value.intValue)
        press(listOf(Key.DirectionUp))
        assertEquals(3, value.intValue)
    }

    @Test
    fun verticalSliderUsesUpAndDown() {
        val value = mutableFloatStateOf(0f)
        show {
            MochiVerticalSlider(value.floatValue, { value.floatValue = it }, Modifier.testTag("slider"), valueRange = -2f..2f, steps = 3)
        }
        press(listOf(Key.DirectionUp))
        assertEquals(1f, value.floatValue, 0.0001f)
        press(listOf(Key.DirectionDown, Key.DirectionDown))
        assertEquals(-1f, value.floatValue, 0.0001f)
    }

    @Test
    fun disabledStepSliderIsAnnouncedAsDisabled() {
        show { MochiStepSlider(1, {}, 3, Modifier.testTag("slider"), enabled = false) }
        rule.onNodeWithTag("slider").assertIsNotEnabled()
    }

    @Test
    fun grabbingFarAwayStartsFromTheThumbThenTracksTheFinger() {
        val clock = BroadcastFrameClock()
        val scope = CoroutineScope(Job() + Dispatchers.Unconfined + clock)
        var now = 0L
        fun frame() {
            now += 16_000_000L
            clock.sendFrame(now)
        }
        val slider = StepSliderMotion(0f)
        slider.grab(4f, scope, reduce = false)
        assertEquals(0f, slider.value, 0.0001f)
        repeat(3) { frame() }
        val midway = slider.value
        assertTrue(midway > 0f && midway < 4f)
        slider.dragTo(3.5f)
        assertEquals(midway - 0.5f, slider.value, 0.0001f)
        slider.release(0f)
        assertEquals(midway - 0.5f, slider.value, 0.0001f)

        slider.grab(2f, scope, reduce = false)
        repeat(60) { frame() }
        assertEquals(2f, slider.value, 0f)
        slider.release(0f)
        slider.grab(4f, scope, reduce = true)
        assertEquals(4f, slider.value, 0f)
        scope.cancel()
    }
}
