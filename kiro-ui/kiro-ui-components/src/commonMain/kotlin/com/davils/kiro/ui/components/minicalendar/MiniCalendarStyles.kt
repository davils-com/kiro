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

package com.davils.kiro.ui.components.minicalendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [MiniCalendarStyle] of a [MiniCalendar] for a theme.
 *
 * Register your own under [MiniCalendarStyleKey] in the component styles of a theme to change every mini calendar.
 *
 * @since 1.0.0
 */
public fun interface MiniCalendarStyles {
    /**
     * Returns the style of a mini calendar.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a mini calendar.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MiniCalendarStyle

    /**
     * Holds the default mini calendar styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default mini calendar styles: days sized by the control sizes of the theme, the selected day in the
         * accent color, a border around the current day, ghost buttons with chevrons, and dates written and named in
         * the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: MiniCalendarStyles = MiniCalendarStyles(::defaultMiniCalendarStyle)
    }
}

/**
 * The key of the mini calendar styles in the component styles of a theme, named `mini-calendar`.
 *
 * @since 1.0.0
 */
public val MiniCalendarStyleKey: StyleKey<MiniCalendarStyles> = StyleKey(
    name = "mini-calendar",
) { _ -> MiniCalendarStyles.Default }

/**
 * Returns the mini calendar style of the current theme.
 *
 * @return the style that the [MiniCalendarStyles] registered under [MiniCalendarStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun miniCalendarStyle(): MiniCalendarStyle = MiniCalendarStyleKey.current.resolve(theme)
