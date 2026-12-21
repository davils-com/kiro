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

package com.davils.kiro.ui.components.toggle

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val HOVER_SETTLE_MILLIS: Long = 500L
private const val PULSE_PEEK_MILLIS: Long = 50L

private fun backgroundOf(pixels: PixelMap): Color = pixels[pixels.width / 2, 2]

@OptIn(ExperimentalTestApi::class)
class ToggleTest : FunSpec({
    val light = Theme.light()

    fun style(variant: ToggleVariant = ToggleVariant.Default, size: ToggleSize = ToggleSize.Default) =
        ToggleStyles.Default.resolve(theme = light, variant = variant, size = size)

    context("styles") {
        test("take the medium control size, a gap of one step and the large radius, and are muted when pressed") {
            val default = style()
            val control = light.sizes.md

            default.height shouldBe control.height
            default.minWidth shouldBe control.height
            default.horizontalPadding shouldBe control.padding
            default.gap shouldBe light.spacing(steps = 1f)
            default.shape shouldBe RoundedCornerShape(light.radii.lg)
            default.iconSize shouldBe control.icon
            default.borderWidth shouldBe 0.dp
            default.colors.container.default shouldBe Color.Transparent
            default.checkedColors.container.default shouldBe light.colors.fill.soft
            default.checkedColors.content.default shouldBe light.colors.content.strong
            default.colors.container.hovered shouldBe null
        }

        test("take the pressed fill of the theme while pressed, checked or not") {
            val night = Theme.dark()
            val dim = ToggleStyles.Default.resolve(night, ToggleVariant.Default, ToggleSize.Default)

            style().colors.container.pressed shouldBe light.colors.fill.pressed
            style().checkedColors.container.pressed shouldBe light.colors.fill.pressed
            dim.colors.container.pressed shouldBe night.colors.fill.pressed
        }

        test("follow the density of the theme") {
            val compact = light.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))
            val dense = ToggleStyles.Default.resolve(compact, ToggleVariant.Default, ToggleSize.Default)

            dense.height shouldBe compact.sizes.md.height
        }

        test("draw a border for the outline variant and resize for sm and lg") {
            style(variant = ToggleVariant.Outline).borderWidth shouldBe light.borders.thin
            style(variant = ToggleVariant.Outline).colors.border.default shouldBe light.colors.stroke.field
            style(size = ToggleSize.Sm).height shouldBe light.sizes.sm.height
            style(size = ToggleSize.Sm).shape shouldBe RoundedCornerShape(light.radii.md)
            style(size = ToggleSize.Sm).textStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            style(size = ToggleSize.Sm).iconSize shouldBe light.sizes.sm.icon
            style(size = ToggleSize.Lg).minWidth shouldBe light.sizes.lg.height
        }

        test("need a style of their own for custom variants and sizes") {
            shouldThrow<IllegalArgumentException> { style(variant = Unknown) }
            shouldThrow<IllegalArgumentException> { style(size = Unknown) }
        }
    }

    context("toggle") {
        test("switches between pressed and released") {
            runComposeUiTest {
                setContent {
                    Themed {
                        var isPressed by remember { mutableStateOf(false) }
                        Toggle(
                            pressed = isPressed,
                            onPressedChange = { isPressed = it },
                            modifier = Modifier.testTag(TAG),
                            variant = ToggleVariant.Outline,
                        ) {
                            Icon(icon = Lucide.Check, placement = IconPlacement.Leading)
                            Text("Bold")
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHeightIsEqualTo(32.dp)
                node.performMouseInput { moveTo(center) }
                node.assertIsOff()
                node.performClick()
                node.assertIsOn()
            }
        }

        test("shows nothing while hovered, flashes after a click and then settles on the secondary color") {
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed(theme = reducedMotion) {
                        var isPressed by remember { mutableStateOf(false) }
                        Toggle(
                            pressed = isPressed,
                            onPressedChange = { isPressed = it },
                            modifier = Modifier.testTag(TAG),
                        ) { Text("Bold") }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(HOVER_SETTLE_MILLIS)
                val idle = backgroundOf(node.captureToImage().toPixelMap())
                node.performClick()
                mainClock.advanceTimeBy(PULSE_PEEK_MILLIS)
                val flash = backgroundOf(node.captureToImage().toPixelMap())
                mainClock.advanceTimeBy(HOVER_SETTLE_MILLIS)
                val settled = backgroundOf(node.captureToImage().toPixelMap())

                idle.alpha shouldBe 0f
                flash.alpha shouldBeGreaterThan idle.alpha
                settled.red shouldBeGreaterThan flash.red
            }
        }
    }
})
