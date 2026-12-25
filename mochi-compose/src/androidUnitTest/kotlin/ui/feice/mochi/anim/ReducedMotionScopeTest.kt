// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.anim

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ui.feice.mochi.navigation.MochiSidebarLayout
import ui.feice.mochi.navigation.MochiSidebarState
import ui.feice.mochi.theme.MochiTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReducedMotionScopeTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun appSettingSkipsMotionAndCanBeTurnedOffAgain() {
        val reduce = mutableStateOf<Boolean?>(true)
        val state = MochiSidebarState(false)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(LocalMochiReduceMotion provides reduce.value) {
                MochiTheme(systemBarAppearance = false) {
                    MochiSidebarLayout(state, sidebar = { Box(Modifier.size(40.dp)) }) { Box(Modifier.size(40.dp)) }
                }
            }
        }
        rule.mainClock.advanceTimeBy(100)
        rule.runOnUiThread { state.open() }
        rule.mainClock.advanceTimeBy(64)
        assertEquals(1f, state.progress, 0f)

        rule.runOnUiThread {
            reduce.value = false
            Snapshot.sendApplyNotifications()
        }
        rule.mainClock.advanceTimeBy(100)
        rule.runOnUiThread { state.close() }
        rule.mainClock.advanceTimeBy(64)
        assertTrue("progress=${state.progress}", state.progress in 0.01f..0.99f)
    }

    @Test
    fun scaleFollowsTheSettingWithoutOverridingTheSystem() {
        var reduce = false
        val off = object : androidx.compose.ui.MotionDurationScale {
            override val scaleFactor = 0f
        }
        val scale = ReducibleMotionScale(null) { reduce }
        assertEquals(1f, scale.scaleFactor, 0f)
        reduce = true
        assertEquals(0f, scale.scaleFactor, 0f)
        assertEquals(0f, ReducibleMotionScale(off) { false }.scaleFactor, 0f)
    }
}
