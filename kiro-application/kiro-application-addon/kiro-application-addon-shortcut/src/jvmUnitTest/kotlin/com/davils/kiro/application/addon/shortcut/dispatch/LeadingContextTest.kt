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

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.bench.press
import com.davils.kiro.application.addon.shortcut.bench.primary
import com.davils.kiro.application.addon.shortcut.fixture.Console
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val INSIDE: String = "inside"

private const val COPY: String = "copy"

private const val LEAP: String = "leap"

private const val COPY_KEYS: String = "Primary+C"

private val copy: ShortcutAction = actionOf("console.copy", COPY_KEYS, context = Console)

private val leap: ShortcutAction = actionOf("console.leap", "Primary+J L", context = Console)

private val save: ShortcutAction = actionOf("save", "Primary+S")

private val letters: List<Key> = listOf(Key.C, Key.J, Key.L, Key.S)

@Composable
private fun Greedy(taken: MutableList<Key>) {
    val keys = Modifier.onKeyEvent { event -> event.type == KeyEventType.KeyDown && taken.add(event.key) }
    val size = keys.testTag(INSIDE).size(10.dp)
    Box(modifier = size.focusable())
}

@OptIn(ExperimentalTestApi::class)
class LeadingContextTest : FunSpec({
    test("its shortcuts start before an element that takes every key, which gets the others") {
        val taken = mutableListOf<Key>()
        bench({ log -> handle(save) { log += "save" } }) {
            show {
                ShortcutScope(Console) {
                    ShortcutHandler(copy) { log += COPY }
                    ShortcutHandler(leap) { log += LEAP }
                    Greedy(taken)
                }
            }
            onNodeWithTag(INSIDE).requestFocus()
            primary(Key.C)
            primary(Key.J)
            press(Key.L)
            primary(Key.S)
            log shouldBe listOf(COPY, LEAP)
            taken.filter { key -> key in letters } shouldBe listOf(Key.S)
        }
    }

    test("the element gets the keys while nothing handles them or they are claimed") {
        val taken = mutableListOf<Key>()
        var isClaimed by mutableStateOf(false)
        bench {
            show {
                val claims = LocalKeyClaims.current
                val isHandled = isClaimed
                ShortcutScope(Console) {
                    ShortcutHandler(copy, isEnabled = isHandled) { log += COPY }
                    Greedy(taken)
                }
                SideEffect { if (isHandled) claims?.claim(owner = Console, bindings = setOf(keys(COPY_KEYS))) }
            }
            onNodeWithTag(INSIDE).requestFocus()
            primary(Key.C)
            isClaimed = true
            waitForIdle()
            primary(Key.C)
            log.shouldBeEmpty()
            taken.count { key -> key == Key.C } shouldBe 2
        }
    }
})
