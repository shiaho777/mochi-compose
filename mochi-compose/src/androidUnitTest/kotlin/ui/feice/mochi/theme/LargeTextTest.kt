// Copyright 2026, mochi-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.feice.mochi.theme

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ui.feice.mochi.list.MochiListRow

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-mdpi")
class LargeTextTest {
    @get:Rule val rule = createComposeRule()

    private val style = TextStyle(fontSize = 20.sp, lineHeight = 30.sp)

    @Test
    fun fixedSizeTextStopsGrowingAtTheLimitButNeverShrinksBelowTheDefault() {
        assertEquals(style, style.limitScaledFont(10.dp, Density(1f, 1f)))
        assertEquals(style, style.limitScaledFont(40.dp, Density(1f, 1.5f)))

        with(Density(1f, 1.5f)) {
            assertEquals(24f, style.limitScaledFont(24.dp, this).fontSize.toDp().value, 0.1f)
        }
        with(Density(1f, 2f)) {
            assertEquals(20f, style.limitScaledFont(10.dp, this).fontSize.toDp().value, 0.1f)
        }
    }

    @Test
    fun listTitleWrapsInsteadOfTruncatingWhenTextIsLarge() {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 1.6f)) {
                MochiTheme(systemBarAppearance = false) {
                    MochiListRow("无线局域网", Modifier.width(250.dp), value = "HONOR-1059", onClick = {})
                }
            }
        }
        val results = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText("无线局域网", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        assertEquals(2, results.single().lineCount)
        assertFalse(results.single().isLineEllipsized(1))
    }

    @Test
    fun rowThatFitsOnOneLineKeepsBothTextsWhole() {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 1.6f)) {
                MochiTheme(systemBarAppearance = false) {
                    MochiListRow("网络", Modifier.width(360.dp), value = "HONOR-1059", chevron = true, onClick = {})
                }
            }
        }
        for (text in listOf("网络", "HONOR-1059")) {
            val results = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
            assertEquals(text, 1, results.single().lineCount)
            assertFalse(text, results.single().isLineEllipsized(0))
        }
    }

    @Test
    fun wrappedValueStaysInsideTheRow() {
        val value = "一段很长很长的当前选项说明文字"
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 1.6f)) {
                MochiTheme(systemBarAppearance = false) {
                    MochiListRow("网络", Modifier.width(300.dp).testTag("row"), value = value, chevron = true, onClick = {})
                }
            }
        }
        val row = rule.onNodeWithTag("row").fetchSemanticsNode().boundsInRoot
        val text = rule.onNodeWithText(value, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("$text in $row", text.top >= row.top && text.bottom <= row.bottom)
    }
}
