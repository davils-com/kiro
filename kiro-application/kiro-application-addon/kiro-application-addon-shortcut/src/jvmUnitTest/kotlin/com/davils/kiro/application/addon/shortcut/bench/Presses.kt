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

package com.davils.kiro.application.addon.shortcut.bench

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeysDown
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform

internal val PrimaryKey: Key = Key.MetaLeft.takeIf { KeyPlatform.current().isApple } ?: Key.CtrlLeft

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.focusedNode(): SemanticsNodeInteraction {
    val focused = onAllNodes(isFocused())
    return focused[focused.fetchSemanticsNodes().lastIndex]
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.press(key: Key, held: List<Key> = emptyList()) {
    focusedNode().performKeyInput { withKeysDown(held) { pressKey(key) } }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.primary(key: Key) {
    press(key = key, held = listOf(PrimaryKey))
}
