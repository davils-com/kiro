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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.shortcut.overview

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasRequestFocusAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutContext
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.bench.press
import com.davils.kiro.application.addon.shortcut.bench.still
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutScope
import com.davils.kiro.application.addon.shortcut.dispatch.shortcutTextOf
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.Listing
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.translation.FormatsProvider
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val INSIDE: String = "inside"
private const val TITLE: String = "Keyboard shortcuts"

private fun formatsOf(tag: String): Formats = Formats(
    language = Language(
        tag = LanguageTag.of(tag),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = ""),
        regions = emptyMap(),
    ),
    isDraftAllowed = true,
)

private val help: ShortcutAction = actionOf("help", "F1")

private val save: ShortcutAction = actionOf("save", "Primary+S")

private val remove: ShortcutAction = actionOf("editor.remove", "Delete", context = Editor)

private val open: ShortcutAction = actionOf("listing.open", "Enter", context = Listing)

private val idle: ShortcutAction = actionOf("idle", "F9")

class ShortcutOverviewTest : FunSpec({
    test("shows what works where the focus was, and nothing else") {
        bench({ _ ->
            actions(idle)
            handle(save) {}
        }) {
            show {
                ShortcutOverview(help)
                ShortcutScope(Editor) {
                    ShortcutHandler(remove) {}
                    Button(onClick = {}, Modifier.testTag(INSIDE)) { Text("Button") }
                }
                ShortcutScope(Listing) { ShortcutHandler(open) {} }
            }
            onNodeWithTag(INSIDE).requestFocus()
            press(Key.F1)
            onNodeWithText(TITLE).assertExists()
            onNodeWithText("Everywhere").assertExists()
            onNodeWithText(Editor.title.text(Language.Root)).assertExists()
            onNodeWithText(Listing.title.text(Language.Root)).assertDoesNotExist()
            onNodeWithText(remove.title.text(Language.Root), substring = true).assertExists()
            onNodeWithText(save.title.text(Language.Root), substring = true).assertExists()
            onNodeWithText(idle.title.text(Language.Root), substring = true).assertDoesNotExist()
            onNode(hasSetTextAction()).assertIsFocused()
            onNode(hasSetTextAction()).performTextInput("remove")
            waitForIdle()
            onNodeWithText(save.title.text(Language.Root), substring = true).assertDoesNotExist()
            onNode(hasSetTextAction()).performTextInput("xyz")
            waitForIdle()
            onNodeWithText("No shortcut found.").assertExists()
            press(Key.Escape)
            onNodeWithText(TITLE).assertDoesNotExist()
            onNodeWithTag(INSIDE).assertIsFocused()
        }
    }

    test("shows the look and the texts of its style") {
        bench {
            show {
                val style = shortcutOverviewStyle().copy(
                    title = "Tasten",
                    globalTitle = "Überall",
                    placeholder = "Suche",
                    maxHeight = 100.dp,
                )
                ShortcutOverview(action = help, style = style)
            }
            press(Key.F1)
            onNodeWithText("Tasten").assertExists()
            onNodeWithText("Überall").assertExists()
        }
    }

    test("the keyboard scrolls what does not fit") {
        bench({ _ -> handle(save) {} }) {
            show { ShortcutOverview(action = help, style = shortcutOverviewStyle().copy(maxHeight = 20.dp)) }
            press(Key.F1)
            val title = onNodeWithText("Everywhere")
            val before = title.fetchSemanticsNode().positionInRoot.y
            press(Key.Tab)
            onNode(hasContentDescription(TITLE) and hasRequestFocusAction()).assertIsFocused()
            press(Key.MoveEnd)
            title.fetchSemanticsNode().positionInRoot.y shouldBeLessThan before
        }
    }

    test("speaks the language of the application") {
        val formats = mutableStateOf(formatsOf("de"))
        val told = Message.translated(id = "told", arguments = emptyList()) { spoken -> "Told in ${spoken.language}" }
        val reading = shortcutContext(id = "reading", title = told)
        val turn = shortcutAction(id = "reading.turn", title = told, context = reading) { binding(shortcut("F8")) }
        bench {
            show {
                FormatsProvider(formats = formats.value) {
                    ThemeProvider(theme = still) {
                        ShortcutOverview(help)
                        ShortcutScope(reading) {
                            ShortcutHandler(turn) {}
                            Button(onClick = {}, Modifier.testTag(INSIDE)) { Text("Button") }
                        }
                    }
                }
            }
            onNodeWithTag(INSIDE).requestFocus()
            press(Key.F1)
            onNodeWithText("Tastenkürzel").assertExists()
            onAllNodesWithText("Told in de").assertCountEquals(2)
            formats.value = formatsOf("fr")
            waitForIdle()
            onNodeWithText("Raccourcis clavier").assertExists()
            onAllNodesWithText("Told in fr").assertCountEquals(2)
        }
    }

    test("is opened and closed by its caller and follows what it is given") {
        var isOpen by mutableStateOf(true)
        var title by mutableStateOf("One")
        bench({ _ -> handle(save) {} }) {
            show {
                ShortcutOverview(
                    open = isOpen,
                    onOpenChange = { open -> isOpen = open },
                    style = shortcutOverviewStyle().copy(title = title),
                )
            }
            onNodeWithText("One").assertExists()
            title = "Two"
            waitForIdle()
            onNodeWithText("Two").assertExists()
            press(Key.Escape)
            isOpen shouldBe false
            onNodeWithText("Two").assertDoesNotExist()
        }
    }

    test("a tooltip follows the binding of an action") {
        bench({ _ -> handle(save) {} }) {
            show { Column { Text(shortcutTextOf(save).orEmpty(), Modifier.testTag("text")) } }
            onNodeWithText(shortcutText(shortcut("S", KeyModifier.Primary))).assertExists()
            val registration = keymap.register(listOf(actionOf("other", "Primary+S")))
            waitForIdle()
            onNodeWithText(shortcutText(shortcut("S", KeyModifier.Primary))).assertDoesNotExist()
            runOnIdle { registration.close() }
        }
    }

    test("the style compares and shows every value") {
        val style = defaultShortcutOverviewStyle(still)
        style.copy() shouldBe style
        style.copy().hashCode() shouldBe style.hashCode()
        style.copy(rowStyle = TextStyle(), gap = 1.dp) shouldNotBe style
        "$style".contains("title=Keyboard shortcuts") shouldBe true
    }
})
