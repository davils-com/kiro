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

package com.davils.kiro.ui.components.hint

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.kbd.KbdStyles
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.TooltipStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Urgency
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val TEXT: String = "Save changes"
private const val SAVE: String = "Save"
private const val CTRL: String = "Ctrl"
private const val LETTER: String = "S"
private const val SPOKEN: String = "Save changes, shortcut Ctrl S"
private const val FAR: Float = 400f

private val shortcut: List<String> = listOf(CTRL, LETTER)

@OptIn(ExperimentalTestApi::class)
class HintTest : FunSpec({
    context("styles") {
        test("take the tooltip of the theme with a gap of two steps and keys in the colors of the bubble") {
            val light = Theme.light()
            val style = HintStyles.Default.resolve(light)
            val tooltip = TooltipStyles.Default.resolve(light)
            val keys = KbdStyles.Default.resolve(light)

            style.bubble shouldBe tooltip.copy(gap = 8.dp)
            style.keys.container shouldBe light.colors.surface.canvas
            style.keys.content shouldBe light.colors.content.strong
            style.keys.height shouldBe keys.height
        }

        test("describe the trigger in English without a language, with the keys only when there are some") {
            val style = HintStyles.Default.resolve(Theme.light())

            style.description(TEXT, shortcut) shouldBe SPOKEN
            style.description(TEXT, emptyList()) shouldBe TEXT
        }

        test("are equal for equal themes") {
            HintStyles.Default.resolve(Theme.light()) shouldBe HintStyles.Default.resolve(Theme.light())
        }
    }

    context("hint") {
        test("shows its text and its keys while the pointer is over the trigger") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Box(modifier = Modifier.padding(80.dp)) {
                            Hint(text = TEXT, modifier = Modifier.testTag(TAG), keys = shortcut) { Text(SAVE) }
                        }
                    }
                }

                onNodeWithText(TEXT).assertDoesNotExist()
                onNodeWithTag(TAG).performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText(TEXT).assertExists()
                onNodeWithText(CTRL).assertExists()
                onNodeWithText(LETTER).assertExists()
                onNodeWithTag(TAG).performMouseInput { moveTo(Offset(x = -FAR, y = -FAR)) }
                waitForIdle()
                onNodeWithText(TEXT).assertDoesNotExist()
            }
        }

        test("shows while the keyboard is on the trigger, hides on escape and describes the trigger") {
            announcing(
                content = {
                    Box(modifier = Modifier.padding(80.dp)) {
                        Hint(text = TEXT, keys = shortcut) { Button(onClick = {}) { Text(SAVE) } }
                    }
                },
            ) { announcer ->
                onNodeWithText(SAVE).requestFocus()
                waitForIdle()
                onNodeWithText(TEXT).assertExists()
                announcer.announcements shouldContain (SPOKEN to Urgency.Polite)
                onNodeWithText(SAVE).performKeyInput { pressKey(Key.Escape) }
                waitForIdle()
                onNodeWithText(TEXT).assertDoesNotExist()
            }
        }

        test("shows a changed style: the color of the bubble and the spoken text") {
            announcing(
                content = {
                    val style = hintStyle()
                    val changed = style.copy(
                        bubble = style.bubble.copy(container = Color.Red),
                        description = { text, _ -> "About: $text" },
                    )
                    Box(modifier = Modifier.padding(80.dp)) {
                        Hint(text = TEXT, style = changed) { Button(onClick = {}) { Text(SAVE) } }
                    }
                },
            ) { announcer ->
                onNodeWithText(SAVE).requestFocus()
                waitForIdle()
                val bubble = onNodeWithText(TEXT)
                val pixels = bubble.captureToImage().toPixelMap()

                pixels[0, 0] shouldBe Color.Red
                announcer.announcements shouldContain ("About: $TEXT" to Urgency.Polite)
            }
        }

        test("takes another shortcut in its slot") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Box(modifier = Modifier.padding(80.dp)) {
                            Hint(
                                text = TEXT,
                                modifier = Modifier.testTag(TAG),
                                keys = shortcut,
                                shortcut = { Text("or press F2") },
                            ) { Text(SAVE) }
                        }
                    }
                }

                onNodeWithTag(TAG).performMouseInput { moveTo(center) }
                waitForIdle()
                onNodeWithText("or press F2").assertExists()
                onNodeWithText(CTRL).assertDoesNotExist()
            }
        }

        test("shows no keys without a shortcut") {
            runComposeUiTest {
                setContent {
                    Themed { HintShortcut(keys = emptyList(), modifier = Modifier.testTag(TAG)) }
                }

                onNodeWithTag(TAG).assertDoesNotExist()
            }
        }
    }
})
