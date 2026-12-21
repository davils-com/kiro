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

package com.davils.kiro.ui.components.button

import androidx.compose.animation.core.SnapSpec
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

private const val HOVER: Float = 1.6f

private const val EDGE: Float = 2f

private const val SMALL_EDGE: Float = 1.5f

private const val PRESS: Float = 0.25f

class DefaultButtonStylesTest : FunSpec({
    val light = Theme.light()
    val dark = Theme.dark()

    fun style(
        variant: ButtonVariant = ButtonVariant.Default,
        size: ButtonSize = ButtonSize.Default,
        theme: Theme = light,
    ): ButtonStyle = ButtonStyles.Default.resolve(theme = theme, variant = variant, size = size)

    context("sizes") {
        test("default takes the medium control size, the large radius and small medium text") {
            val default = style()
            val control = light.sizes.md

            default.height shouldBe control.height
            default.horizontalPadding shouldBe control.padding
            default.iconEdgePadding shouldBe light.spacing(EDGE)
            default.gap shouldBe control.gap
            default.shape shouldBe RoundedCornerShape(light.radii.lg)
            default.textStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            default.textStyle.fontWeight shouldBe FontWeight.Medium
            default.iconSize shouldBe control.icon
            default.minWidth shouldBe 0.dp
        }

        test("xs takes the smallest control size, the medium radius and the smallest text") {
            val xs = style(size = ButtonSize.Xs)
            val control = light.sizes.xs

            xs.height shouldBe control.height
            xs.horizontalPadding shouldBe control.padding
            xs.iconEdgePadding shouldBe light.spacing(SMALL_EDGE)
            xs.textStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            xs.iconSize shouldBe control.icon
            xs.shape shouldBe RoundedCornerShape(light.radii.md)
        }

        test("sm takes the small control size and the smallest text") {
            val sm = style(size = ButtonSize.Sm)
            val control = light.sizes.sm

            sm.height shouldBe control.height
            sm.textStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            sm.iconSize shouldBe control.icon
            sm.iconEdgePadding shouldBe light.spacing(SMALL_EDGE)
        }

        test("lg takes the large control size") {
            style(size = ButtonSize.Lg).height shouldBe light.sizes.lg.height
        }

        test("follow the density of the theme") {
            val compact = light.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))

            style(theme = compact).height shouldBe compact.sizes.md.height
            style(size = ButtonSize.Icon, theme = compact).minWidth shouldBe compact.sizes.md.height
        }

        test("icon sizes are square") {
            style(size = ButtonSize.Icon).minWidth shouldBe light.sizes.md.height
            style(size = ButtonSize.IconXs).minWidth shouldBe light.sizes.xs.height
            style(size = ButtonSize.IconSm).minWidth shouldBe light.sizes.sm.height
            style(size = ButtonSize.IconLg).minWidth shouldBe light.sizes.lg.height
            style(size = ButtonSize.IconXs).iconSize shouldBe light.sizes.xs.icon
            style(size = ButtonSize.Icon).horizontalPadding shouldBe 0.dp
        }

        test("take the medium radius of the theme for the small sizes") {
            val small = light.copy(radii = light.radii.copy(md = 4.dp))

            style(size = ButtonSize.Sm, theme = small).shape shouldBe RoundedCornerShape(4.dp)
        }
    }

    context("variants") {
        test("default fills with the accent and takes its hover and pressed roles") {
            val colors = style().colors

            colors.container.default shouldBe light.colors.accent.solid
            colors.container.hovered shouldBe light.colors.accent.hover
            colors.container.pressed shouldBe light.colors.accent.pressed
            colors.content.default shouldBe light.colors.accent.onSolid
        }

        test("outline tints the fill and draws the border of the input in dark mode") {
            val lightOutline = style(variant = ButtonVariant.Outline).colors
            val darkOutline = style(variant = ButtonVariant.Outline, theme = dark).colors

            lightOutline.container.default shouldBe light.colors.surface.canvas
            lightOutline.container.hovered shouldBe light.colors.fill.soft
            lightOutline.container.pressed shouldBe light.colors.fill.hover
            lightOutline.border.default shouldBe light.colors.stroke.default
            darkOutline.container.default shouldBe dark.inputTint(1f)
            darkOutline.container.hovered shouldBe dark.inputTint(HOVER)
            darkOutline.border.default shouldBe dark.colors.stroke.field
        }

        test("secondary takes the fill roles for its states") {
            val colors = style(variant = ButtonVariant.Secondary).colors

            colors.container.default shouldBe light.colors.fill.soft
            colors.container.hovered shouldBe light.colors.fill.hover
            colors.container.pressed shouldBe light.colors.fill.pressed
        }

        test("ghost is transparent and takes the fill roles once the pointer is on it") {
            val colors = style(variant = ButtonVariant.Ghost, theme = dark).colors

            colors.container.default shouldBe Color.Transparent
            colors.container.hovered shouldBe dark.colors.fill.soft
            colors.container.pressed shouldBe dark.colors.fill.hover
        }

        test("destructive tints the destructive color more strongly in dark mode") {
            val lightColors = style(variant = ButtonVariant.Destructive).colors
            val darkColors = style(variant = ButtonVariant.Destructive, theme = dark).colors

            lightColors.container.default shouldBe light.colors.status.critical.content
                .copy(alpha = 0.1f)
            darkColors.container.hovered shouldBe dark.colors.status.critical.content
                .copy(alpha = 0.25f)
            lightColors.ring.focusVisible shouldBe light.colors.status.critical.content
                .copy(alpha = 0.2f)
            darkColors.ring.focusVisible shouldBe dark.colors.status.critical.content
                .copy(alpha = 0.4f)
        }

        test("link is underlined on hover in the primary color") {
            val link = style(variant = ButtonVariant.Link)

            link.isUnderlinedOnHover shouldBe true
            link.colors.content.default shouldBe light.colors.accent.solid
            style().isUnderlinedOnHover shouldBe false
        }
    }

    context("states") {
        test("show a ring of half the ring color around a keyboard focused button") {
            val colors = style().colors

            colors.border.focusVisible shouldBe light.colors.stroke.focus
            colors.ring.focusVisible shouldBe light.colors.stroke.focus
                .copy(alpha = 0.5f)
            colors.ring.default shouldBe Color.Transparent
        }

        test("mark an invalid button in the destructive color") {
            val lightColors = style().colors
            val darkColors = style(theme = dark).colors

            lightColors.border.invalid shouldBe light.colors.status.critical.content
            darkColors.border.invalid shouldBe dark.colors.status.critical.content
            darkColors.ring.invalid shouldBe dark.colors.status.critical.content
                .copy(alpha = 0.4f)
        }

        test("animate colors unless motion is reduced") {
            style(theme = reducedMotion).colorAnimation.shouldBeInstanceOf<SnapSpec<Color>>()
        }

        test("press down by a quarter step and fade to half when disabled") {
            style().pressOffset shouldBe light.spacing(PRESS)
            val half = 0.5f

            style().disabledAlpha shouldBe half
        }
    }

    context("custom variants and sizes") {
        test("need a style of their own") {
            shouldThrow<IllegalArgumentException> { style(variant = Unknown) }.message shouldContain "variant"
            shouldThrow<IllegalArgumentException> { style(size = Unknown) }.message shouldContain "size"
        }
    }
})
