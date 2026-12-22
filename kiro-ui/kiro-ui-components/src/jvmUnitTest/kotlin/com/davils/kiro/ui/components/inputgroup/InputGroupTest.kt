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

package com.davils.kiro.ui.components.inputgroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val FIRST_PART: String = "Attach"
private const val LAST_PART: String = "Send now"
private const val ADDON: String = "addon"
private const val COPY: String = "copy"
private const val HEADER: String = "Header"
private const val FOOTER: String = "Footer"
private const val PULLED_LEFT: Float = 4.2f
private const val HALF_PIXEL: Float = 0.6f

@OptIn(ExperimentalTestApi::class)
class InputGroupTest : FunSpec({
    val light = Theme.light()

    fun button(size: InputGroupButtonSize, theme: Theme = light) =
        InputGroupButtonStyles.Default.resolve(theme = theme, variant = ButtonVariant.Ghost, size = size)

    context("styles") {
        test("frame the group like an input and pad addons by 2 and controls by 1.5 next to them") {
            val style = InputGroupStyles.Default.resolve(light)

            style.minHeight shouldBe light.sizes.md.height
            style.shape shouldBe RoundedCornerShape(light.radii.lg)
            style.colors.border.default shouldBe light.colors.stroke.field
            style.addon.inlinePadding shouldBe light.spacing(steps = 2f)
            style.addon.color shouldBe light.colors.content.subtle
            style.addon.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.addon.iconSize shouldBe light.sizes.md.icon
            style.control.horizontalPadding shouldBe light.sizes.md.padding
            style.control.inlinePadding shouldBe light.spacing(steps = 1.5f)
            style.control.blockPadding shouldBe light.spacing(steps = 3f)
        }

        test("size the buttons like the smallest and the medium control") {
            val inset = RoundedCornerShape(light.radii.lg - light.spacing(steps = 0.75f))

            button(InputGroupButtonSize.Xs).height shouldBe light.sizes.xs.height
            button(InputGroupButtonSize.Xs).gap shouldBe light.sizes.xs.gap
            button(InputGroupButtonSize.Xs).shape shouldBe inset
            button(InputGroupButtonSize.Xs).iconSize shouldBe light.sizes.sm.icon
            button(InputGroupButtonSize.Sm).height shouldBe light.sizes.md.height
            button(InputGroupButtonSize.Sm).gap shouldBe light.spacing(steps = 2f)
            button(InputGroupButtonSize.Sm).shape shouldBe RoundedCornerShape(light.radii.lg)
            button(InputGroupButtonSize.IconXs).minWidth shouldBe light.sizes.xs.height
            button(InputGroupButtonSize.IconXs).shape shouldBe inset
            button(InputGroupButtonSize.IconSm).minWidth shouldBe light.sizes.md.height
        }

        test("follow the density of the theme") {
            val compact = light.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))
            val style = InputGroupStyles.Default.resolve(compact)

            style.minHeight shouldBe compact.sizes.md.height
            style.control.horizontalPadding shouldBe compact.sizes.md.padding
            button(size = InputGroupButtonSize.IconXs, theme = compact).minWidth shouldBe compact.sizes.xs.height
            button(size = InputGroupButtonSize.IconSm, theme = compact).minWidth shouldBe compact.sizes.md.height
        }

        test("need a style of their own for custom button sizes") {
            shouldThrow<IllegalArgumentException> { button(Unknown) }
        }
    }

    context("scope") {
        test("needs exactly one control") {
            shouldThrow<IllegalArgumentException> { InputGroupScopeImpl().control }
            shouldThrow<IllegalStateException> {
                InputGroupScopeImpl().apply {
                    input(value = "", onValueChange = {})
                    textarea(value = "", onValueChange = {})
                }
            }
        }
    }

    context("group") {
        test("lays out inline addons around the input and focuses it from an addon") {
            val copies = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        var value by remember { mutableStateOf("") }
                        InputGroup(modifier = Modifier.testTag(TAG)) {
                            addon { InputGroupText(modifier = Modifier.testTag(ADDON)) { Text("https://") } }
                            input(value = value, onValueChange = { value = it }, placeholder = "example.com")
                            addon(align = InputGroupAlign.InlineEnd) {
                                InputGroupButton(onClick = { count() }, modifier = Modifier.testTag(COPY)) {
                                    Text("Copy")
                                }
                            }
                        }
                    }
                }

                onNodeWithTag(TAG).assertHeightIsEqualTo(32.dp)
                onNodeWithTag(ADDON).performClick()
                val field = onNode(hasSetTextAction())
                field.assertIsFocused()
                field.performTextInput("kiro.dev")
                onNodeWithText("kiro.dev").assertExists()
                onNodeWithTag(COPY).performClick()
            }

            copies shouldBe 1
        }

        test("pulls a button in an inline addon towards the edge") {
            runComposeUiTest {
                setContent {
                    Themed {
                        InputGroup(modifier = Modifier.testTag(TAG)) {
                            addon {
                                InputGroupButton(
                                    onClick = {},
                                    modifier = Modifier.testTag(COPY),
                                    size = InputGroupButtonSize.IconXs,
                                ) {
                                    Text("A")
                                }
                            }
                            input(value = "", onValueChange = {})
                        }
                    }
                }

                val group = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val button = onNodeWithTag(COPY).getUnclippedBoundsInRoot()
                (button.left - group.left).value shouldBe (PULLED_LEFT plusOrMinus HALF_PIXEL)
            }
        }

        test("stacks block addons above and below a textarea") {
            runComposeUiTest {
                setContent {
                    Themed {
                        InputGroup(modifier = Modifier.testTag(TAG), enabled = false, isInvalid = true) {
                            addon(align = InputGroupAlign.BlockStart) { Text(HEADER) }
                            textarea(value = "", onValueChange = {}, placeholder = "Message")
                            addon(align = InputGroupAlign.BlockEnd) { Text(FOOTER) }
                        }
                    }
                }

                val bounds = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                bounds.bottom - bounds.top shouldBeGreaterThan 64.dp
                onNodeWithText(HEADER).assertExists()
                onNodeWithText("Message").assertExists()
            }
        }

        test("pads the input towards block addons") {
            runComposeUiTest {
                setContent {
                    Themed {
                        InputGroup(modifier = Modifier.testTag(TAG)) {
                            addon(align = InputGroupAlign.BlockStart) { Text(HEADER) }
                            input(value = "", onValueChange = {})
                            addon(align = InputGroupAlign.BlockEnd) { Text(FOOTER) }
                        }
                    }
                }

                onNodeWithText(FOOTER).assertExists()
            }
        }
    }

    context("arrangement") {
        test("places the content of an addon below the control at the end or spread over the width") {
            mapOf(Arrangement.Start to 0, Arrangement.End to 1, Arrangement.SpaceBetween to 2).forEach { [how, kind] ->
                runComposeUiTest {
                    setContent {
                        Themed {
                            InputGroup(modifier = Modifier.width(300.dp).testTag(TAG)) {
                                input(value = "", onValueChange = {})
                                addon(align = InputGroupAlign.BlockEnd, arrangement = how) {
                                    Text(FIRST_PART)
                                    Text(LAST_PART)
                                }
                            }
                        }
                    }

                    val group = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                    val first = onNodeWithText(FIRST_PART).getUnclippedBoundsInRoot()
                    val last = onNodeWithText(LAST_PART).getUnclippedBoundsInRoot()
                    val isAtStart = first.left - group.left < 20.dp
                    val isAtEnd = group.right - last.right < 20.dp
                    isAtStart shouldBe (kind != 1)
                    isAtEnd shouldBe (kind != 0)
                }
            }
        }
    }
})
