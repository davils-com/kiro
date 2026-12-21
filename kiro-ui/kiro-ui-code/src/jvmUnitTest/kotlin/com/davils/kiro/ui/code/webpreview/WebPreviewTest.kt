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

package com.davils.kiro.ui.code.webpreview

import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.console.ConsoleLevel
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.disclosure.DisclosureState
import com.davils.kiro.ui.code.fixture.TAG
import com.davils.kiro.ui.code.fixture.Themed
import com.davils.kiro.ui.code.fixture.themeOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HOME: String = "https://example.com"
private const val DOCS: String = "https://example.com/docs"
private const val ADDRESS: String = "Address"
private const val BACK: String = "Back"
private const val FORWARD: String = "Forward"
private const val CONSOLE: String = "Console"
private const val BLANK: String = "No page loaded"
private const val MISSING: String = "image missing"

@OptIn(ExperimentalTestApi::class)
class WebPreviewTest : FunSpec({
    val light = Theme.light()
    val styles = WebPreviewStyles.Default

    context("styles") {
        test("derive the frame, the toolbar and the content from the tokens of the theme") {
            val style = styles.resolve(light)

            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.container shouldBe light.colors.surface.sunken
            style.contentContainer shouldBe light.colors.surface.canvas
            style.contentHeight shouldBe light.spacing(steps = 72f)
            style.toolbarGap shouldBe light.spacing(steps = 1f)
            style.separator.color shouldBe light.colors.stroke.hairline
            style.blankStyle.fontSize shouldBe light.typography.scale.sm.fontSize
        }

        test("write their texts in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(themeOf("de"))

            english.blankLabel shouldBe BLANK
            english.console.label shouldBe CONSOLE
            german.backLabel shouldBe "Zurück"
            german.reloadLabel shouldBe "Neu laden"
            german.addressLabel shouldBe "Adresse"
        }
    }

    context("web preview") {
        test("shows that no page is loaded, then the address typed into its field") {
            val state = WebPreviewState()

            runComposeUiTest {
                setContent { Themed { WebPreview(state = state) } }

                onNodeWithText(BLANK).assertExists()
                onNodeWithContentDescription(BACK).assertIsNotEnabled()
                onNodeWithContentDescription(ADDRESS).performTextReplacement(HOME)
                onNodeWithContentDescription(ADDRESS).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                onNodeWithText(BLANK).assertDoesNotExist()
            }

            state.url shouldBe HOME
        }

        test("goes back, forward and reloads through its buttons") {
            val state = WebPreviewState(initialUrl = HOME)
            val loads = mutableListOf<String>()

            runComposeUiTest {
                setContent {
                    Themed {
                        WebPreview(state = state) { url ->
                            remember(url) { loads.add(url) }
                            Text(text = "page $url")
                        }
                    }
                }

                state.navigate(DOCS)
                waitForIdle()
                onNodeWithText("page $DOCS").assertExists()
                onNodeWithContentDescription(FORWARD).assertIsNotEnabled()
                onNodeWithContentDescription(BACK).performClick()
                waitForIdle()
                onNodeWithText("page $HOME").assertExists()
                onNodeWithContentDescription(FORWARD).assertIsEnabled()
                onNodeWithContentDescription(FORWARD).performClick()
                onNodeWithContentDescription("Reload").performClick()
                waitForIdle()
            }

            loads shouldBe listOf(HOME, DOCS, HOME, DOCS, DOCS)
        }

        test("shows its console only with messages and hides them at its row") {
            val console = DisclosureState(isInitiallyExpanded = true)
            val lines = listOf(
                ConsoleLine(text = "ready"),
                ConsoleLine(text = MISSING, level = ConsoleLevel.Error),
            )

            runComposeUiTest {
                setContent {
                    Themed {
                        WebPreview(state = WebPreviewState(initialUrl = HOME), console = lines, consoleState = console)
                    }
                }

                onNodeWithText("2").assertExists()
                onNodeWithText(MISSING).assertExists()
                onNodeWithText(CONSOLE).performClick()
                waitForIdle()
                onNodeWithText(MISSING).assertDoesNotExist()
            }

            console.isExpanded shouldBe false
        }

        test("shows a changed style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = webPreviewStyle().copy(
                            shape = RectangleShape,
                            contentContainer = Color.Red,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            blankLabel = "Empty",
                        )
                        WebPreview(state = WebPreviewState(), modifier = Modifier.testTag(TAG), style = changed)
                    }
                }

                onNodeWithText("Empty").assertExists()
                onNodeWithContentDescription(CONSOLE).assertDoesNotExist()
            }
        }
    }
})
