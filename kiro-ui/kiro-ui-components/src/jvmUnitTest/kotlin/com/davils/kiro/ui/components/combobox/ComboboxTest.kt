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

package com.davils.kiro.ui.components.combobox

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.select.SelectSize
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.ChevronsUpDown
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val REMIX: String = "Remix"
private const val ASTRO: String = "Astro"
private const val NUXT: String = "Nuxt.js"
private const val NOTHING: String = "Nothing"
private const val PLACEHOLDER: String = "Select framework..."
private const val CHECK_NEAR: Float = 8f
private const val CHECK_FAR: Float = 24f
private const val CLEAR_NEAR: Float = 30f
private const val CLEAR_FAR: Float = 50f

private const val MANY: Int = 40

private val frameworks = listOf("Next.js", "SvelteKit", NUXT, REMIX, ASTRO)

private fun hasInk(pixels: PixelMap, from: Float, to: Float): Boolean {
    val background = pixels[pixels.width - 1, pixels.height / 2]
    val rows = pixels.height / 4..pixels.height * 3 / 4
    val columns = from.toInt()..to.toInt()
    return rows.any { row -> columns.any { column -> pixels[pixels.width - column, row] != background } }
}

@OptIn(ExperimentalTestApi::class)
class ComboboxTest : FunSpec({
    context("styles") {
        test("open a step and a half below a select-like trigger with an up and down chevron") {
            val light = Theme.light()
            val style = ComboboxStyles.Default.resolve(theme = light, size = SelectSize.Default)

            style.sideOffset shouldBe light.spacing(steps = 1.5f)
            style.triggerIcon shouldBe Lucide.ChevronsUpDown
            style.minWidth shouldBe light.spacing(steps = 50f)
            style.listMaxHeight shouldBe light.spacing(steps = 60f)
            style.menu.gap shouldBe light.spacing(steps = 2f)
        }
    }

    context("combobox") {
        test("searches inside the popup and picks with the keyboard") {
            var selected by mutableStateOf<String?>(null)

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = frameworks,
                            selected = selected,
                            onSelectedChange = { selected = it },
                            label = { framework -> framework },
                            options = ComboboxOptions(placeholder = PLACEHOLDER),
                        )
                    }
                }

                onNodeWithText(PLACEHOLDER).performClick()
                waitForIdle()
                val search = onNode(hasSetTextAction() and isFocused())
                search.performTextInput("js")
                waitForIdle()
                onNodeWithText(REMIX).assertDoesNotExist()
                search.performKeyInput { pressKey(Key.DirectionDown) }
                search.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                onNode(hasSetTextAction()).assertDoesNotExist()
            }

            selected shouldBe NUXT
        }

        test("draws the check of the selected option at the end of the row") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = frameworks,
                            selected = REMIX,
                            onSelectedChange = {},
                            label = { framework -> framework },
                            options = ComboboxOptions(placeholder = PLACEHOLDER),
                        )
                    }
                }

                val trigger = onAllNodesWithText(REMIX).onFirst()
                trigger.performClick()
                waitForIdle()
                val image = onNode(isSelectable() and hasText(REMIX)).captureToImage()
                val option = image.toPixelMap()
                val scale = density.density

                hasInk(option, from = CHECK_NEAR * scale, to = CHECK_FAR * scale) shouldBe true
                hasInk(option, from = CLEAR_NEAR * scale, to = CLEAR_FAR * scale) shouldBe false
            }
        }

        test("ranks prefix matches before matches inside a word") {
            var selected by mutableStateOf<String?>(null)

            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = listOf("Hostname", "Host"),
                            selected = selected,
                            onSelectedChange = { selected = it },
                            label = { item -> item },
                            options = ComboboxOptions(placeholder = PLACEHOLDER),
                        )
                    }
                }

                onNodeWithText(PLACEHOLDER).performClick()
                waitForIdle()
                val search = onNode(hasSetTextAction() and isFocused())
                search.performTextInput("host")
                waitForIdle()
                search.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            selected shouldBe "Host"
        }

        test("shows a message without matches and opens from the keyboard") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = frameworks,
                            selected = ASTRO,
                            onSelectedChange = {},
                            label = { framework -> framework },
                            options = ComboboxOptions(emptyText = NOTHING),
                        )
                    }
                }

                val trigger = onNodeWithText(ASTRO)
                trigger.requestFocus()
                trigger.performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                onNodeWithText(REMIX).assertExists()
                val search = onNode(hasSetTextAction() and isFocused())
                search.performTextInput("zz")
                waitForIdle()
                onNodeWithText(NOTHING).assertExists()
                search.performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onNodeWithText(NOTHING).assertDoesNotExist()
            }
        }
    }

    context("options") {
        test("keep the highlight on its option when others arrive") {
            var items by mutableStateOf(listOf(REMIX, ASTRO))
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = items,
                            selected = null,
                            onSelectedChange = log,
                            label = { framework -> framework },
                            options = ComboboxOptions(placeholder = PLACEHOLDER),
                        )
                    }
                }

                onNodeWithText(PLACEHOLDER).performClick()
                waitForIdle()
                onNode(hasSetTextAction()).performKeyInput { pressKey(Key.DirectionDown) }
                items = listOf(NUXT, REMIX, ASTRO)
                waitForIdle()
                onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            chosen shouldBe listOf(ASTRO)
        }
    }

    context("long lists") {
        test("open below a narrow trigger with a scrollbar beside the options") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        Combobox(
                            items = List(MANY) { number -> "Option $number" },
                            selected = null,
                            onSelectedChange = {},
                            label = { option -> option },
                            modifier = Modifier.width(240.dp),
                            options = ComboboxOptions(placeholder = PLACEHOLDER),
                        )
                    }
                }

                onNodeWithText(PLACEHOLDER).performClick()
                waitForIdle()
                onNodeWithText("Option 0").assertIsDisplayed()
                onNodeWithText("Option ${MANY - 1}").assertIsNotDisplayed()
            }
        }
    }

    context("states and width") {
        test("does not open while it is disabled, takes the small size and fills a given width") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Combobox(
                            items = frameworks,
                            selected = null,
                            onSelectedChange = {},
                            label = { name -> name },
                            modifier = Modifier.testTag(TAG).width(400.dp),
                            options = ComboboxOptions(placeholder = PLACEHOLDER, isInvalid = true),
                            enabled = false,
                            style = comboboxStyle(SelectSize.Sm),
                        )
                    }
                }

                val trigger = onNodeWithText(PLACEHOLDER)
                trigger.assertWidthIsEqualTo(400.dp)
                val small = Theme.light().sizes.sm
                trigger.assertHeightIsEqualTo(small.height)
                trigger.assertIsNotEnabled()
                trigger.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
                trigger.performClick()
                waitForIdle()
                onNodeWithText(NUXT).assertDoesNotExist()
            }
        }
    }
})
