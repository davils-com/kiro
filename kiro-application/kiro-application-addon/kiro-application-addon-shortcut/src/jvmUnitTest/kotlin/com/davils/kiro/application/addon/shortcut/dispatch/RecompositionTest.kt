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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.bench.press
import com.davils.kiro.application.addon.shortcut.bench.still
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.application.addon.shortcut.overview.PendingShortcut
import com.davils.kiro.application.addon.shortcut.overview.ShortcutOverview
import com.davils.kiro.application.addon.shortcut.overview.shortcutOverviewStyle
import com.davils.kiro.ui.components.kbd.kbdStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.ThemeProvider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ROUNDS: Int = 3

private const val FIXED: String = "fixed"

private val help: ShortcutAction = actionOf("help", "F1")

private val act: ShortcutAction = actionOf("editor.act", "F2", context = Editor)

@Composable
private fun Everything(keymap: Keymap, label: String, isOdd: Boolean, onAct: () -> Unit) {
    ShortcutHost(keymap = keymap, modifier = Modifier) {
        ShortcutOverview(action = help, modifier = Modifier, style = shortcutOverviewStyle())
        PendingShortcut(modifier = Modifier, style = kbdStyle(), waiting = label)
        ShortcutScope(context = Editor, modifier = Modifier, isFocusTaken = isOdd) {
            ShortcutHandler(action = act, isEnabled = isOdd, onTrigger = { onAct() })
            Text(label)
        }
        ShortcutLayer(modifier = Modifier) { Text(shortcutTextOf(help).orEmpty() + label) }
    }
}

@OptIn(ExperimentalTestApi::class)
class RecompositionTest : FunSpec({
    test("the hosts and scopes take every argument explicitly and follow what changes") {
        val round = mutableIntStateOf(1)
        bench {
            setContent {
                val tick = round.intValue
                ThemeProvider(theme = still) {
                    Column {
                        Everything(keymap = keymap, label = FIXED, isOdd = true, onAct = { log += FIXED })
                        Everything(
                            keymap = keymap,
                            label = "Round $tick",
                            isOdd = tick % 2 == 1,
                            onAct = { log += "$tick" },
                        )
                    }
                }
            }
            repeat(ROUNDS) {
                waitForIdle()
                press(Key.F2)
                round.intValue += 1
            }
            waitForIdle()
            onNodeWithText("Round ${ROUNDS + 1}").assertExists()
            log.filterNot { entry -> entry == FIXED } shouldBe listOf("1", "$ROUNDS")
        }
    }
})
