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

package com.davils.kiro.ui.components.tour

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TourStyle] of a [Tour] for a theme.
 *
 * Register your own under [TourStyleKey] in the component styles of a theme to change every tour.
 *
 * @since 1.0.0
 */
public fun interface TourStyles {
    /**
     * Returns the style of a tour.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a tour.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TourStyle

    /**
     * Holds the default tour styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default tour styles: the scrim of the theme with a cut-out that moves with the motion of the theme and
         * jumps when it is reduced, a panel in the overlay color, sized in steps of the spacing and named in the
         * language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: TourStyles = TourStyles(::defaultTourStyle)
    }
}

/**
 * The key of the tour styles in the component styles of a theme, named `tour`.
 *
 * @since 1.0.0
 */
public val TourStyleKey: StyleKey<TourStyles> = StyleKey(name = "tour") { _ -> TourStyles.Default }

/**
 * Returns the tour style of the current theme.
 *
 * @return the style that the [TourStyles] registered under [TourStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tourStyle(): TourStyle = TourStyleKey.current.resolve(theme)
