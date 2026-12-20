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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.button.defaultButtonStyle
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.darkAware
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.TextSize
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide

private const val HALF: Float = 0.5f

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
    val small = TextSize(fontSize = 12.8.sp, lineHeight = 16.sp)
    val muted = colors.muted
    val navigation = defaultButtonStyle(theme = theme, variant = ButtonVariant.Ghost, size = ButtonSize.Icon)
    return CalendarStyle(
        container = colors.background,
        padding = 8.dp,
        cellSize = 28.dp,
        cellRadius = theme.radii.md,
        sectionGap = 16.dp,
        weekGap = 8.dp,
        captionStyle = theme.textStyleOf(size = theme.typography.scale.sm, weight = FontWeight.Medium),
        weekdayStyle = theme.textStyleOf(size = small),
        weekdayColor = colors.mutedForeground,
        day = CalendarDayStyle(
            textStyle = theme.textStyleOf(size = theme.typography.scale.sm, lineHeight = theme.typography.leading.none),
            container = StateValue(
                default = Color.Transparent,
                hovered = muted.copy(alpha = theme.darkAware(light = 1f, dark = HALF)),
            ),
            content = colors.foreground,
            selectedContainer = colors.primary,
            selectedContent = colors.primaryForeground,
            todayContainer = muted,
            rangeContainer = muted,
            rangeContent = colors.foreground,
            outsideContent = colors.mutedForeground,
            focusBorder = colors.ring,
            focusRing = theme.ringColor(),
            disabledAlpha = theme.disabledAlpha,
        ),
        navButton = navigation.copy(height = 28.dp, minWidth = 28.dp),
        previousIcon = Lucide.ChevronLeft,
        nextIcon = Lucide.ChevronRight,
        ringWidth = theme.focusRing.width,
        colorAnimation = theme.colorTransition(),
    )
}

/**
 * The key of the styles of a [Calendar] in the component styles of a theme.
 *
 * @since 1.0.0
 */
public val CalendarStyleKey: StyleKey<CalendarStyles> = StyleKey(name = "calendar") { _ -> CalendarStyles.Default }
