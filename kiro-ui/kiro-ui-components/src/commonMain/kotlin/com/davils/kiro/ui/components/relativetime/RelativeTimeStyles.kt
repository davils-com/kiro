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

package com.davils.kiro.ui.components.relativetime

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [RelativeTimeStyle] of a [RelativeTime] for a theme.
 *
 * Register your own under [RelativeTimeStyleKey] in the component styles of a theme to change every relative time.
 *
 * @since 1.0.0
 */
public fun interface RelativeTimeStyles {
    /**
     * Returns the style of a relative time.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a relative time.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): RelativeTimeStyle

    /**
     * Holds the default relative time styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default relative time styles: rows divided by hairlines, the label above a subtle date, the time in
         * digits of equal width with its seconds above the offset from UTC, written as the language of the theme writes
         * dates and times.
         *
         * @since 1.0.0
         */
        public val Default: RelativeTimeStyles = RelativeTimeStyles(::defaultRelativeTimeStyle)
    }
}

/**
 * The key of the relative time styles in the component styles of a theme, named `relative-time`.
 *
 * @since 1.0.0
 */
public val RelativeTimeStyleKey: StyleKey<RelativeTimeStyles> = StyleKey(
    name = "relative-time",
) { _ -> RelativeTimeStyles.Default }

/**
 * Returns the relative time style of the current theme.
 *
 * @return the style that the [RelativeTimeStyles] registered under [RelativeTimeStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun relativeTimeStyle(): RelativeTimeStyle = RelativeTimeStyleKey.current.resolve(theme)
