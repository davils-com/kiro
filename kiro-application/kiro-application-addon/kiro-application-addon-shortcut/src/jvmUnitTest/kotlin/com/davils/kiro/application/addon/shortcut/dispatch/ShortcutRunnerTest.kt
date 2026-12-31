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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.ShortcutContext
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.bench.still
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.Listing
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val INSIDE: String = "inside"
private const val PALETTE: String = "palette"

private const val LISTING: String = "listing"

private const val SORTED: String = "sorted"

private const val REMOVED: String = "removed"

private const val SAVED: String = "saved"

private val save: ShortcutAction = actionOf("save", "Primary+S")
private val print: ShortcutAction = actionOf("print")
private val remove: ShortcutAction = actionOf("editor.remove", "Delete", context = Editor)
private val sort: ShortcutAction = actionOf("listing.sort", "F3", context = Listing)

@Composable
private fun Place(context: ShortcutContext, action: ShortcutAction, tag: String, onTrigger: () -> Unit) {
    ShortcutScope(context) {
        ShortcutHandler(action) { onTrigger() }
        Button(onClick = {}, Modifier.testTag(tag)) { Text(tag) }
    }
}

@OptIn(ExperimentalTestApi::class)
class ShortcutRunnerTest : FunSpec({
    context("the runner of a window") {
        test("starts the actions of the place that had the focus, while a dialog has it") {
            var isOpen by mutableStateOf(false)
            val runners = mutableListOf<ShortcutRunner?>()
            bench({ log -> handle(save) { log += SAVED } }) {
                show {
                    ShortcutHandler(print) { log += "printed" }
                    ShortcutHandler(actionOf("off"), isEnabled = false) {}
                    Place(context = Editor, action = remove, tag = INSIDE) { log += REMOVED }
                    Place(context = Listing, action = sort, tag = LISTING) { log += SORTED }
                    if (isOpen) runners += rememberShortcutRunner()
                    Dialog(open = isOpen, onOpenChange = {}) { Button(onClick = {}) { Text(PALETTE) } }
                }
                onNodeWithTag(INSIDE).requestFocus()
                isOpen = true
                waitForIdle()

                val found = runners.last().shouldNotBeNull()
                found.actions.map { action -> action.id } shouldBe listOf("editor.remove", "save", "print")
                "$found" shouldBe "ShortcutRunner(actions=3)"
                listOf(remove, save, print, sort).map(found::run) shouldBe listOf(true, true, true, false)
                waitForIdle()
                log shouldContainExactlyInAnyOrder listOf(REMOVED, SAVED, "printed")
            }
        }

        test("follows the focus when it is asked to, and keeps the last place while something else has it") {
            val runners = mutableListOf<ShortcutRunner?>()
            bench({ log -> handle(save) { log += SAVED } }) {
                show {
                    runners += rememberShortcutRunner(isFollowing = true)
                    Place(context = Editor, action = remove, tag = INSIDE) { log += REMOVED }
                    Place(context = Listing, action = sort, tag = LISTING) { log += SORTED }
                }
                val found = runners.last().shouldNotBeNull()
                listOf(remove, sort, save).map(found::canRun) shouldBe listOf(false, false, true)
                onNodeWithTag(INSIDE).requestFocus()
                waitForIdle()
                listOf(remove, sort, save).map(found::canRun) shouldBe listOf(true, false, true)
                onNodeWithTag(LISTING).requestFocus()
                waitForIdle()
                listOf(remove, sort).map(found::run) shouldBe listOf(false, true)
                waitForIdle()
                log shouldBe listOf(SORTED)
            }
        }

        test("gives the focus back to the element that had it") {
            val runners = mutableListOf<ShortcutRunner?>()
            bench({ actions(save) }) {
                setContent {
                    ThemeProvider(theme = still) {
                        val state = rememberShortcutHostState()
                        Column {
                            ShortcutHostContent(state) {
                                runners += rememberShortcutRunner(isFollowing = true)
                                Button(onClick = {}) { Text(PALETTE) }
                            }
                            ShortcutHost(keymap = keymap, state = state) {
                                Place(context = Editor, action = remove, tag = INSIDE) { log += REMOVED }
                            }
                        }
                    }
                }
                onNodeWithTag(INSIDE).requestFocus()
                waitForIdle()
                onNodeWithText(PALETTE).requestFocus()
                waitForIdle()
                val found = runners.last().shouldNotBeNull()
                found.run(remove) shouldBe true
                runOnIdle { found.requestFocus() } shouldBe true
                onNodeWithTag(INSIDE).assertIsFocused()
                log shouldBe listOf(REMOVED)
            }
        }

        test("is not there without a host") {
            runComposeUiTest {
                val runners = mutableListOf<ShortcutRunner?>()
                setContent { ThemeProvider(theme = Theme.dark()) { runners += rememberShortcutRunner() } }
                waitForIdle()
                runners.filterNotNull().shouldBeEmpty()
            }
        }
    }
})
