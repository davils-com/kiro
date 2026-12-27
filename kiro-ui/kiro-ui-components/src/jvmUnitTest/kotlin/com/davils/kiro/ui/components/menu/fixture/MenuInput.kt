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

package com.davils.kiro.ui.components.menu.fixture

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.performMouseInput

private const val SETTLE: Long = 1_000L
private const val REPEAT: Long = 34L

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.settle() {
    mainClock.advanceTimeBy(SETTLE)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
internal fun ComposeUiTest.send(key: Key, type: KeyEventType, codePoint: Int = 0) {
    val focused = onAllNodes(isFocused())
    if (focused.fetchSemanticsNodes().isEmpty()) return
    focused.onLast().performKeyPress(KeyEvent(key = key, type = type, codePoint = codePoint))
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.press(key: Key, times: Int = 1) {
    repeat(times) {
        send(key = key, type = KeyEventType.KeyDown)
        send(key = key, type = KeyEventType.KeyUp)
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.hold(key: Key, repeats: Int, codePoint: Int = 0) {
    repeat(repeats) {
        send(key = key, type = KeyEventType.KeyDown, codePoint = codePoint)
        mainClock.advanceTimeBy(REPEAT)
        waitForIdle()
    }
    send(key = key, type = KeyEventType.KeyUp)
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pointAt(text: String) {
    onNodeWithText(text).performMouseInput { moveTo(center) }
    settle()
}
