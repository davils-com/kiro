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

package com.davils.kiro.application.addon.shortcut.dispatch

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.bench.Bench
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.bench.press
import com.davils.kiro.application.addon.shortcut.bench.primary
import com.davils.kiro.application.addon.shortcut.bench.still
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.ThemeProvider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val BAR: String = "bar"
private const val BUTTON: String = "button"
private const val SAVED: String = "saved"
private const val ALL: String = "all"

private val save: ShortcutAction = actionOf("save", "Primary+S")
private val all: ShortcutAction = actionOf("all", "Primary+K S")

@OptIn(ExperimentalTestApi::class)
private fun Bench.besideHost(isShown: () -> Boolean = { true }) {
    setContent {
        ThemeProvider(theme = still) {
            val state = rememberShortcutHostState()
            Column {
                Row(modifier = Modifier.shortcutKeys(state)) { Button(onClick = { log += BUTTON }) { Text(BAR) } }
                if (isShown()) {
                    ShortcutHost(keymap = keymap, state = state) {
                        ShortcutHandler(save) { log += SAVED }
                        ShortcutHandler(all) { log += ALL }
                    }
                }
            }
        }
    }
    onNodeWithText(BAR).requestFocus()
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class ShortcutHostStateTest : FunSpec({
    context("an element beside the host") {
        test("starts the actions of the window, and keeps the keys it uses itself") {
            bench({ actions(save, all) }) {
                besideHost()
                primary(Key.S)
                log shouldBe listOf(SAVED)
                primary(Key.K)
                press(Key.S)
                log shouldBe listOf(SAVED, ALL)
                press(Key.Enter)
                log shouldBe listOf(SAVED, ALL, BUTTON)
            }
        }

        test("starts nothing once the host is gone") {
            var isShown by mutableStateOf(true)
            bench({ actions(save, all) }) {
                besideHost { isShown }
                isShown = false
                waitForIdle()
                primary(Key.S)
                log.shouldBeEmpty()
            }
        }
    }
})
