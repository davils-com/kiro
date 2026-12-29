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

package com.davils.kiro.ui.components.radiogroup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Sun
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val LIGHT: String = "Light"
private const val DARK: String = "Dark"
private const val PICTURE: String = "picture"

@OptIn(ExperimentalTestApi::class)
class RadioGroupCardTest : FunSpec({
    context("a card") {
        test("is selected with a click anywhere on it and with the arrow keys, and named by its title") {
            var selected by mutableStateOf<String?>(null)
            runComposeUiTest {
                setContent {
                    Themed {
                        RadioGroup(selected = selected, onSelectedChange = { chosen -> selected = chosen }) {
                            RadioGroupCard(value = LIGHT, title = LIGHT, description = "Bright")
                            RadioGroupCard(value = "none", title = "None", enabled = false)
                            RadioGroupCard(value = DARK, title = DARK)
                        }
                    }
                }

                onNodeWithText("Bright").performClick()
                onNodeWithText(LIGHT).assertIsSelected()
                onNodeWithText(LIGHT).requestFocus()
                onNodeWithText(LIGHT).performKeyInput { pressKey(Key.DirectionDown) }
                waitForIdle()
                onNodeWithText(DARK).assertIsFocused()
                onNodeWithText(DARK).assertIsSelected()
                onNodeWithText(LIGHT).assertIsNotSelected()
                onNodeWithText("None").assertIsNotEnabled()
            }
            selected shouldBe DARK
        }

        test("puts its picture above the texts or before them") {
            Orientation.entries.forEach { orientation ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            RadioGroup<String>(selected = null, onSelectedChange = {}) {
                                RadioGroupCard(value = LIGHT, title = LIGHT, orientation = orientation) {
                                    Icon(
                                        icon = Lucide.Sun,
                                        contentDescription = null,
                                        modifier = Modifier.testTag(PICTURE),
                                    )
                                }
                            }
                        }
                    }

                    val picture = onNodeWithTag(PICTURE, useUnmergedTree = true).getUnclippedBoundsInRoot()
                    val title = onNodeWithText(LIGHT, useUnmergedTree = true).getUnclippedBoundsInRoot()
                    when (orientation) {
                        Orientation.Vertical -> picture.bottom shouldBeLessThan title.top
                        Orientation.Horizontal -> picture.right shouldBeLessThan title.left
                    }
                }
            }
        }

        test("takes the space of its style") {
            runComposeUiTest {
                setContent {
                    Themed {
                        RadioGroup<String>(selected = null, onSelectedChange = {}) {
                            val style = radioCardStyle().copy(padding = 60.dp)
                            RadioGroupCard(value = LIGHT, title = LIGHT, style = style)
                        }
                    }
                }

                onNodeWithText(LIGHT).assertHeightIsAtLeast(120.dp)
            }
        }
    }

    context("the style of a card") {
        test("marks the selected card with the accent of the theme and compares by its values") {
            val theme = Theme.light()
            val style = RadioCardStyles.Default.resolve(theme)

            style.checkedColors.border.default shouldBe theme.colors.accent.solid
            style shouldBe style.copy()
            style.hashCode() shouldBe style.copy().hashCode()
            style shouldNotBe style.copy(gap = 1.dp)
            "$style" shouldBe "${style.copy()}"
        }
    }
})
