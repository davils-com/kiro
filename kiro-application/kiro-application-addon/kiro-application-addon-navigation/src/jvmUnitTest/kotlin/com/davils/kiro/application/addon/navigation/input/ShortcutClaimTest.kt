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

package com.davils.kiro.application.addon.navigation.input

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.EditorRoute
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.HomeRoute
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.PickerRoute
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.PrimaryKey
import com.davils.kiro.application.addon.navigation.bench.Secondary
import com.davils.kiro.application.addon.navigation.bench.ServerShortcut
import com.davils.kiro.application.addon.navigation.bench.TAG
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.menuNavigation
import com.davils.kiro.application.addon.navigation.input.internal.acceleratedOf
import com.davils.kiro.application.addon.navigation.input.internal.acceleratorTextOf
import com.davils.kiro.application.addon.shortcut.dispatch.LocalKeyClaims
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.sequence
import com.davils.kiro.application.addon.shortcut.key.shortcut
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.awt.event.KeyEvent

private val EditorShortcut: Shortcut = shortcut("F13")

@Composable
private fun Claim(bindings: Set<KeySequence>) {
    val claimed = LocalKeyClaims.current
    val owner = remember { Any() }
    DisposableEffect(claimed) {
        claimed?.claim(owner = owner, bindings = bindings)
        onDispose { claimed?.release(owner) }
    }
}

@OptIn(ExperimentalTestApi::class)
class ShortcutClaimTest : FunSpec({
    context("the shortcuts the menu bar of macOS carries out") {
        test("are the letters, digits, arrows, comma and period with a modifier, in the text it parses") {
            acceleratorTextOf(sequence(ServerShortcut)) shouldBe "\u21E7\u2318S"
            acceleratorTextOf(sequence(shortcut("Comma", KeyModifier.Primary))) shouldBe "\u2318,"
            acceleratorTextOf(sequence(shortcut("Period", KeyModifier.Alt))) shouldBe "\u2325."
            acceleratorTextOf(sequence(shortcut("Left", KeyModifier.Control))) shouldBe "\u2303Left"
            acceleratorTextOf(sequence(ServerShortcut, ServerShortcut)) shouldBe null
            acceleratorTextOf(sequence(shortcut("S"))) shouldBe null
            acceleratorTextOf(sequence(shortcut("F5", KeyModifier.Primary))) shouldBe null
            acceleratorTextOf(sequence(shortcut("Enter", KeyModifier.Primary))) shouldBe null
        }

        test("are collected from every depth of a menu") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                val found = acceleratedOf(nodes = menu.nodes.value, runner = null) { action ->
                    action.defaultsOn().firstOrNull()
                }
                found shouldBe setOf(sequence(shortcut("P", KeyModifier.Alt)), sequence(ServerShortcut))
            }
        }

        test("are left to the menu bar by the navigation input, which runs the others once") {
            benchUiTest(navigation = menuNavigation) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages, menus = listOf(menu)) {
                            Claim(bindings = setOf(sequence(ServerShortcut)))
                            Box(modifier = Modifier.fillMaxSize().testTag(TAG))
                        }
                    }
                }
                waitForIdle()
                onNodeWithTag(TAG).performKeyInput {
                    withKeyDown(PrimaryKey) { withKeyDown(Key.ShiftLeft) { pressKey(Key.S) } }
                }
                waitForIdle()
                bench.routes() shouldBe listOf(HomeRoute)
                onNodeWithTag(TAG).performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.P) } }
                waitUntil(timeoutMillis = WAIT) { bench.routes() == listOf(HomeRoute, PickerRoute) }
            }
        }
    }

    context("the function keys from F13 to F24") {
        test("are bound on the desktop") {
            val extended: NavigationBuilder.() -> Unit = {
                windows(MainWindow)
                destinations(Home, Editor)
                menu(Secondary) { item(Editor, label = "Edit", shortcut = EditorShortcut) }
            }
            benchUiTest(navigation = extended) { bench ->
                val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Secondary))
                setContent {
                    Themed {
                        NavigationInput(pages = bench.pages, menus = listOf(menu)) {
                            Box(modifier = Modifier.fillMaxSize().testTag(TAG))
                        }
                    }
                }
                waitForIdle()
                onNodeWithTag(TAG).performKeyInput { pressKey(Key(KeyEvent.VK_F13)) }
                waitUntil(timeoutMillis = WAIT) { bench.routes().last() == EditorRoute }
            }
        }
    }
})
