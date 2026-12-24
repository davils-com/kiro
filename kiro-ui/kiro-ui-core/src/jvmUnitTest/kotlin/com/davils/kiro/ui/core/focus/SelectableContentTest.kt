/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.core.focus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeysDown
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.focus.fixture.RecordingClipboard
import com.davils.kiro.ui.core.focus.fixture.Target
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val BEFORE: String = "before"

private const val AFTER: String = "after"

private const val WORD: String = "Pressure"

private fun ComposeUiTest.press(key: Key) {
    onRoot().performKeyInput { pressKey(key) }
    waitForIdle()
}

@Composable
private fun Page(onCopy: (text: Any?) -> Unit = {}, onFocus: (isFocused: Boolean) -> Unit = {}) {
    ThemeProvider(theme = Theme.light()) {
        val system = LocalClipboard.current
        val clipboard = remember(system) { RecordingClipboard(system = system, onCopy = onCopy) }
        CompositionLocalProvider(value = LocalClipboard provides clipboard) {
            Column {
                Target(BEFORE)
                SelectableContent(modifier = Modifier.onFocusChanged { state -> onFocus(state.hasFocus) }) {
                    BasicText(WORD)
                }
                Target(AFTER)
            }
        }
    }
}

class SelectableContentTest : FunSpec({
    test("is no stop of the Tab key") {
        runComposeUiTest {
            setContent { Page() }
            press(Key.Tab)
            onNodeWithTag(BEFORE).assertIsFocused()
            press(Key.Tab)
            onNodeWithTag(AFTER).assertIsFocused()
        }
    }

    test("keeps what was selected with a pointer while its keys copy it") {
        val copied = mutableListOf<Any?>()
        val focused = mutableListOf(false)
        runComposeUiTest {
            setContent { Page(onCopy = { text -> copied += text }, onFocus = { isFocused -> focused += isFocused }) }
            onNodeWithText(WORD).performMouseInput { doubleClick() }
            waitForIdle()
            focused.last() shouldBe true
            listOf(Key.CtrlLeft, Key.MetaLeft).forEach { held ->
                onRoot().performKeyInput { withKeysDown(listOf(held)) { pressKey(Key.C) } }
                waitForIdle()
            }
            focused.last() shouldBe true
            copied.distinct() shouldContainExactly listOf(WORD)
            press(Key.Tab)
            onNodeWithTag(AFTER).assertIsFocused()
            focused.last() shouldBe false
        }
    }
})
