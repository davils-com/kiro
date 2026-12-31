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

package com.davils.kiro.ui.components.menubar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.PanelLeft
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FILE: String = "File"
private const val EDIT: String = "Edit"
private const val MENUS: String = "Menus"
private const val INSET: Int = 3
private val heavy: SpanStyle = SpanStyle(fontWeight = FontWeight.Black)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.isLit(label: String): Boolean {
    waitForIdle()
    val image = onNodeWithText(label).captureToImage()
    val pixels = image.toPixelMap()
    return pixels[INSET, pixels.height / 2] == Color.Red
}

@OptIn(ExperimentalTestApi::class)
class MenubarStyleTest : FunSpec({
    context("the style of a menubar") {
        test("changes the button of a collapsed one") {
            runComposeUiTest {
                var isLarge by mutableStateOf(false)
                setContent {
                    Themed(theme = reducedMotion) {
                        val plain = menubarStyle()
                        val large = plain.copy(collapsedIcon = Lucide.PanelLeft, collapsedIconSize = 48.dp)
                        Menubar(
                            options = MenubarOptions(collapse = MenubarCollapse.Always),
                            style = large.takeIf { isLarge } ?: plain,
                        ) { menu(label = FILE) {} }
                    }
                }
                val before = onNodeWithContentDescription(MENUS).getUnclippedBoundsInRoot()
                isLarge = true
                waitForIdle()
                val after = onNodeWithContentDescription(MENUS).getUnclippedBoundsInRoot()
                (after.right - after.left > before.right - before.left) shouldBe true
            }
        }

        test("marks only one menu while the keyboard is used, also under a resting mouse") {
            runComposeUiTest {
                val state = MenubarState()
                setContent {
                    Themed(theme = reducedMotion) {
                        Menubar(state = state, style = menubarStyle().copy(triggerActive = Color.Red)) {
                            menu(label = FILE) {}
                            menu(label = EDIT) {}
                        }
                    }
                }
                onNodeWithText(FILE).performMouseInput { moveTo(center) }
                isLit(FILE) shouldBe true
                state.enter() shouldBe true
                onNodeWithText(FILE).performKeyInput { pressKey(Key.DirectionRight) }
                isLit(FILE) shouldBe false
                isLit(EDIT) shouldBe true
                onNodeWithText(FILE).performMouseInput { moveBy(Offset(x = 2f, y = 0f)) }
                isLit(FILE) shouldBe true
            }
        }

        test("changes how the letters of the menus look") {
            runComposeUiTest {
                val state = MenubarState()
                setContent {
                    Themed(theme = reducedMotion) {
                        Menubar(state = state, style = menubarStyle().copy(letterStyle = heavy)) {
                            menu(label = FILE) {}
                        }
                    }
                }
                state.enter() shouldBe true
                waitForIdle()
                val node = onNodeWithText(FILE).fetchSemanticsNode()
                val label = node.config[SemanticsProperties.Text].single()
                label.spanStyles.map { range -> range.item to range.end } shouldBe listOf(heavy to 1)
            }
        }
    }
})
