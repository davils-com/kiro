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

package com.davils.kiro.ui.components.bottomnavigation

import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HOME: String = "Home"
private const val SEARCH: String = "Search"
private const val INBOX: String = "Inbox"
private const val PROFILE: String = "Profile"
private const val ICON: String = "icon"
private const val BADGE: String = "badge"
private const val LABEL_STEPS: Float = 4f
private const val QUARTER: Int = 4
private const val NEAR_TOP: Int = 3

@Composable
private fun Places(selected: String, onSelectedChange: (String) -> Unit) {
    BottomNavigation(selected = selected, onSelectedChange = onSelectedChange) {
        item(value = HOME, label = HOME) {}
        item(value = SEARCH, label = SEARCH, enabled = false) {}
        item(value = INBOX, label = INBOX) {}
        item(value = PROFILE, label = PROFILE) {}
    }
}

@OptIn(ExperimentalTestApi::class)
class BottomNavigationTest : FunSpec({
    val light = Theme.light()
    val styles = BottomNavigationStyles.Default

    context("styles") {
        test("take the height, the padding and the icon of an item from the large control size of the theme") {
            val style = styles.resolve(light)
            val control = light.sizes.lg

            style.itemHeight shouldBe control.height + light.spacing(steps = LABEL_STEPS)
            style.itemPadding shouldBe control.padding
            style.iconSize shouldBe control.icon
            style.containerColor shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.content.default shouldBe light.colors.content.subtle
            style.content.selected shouldBe light.colors.content.strong
            style.indicatorColor shouldBe light.colors.fill.soft
        }

        test("let the tile jump while the motion is reduced") {
            val style = styles.resolve(reducedMotion)

            style.indicatorLeading shouldBe snap()
            style.indicatorTrailing shouldBe snap()
        }
    }

    context("bottom navigation") {
        test("marks the chosen destination as a selected tab and reports a click on another") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var place by remember { mutableStateOf(HOME) }
                        Places(selected = place) { value ->
                            place = value
                            log(value)
                        }
                    }
                }

                onNodeWithText(HOME).assertIsSelected()
                onNodeWithText(HOME).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
                onNodeWithText(INBOX).assertIsNotSelected()
                onNodeWithText(SEARCH).assertIsNotEnabled()
                onNodeWithText(INBOX).performClick()
                onNodeWithText(INBOX).assertIsSelected()
                onNodeWithText(HOME).assertIsNotSelected()
            }

            chosen shouldBe listOf(INBOX)
        }

        test("chooses the neighbor with the arrow keys, skips a disabled destination and wraps at the ends") {
            val chosen = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed(theme = reducedMotion) {
                        var place by remember { mutableStateOf(HOME) }
                        Places(selected = place) { value ->
                            place = value
                            log(value)
                        }
                    }
                }

                onNodeWithText(HOME).requestFocus()
                onNodeWithText(HOME).performKeyInput { pressKey(Key.DirectionRight) }
                onNodeWithText(INBOX).assertIsFocused()
                onNodeWithText(INBOX).assertIsSelected()
                onNodeWithText(INBOX).performKeyInput { pressKey(Key.DirectionLeft) }
                onNodeWithText(HOME).assertIsFocused()
                onNodeWithText(HOME).performKeyInput { pressKey(Key.DirectionLeft) }
                onNodeWithText(PROFILE).assertIsFocused()
                onNodeWithText(PROFILE).performKeyInput { pressKey(Key.MoveHome) }
                onNodeWithText(HOME).assertIsSelected()
                onNodeWithText(HOME).performKeyInput { pressKey(Key.MoveEnd) }
                onNodeWithText(PROFILE).assertIsSelected()
            }

            chosen shouldBe listOf(INBOX, HOME, PROFILE, HOME, PROFILE)
        }

        test("takes the focus once, on the chosen destination") {
            runComposeUiTest {
                setContent { Themed(theme = reducedMotion) { Places(selected = INBOX, onSelectedChange = {}) } }

                onNodeWithText(HOME).requestFocus()
                onNodeWithText(HOME).assertIsNotFocused()
                onNodeWithText(INBOX).requestFocus()
                onNodeWithText(INBOX).assertIsFocused()
            }
        }

        test("shares a fixed width equally between its destinations") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val plain = bottomNavigationStyle().copy(padding = 0.dp, gap = 0.dp)
                        BottomNavigation(
                            selected = 1,
                            onSelectedChange = {},
                            modifier = Modifier.width(300.dp),
                            style = plain,
                        ) {
                            item(value = 1, label = "One") {}
                            item(value = 2, label = "A longer second") {}
                            item(value = 3, label = "3") {}
                        }
                    }
                }

                onNodeWithText("One").assertWidthIsEqualTo(100.dp)
                onNodeWithText("3").assertWidthIsEqualTo(100.dp)
            }
        }

        test("draws a changed style: bar, tile and height") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val changed = bottomNavigationStyle().copy(
                            padding = 0.dp,
                            gap = 0.dp,
                            shape = RectangleShape,
                            containerColor = Color.Blue,
                            border = Border(width = 0.dp, color = Color.Transparent),
                            itemHeight = 50.dp,
                            indicatorColor = Color.Red,
                            indicatorShape = RectangleShape,
                            indicatorBorder = Border(width = 0.dp, color = Color.Transparent),
                        )
                        BottomNavigation(
                            selected = "b",
                            onSelectedChange = {},
                            modifier = Modifier.width(200.dp).testTag(TAG),
                            style = changed,
                        ) {
                            item(value = "a", label = "A") {}
                            item(value = "b", label = "B") {}
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(50.dp)
                val pixels = node.captureToImage().toPixelMap()
                val quarter = pixels.width / QUARTER
                pixels[quarter, NEAR_TOP] shouldBe Color.Blue
                pixels[pixels.width - quarter, NEAR_TOP] shouldBe Color.Red
            }
        }

        test("shows the icon and the badge it is given") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        BottomNavigation(selected = INBOX, onSelectedChange = {}) {
                            item(
                                value = INBOX,
                                label = INBOX,
                                badge = { Box(modifier = Modifier.size(8.dp).testTag(BADGE)) },
                            ) {
                                Box(modifier = Modifier.size(20.dp).testTag(ICON))
                            }
                            item(value = HOME, label = HOME) {}
                        }
                    }
                }

                val icon = onNodeWithTag(ICON, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
                val badge = onNodeWithTag(BADGE, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
                (badge.right > icon.right) shouldBe true
                (badge.top < icon.top) shouldBe true
            }
        }
    }
})
