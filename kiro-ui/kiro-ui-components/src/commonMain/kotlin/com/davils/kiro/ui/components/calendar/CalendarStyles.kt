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

package com.davils.kiro.ui.components.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.button.defaultButtonStyle
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.color.mix
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide

private const val OUTSIDE: Float = 0.75f

/**
 * Derives the [CalendarStyle] of a [Calendar] from a theme; the value of [CalendarStyleKey] in the component styles of
 * a theme.
 *
 * @since 1.0.0
 */
public fun interface CalendarStyles {
    /**
     * Returns the style of a [Calendar] for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the calendar.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CalendarStyle

    /**
     * Holds the default styles of a [Calendar].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a [Calendar], derived only from the tokens of the theme.
         *
         * @since 1.0.0
         */
        public val Default: CalendarStyles = CalendarStyles(::defaultCalendarStyle)
    }
}

/**
 * Returns the style of a [Calendar] in the theme of the composition, with the overrides of its component styles.
 *
 * @return the style of the calendar.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun calendarStyle(): CalendarStyle = CalendarStyleKey.current.resolve(theme)

internal fun defaultCalendarStyle(theme: Theme): CalendarStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val cell = theme.sizes.sm.height
    val navigation = defaultButtonStyle(theme = theme, variant = ButtonVariant.Ghost, size = ButtonSize.Icon)
    return CalendarStyle(
        container = colors.surface.canvas,
        padding = theme.spacing(steps = 2f),
        cellSize = cell,
        cellRadius = theme.radii.md,
        sectionGap = theme.spacing(steps = 4f),
        weekGap = theme.spacing(steps = 2f),
        captionStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        weekdayStyle = theme.textStyleOf(size = scale.xs),
        weekdayColor = colors.content.subtle,
        day = dayStyleOf(theme),
        navButton = navigation.copy(height = cell, minWidth = cell),
        previousIcon = Lucide.ChevronLeft,
        nextIcon = Lucide.ChevronRight,
        ringWidth = theme.focusRing.width,
        colorAnimation = theme.colorTransition(),
    )
}

private fun Theme.outsideContent(): Color = when (contrast) {
    Contrast.Standard -> colors.content.subtle.mix(other = colors.content.faint, amount = OUTSIDE)
    Contrast.High -> colors.content.subtle
}

private fun dayStyleOf(theme: Theme): CalendarDayStyle {
    val colors = theme.colors
    val fill = colors.fill
    return CalendarDayStyle(
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm, lineHeight = theme.typography.leading.none),
        container = StateValue(default = Color.Transparent, hovered = fill.soft),
        content = colors.content.strong,
        selectedContainer = colors.accent.solid,
        selectedContent = colors.accent.onSolid,
        todayContainer = fill.soft,
        rangeContainer = fill.soft,
        rangeContent = colors.content.strong,
        outsideContent = theme.outsideContent(),
        outsideFilledContent = colors.content.subtle,
        focusBorder = colors.stroke.focus,
        focusRing = theme.ringColor(),
        disabledAlpha = theme.disabledAlpha,
    )
}

/**
 * The key of the styles of a [Calendar] in the component styles of a theme.
 *
 * @since 1.0.0
 */
public val CalendarStyleKey: StyleKey<CalendarStyles> = StyleKey(name = "calendar") { _ -> CalendarStyles.Default }
