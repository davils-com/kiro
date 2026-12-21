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

package com.davils.kiro.ui.components.select

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.menu.defaultMenuStyle
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide

private const val DARK_FILL: Float = 0.3f
private const val DARK_HOVER: Float = 0.5f

private val known: Set<SelectSize> = setOf(SelectSize.Default, SelectSize.Sm)

/**
 * Derives the [SelectStyle] of a [Select] of a size from a theme; the value of [SelectStyleKey] in the component
 * styles of a theme.
 *
 * @since 1.0.0
 */
public fun interface SelectStyles {
    /**
     * Returns the style of a [Select] of a size for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the select.
     * @return the style of the select.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: SelectSize): SelectStyle

    /**
     * Holds the default styles of a [Select].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a [Select], derived only from the tokens of the theme; they fail with an
         * [IllegalArgumentException] for a size other than those of [SelectSize].
         *
         * @since 1.0.0
         */
        public val Default: SelectStyles = SelectStyles(::defaultSelectStyle)
    }
}

/**
 * The key of the styles of a [Select] in the component styles of a theme.
 *
 * @since 1.0.0
 */
public val SelectStyleKey: StyleKey<SelectStyles> = StyleKey(name = "select") { _ -> SelectStyles.Default }

/**
 * Returns the style of a [Select] of a size in the theme of the composition, with the overrides of its component
 * styles.
 *
 * @param size the size of the select.
 * @return the style of the select.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun selectStyle(size: SelectSize): SelectStyle = SelectStyleKey.current.resolve(theme, size)

internal fun defaultSelectStyle(theme: Theme, size: SelectSize): SelectStyle {
    require(size in known) { "No default style for the select size $size." }
    val isSmall = size == SelectSize.Sm
    val control = theme.sizes.sm.takeIf { isSmall } ?: theme.sizes.md
    val colors = theme.colors
    val menu = defaultMenuStyle(theme)
    val fill = theme.inputTint(DARK_FILL).takeIf { theme.isDark } ?: Color.Transparent
    return SelectStyle(
        height = control.height,
        shape = RoundedCornerShape(theme.radii.md.takeIf { isSmall } ?: theme.radii.lg),
        startPadding = control.padding,
        endPadding = theme.spacing(steps = 2f),
        gap = theme.spacing(steps = 1.5f),
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        placeholderColor = colors.content.subtle,
        colors = theme.controlColors(
            container = StateValue(
                default = fill,
                hovered = theme.inputTint(DARK_HOVER).takeIf { theme.isDark },
            ),
            content = StateValue(default = colors.content.strong),
            border = colors.stroke.field,
        ),
        borderWidth = theme.borders.thin,
        ringWidth = theme.focusRing.width,
        icon = Lucide.ChevronDown,
        iconSize = theme.sizes.md.icon,
        iconColor = colors.content.subtle,
        menu = menu.copy(labelStyle = theme.textStyleOf(size = theme.typography.scale.xs)),
        minWidth = theme.spacing(steps = 36f),
        disabledAlpha = theme.disabledAlpha,
        colorAnimation = theme.colorTransition(),
    )
}
