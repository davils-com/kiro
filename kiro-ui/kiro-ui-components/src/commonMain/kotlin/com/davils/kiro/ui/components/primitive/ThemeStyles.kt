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

package com.davils.kiro.ui.components.primitive

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import com.davils.kiro.ui.components.primitive.motion.fadeTransition
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.color.mix
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StateColors
import com.davils.kiro.ui.core.typography.TextSize

private const val DISABLED_ALPHA: Float = 0.5f
private const val STRONG_DISABLED_ALPHA: Float = 0.65f
private const val INPUT_TINT: Float = 0.15f
private const val LINK_SHADE: Float = 0.45f
private const val DESTRUCTIVE_SHADE: Float = 0.2f
private const val INVALID_RING_LIGHT: Float = 0.2f
private const val INVALID_RING_DARK: Float = 0.4f
private const val CHECK_DARK_FILL: Float = 0.3f

internal fun Theme.colorTransition(): AnimationSpec<Color> = transition()

internal fun <T> Theme.transition(): AnimationSpec<T> = fadeTransition()

internal fun Theme.checkColors(): StateColors {
    val fill = inputTint(CHECK_DARK_FILL).takeIf { isDark } ?: Color.Transparent
    return controlColors(
        container = StateValue(default = fill),
        content = StateValue(default = colors.foreground),
        border = colors.input,
    )
}

internal fun Theme.checkedColors(): StateColors = checkColors().copy(
    container = StateValue(default = colors.primary),
    content = StateValue(default = colors.primaryForeground),
    border = StateValue(default = colors.primary),
)

internal fun Theme.textStyleOf(
    size: TextSize,
    weight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = size.lineHeight,
    family: FontFamily = typography.families.sans,
): TextStyle = TextStyle(
    fontFamily = family,
    fontSize = size.fontSize,
    lineHeight = lineHeight,
    fontWeight = weight,
    lineHeightStyle = LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None),
)

internal val Theme.disabledAlpha: Float
    get() = STRONG_DISABLED_ALPHA.takeIf { contrast == Contrast.High } ?: DISABLED_ALPHA

internal fun Theme.ringColor(): Color = colors.ring.copy(alpha = focusRing.alpha)

internal fun Theme.outlineColor(alpha: Float): Color =
    colors.border.takeIf { contrast == Contrast.High } ?: colors.foreground.copy(alpha = alpha)

internal fun Theme.inputTint(strength: Float): Color {
    if (contrast == Contrast.High) return colors.muted
    val dark = colors.foreground.copy(alpha = INPUT_TINT * strength)
    return dark.takeIf { isDark } ?: colors.border.copy(alpha = strength)
}

internal fun Theme.linkColor(): Color {
    if (!isDark) return colors.primary
    return colors.primary.mix(colors.foreground, amount = LINK_SHADE)
}

internal fun Theme.tintedDestructive(): Color {
    if (isDark) return colors.destructive
    return colors.destructive.mix(colors.foreground, amount = DESTRUCTIVE_SHADE)
}

internal fun Theme.darkAware(light: Float, dark: Float): Float {
    if (isDark) return dark
    return light
}

internal fun Theme.controlColors(
    container: StateValue<Color>,
    content: StateValue<Color>,
    border: Color = Color.Transparent,
    focusBorder: Color = colors.ring,
    focusRing: Color = ringColor(),
): StateColors {
    val destructive = colors.destructive
    return StateColors(
        container = container,
        content = content,
        border = StateValue(
            default = border,
            focusVisible = focusBorder,
            invalid = destructive,
        ),
        ring = StateValue(
            default = Color.Transparent,
            focusVisible = focusRing,
            invalid = destructive.copy(alpha = darkAware(light = INVALID_RING_LIGHT, dark = INVALID_RING_DARK)),
        ),
    )
}
