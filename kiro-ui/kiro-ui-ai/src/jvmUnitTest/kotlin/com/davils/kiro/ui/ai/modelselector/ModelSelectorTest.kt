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

package com.davils.kiro.ui.ai.modelselector

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.conversationThemeIn
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dialog.DialogStyles
import com.davils.kiro.ui.components.input.InputStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.testing.AnnouncerMock
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ATLAS: String = "Atlas"
private const val COBALT: String = "Cobalt"
private const val BREEZE: String = "Breeze"
private const val LARGE: String = "Large"
private const val SMALL: String = "Small"
private const val LONG: String = "Long, careful answers"
private const val TITLE: String = "Choose a model"

private val models: List<ModelOption> = listOf(
    ModelOption(id = "atlas", label = ATLAS, group = LARGE, description = LONG),
    ModelOption(id = "cobalt", label = COBALT, group = LARGE, keywords = listOf("reasoning")),
    ModelOption(id = "breeze", label = BREEZE, group = SMALL),
)

@Composable
private fun Selector(onSelect: (ModelOption) -> Unit, onOpenChange: (Boolean) -> Unit = {}, selected: String? = null) {
    ModelSelector(
        open = true,
        onOpenChange = onOpenChange,
        models = models,
        selected = selected,
        onSelect = onSelect,
        logo = { model -> Text("logo ${model.id}") },
    )
}

@OptIn(ExperimentalTestApi::class)
class ModelSelectorTest : FunSpec({
    context("styles") {
        test("take the dialog, the search field and the sizes of the theme") {
            val theme = Theme.light()
            val style = ModelSelectorStyles.Default.resolve(theme)

            style.dialog shouldBe DialogStyles.Default.resolve(theme)
            style.search shouldBe InputStyles.Input.resolve(theme)
            style.rowHeight shouldBe theme.sizes.lg.height
            style.rowPadding shouldBe theme.sizes.sm.padding
            style.rowHighlight shouldBe theme.colors.fill.hover
            style.iconSize shouldBe theme.sizes.sm.icon
            style.logoSize shouldBe theme.sizes.md.icon
            style.checkIcon shouldBe Lucide.Check
            style.triggerIcon shouldBe Lucide.ChevronDown
            style.trigger shouldBe ButtonStyles.Default.resolve(theme, ButtonVariant.Ghost, ButtonSize.Sm)
        }

        test("speak English without a language and German in German") {
            val english = ModelSelectorStyles.Default.resolve(Theme.light())
            val german = ModelSelectorStyles.Default.resolve(conversationThemeIn("de"))

            english.title shouldBe TITLE
            english.placeholder shouldBe "Search models"
            english.emptyText shouldBe "No model matches the search."
            english.results(2) shouldBe "Models found: 2"
            german.title shouldBe "Modell auswählen"
            german.results(2) shouldBe "Gefundene Modelle: 2"
        }
    }

    context("dialog") {
        test("lists the models under their groups with descriptions and logos and marks the chosen one") {
            runComposeUiTest {
                setContent { Themed { Selector(onSelect = {}, selected = "cobalt") } }

                onNodeWithText(TITLE).assertExists()
                onNodeWithText(LARGE).assertExists()
                onNodeWithText(SMALL).assertExists()
                onNodeWithText(LONG).assertExists()
                onNodeWithText("logo breeze").assertExists()
                onNode(isSelectable() and hasText(COBALT), useUnmergedTree = false).assertIsSelected()
            }
        }

        test("filters by keyword and says so when nothing matches") {
            runComposeUiTest {
                setContent { Themed { Selector(onSelect = {}) } }

                val field = onNode(hasSetTextAction())
                field.performTextInput("reason")
                waitForIdle()
                onNodeWithText(COBALT).assertExists()
                onNodeWithText(ATLAS).assertDoesNotExist()
                onNodeWithText(SMALL).assertDoesNotExist()
                field.performTextInput("zzz")
                waitForIdle()
                onNodeWithText("No model matches the search.").assertExists()
            }
        }

        test("moves the highlight with the arrow keys, says it, and picks it with enter") {
            val announcer = AnnouncerMock()
            val closed = mutableStateOf(false)
            val picked = runRecordingComposeUiTest<ModelOption?>(initial = null) { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides announcer) {
                            Selector(onSelect = record, onOpenChange = { isOpen -> closed.value = !isOpen })
                        }
                    }
                }

                val field = onNode(hasSetTextAction())
                field.performKeyInput { pressKey(Key.DirectionUp) }
                field.performKeyInput { pressKey(Key.DirectionDown) }
                field.performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            picked shouldBe models[1]
            closed.value shouldBe true
            val spoken = announcer.announcements.filter { (_, urgency) -> urgency == Urgency.Assertive }
            spoken.map { (text, _) -> text } shouldBe listOf(BREEZE, ATLAS, COBALT)
        }

        test("picks a model that is clicked and ignores enter when nothing matches") {
            val picked = runRecordingComposeUiTest<ModelOption?>(initial = null) { record ->
                setContent { Themed { Selector(onSelect = record) } }

                val field = onNode(hasSetTextAction())
                field.performTextInput("zzz")
                field.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                field.performKeyInput { pressKey(Key.Backspace) }
                field.performKeyInput { pressKey(Key.Backspace) }
                field.performKeyInput { pressKey(Key.Backspace) }
                waitForIdle()
                onNodeWithText(BREEZE).performClick()
                waitForIdle()
            }

            picked shouldBe models[2]
        }
    }

    context("trigger") {
        test("shows the chosen model or the title and opens the selector") {
            val opened = mutableStateOf(0)
            runComposeUiTest {
                val chosen = mutableStateOf<ModelOption?>(null)
                setContent {
                    Themed { ModelSelectorTrigger(onClick = { opened.value += 1 }, selected = chosen.value) }
                }

                onNodeWithText(TITLE).performClick()
                chosen.value = models.first()
                waitForIdle()
                onNodeWithText(ATLAS).performClick()
            }

            opened.value shouldBe 2
        }
    }
})
