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

package com.davils.kiro.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [MapStyle] of a [Map] for a theme.
 *
 * Register your own under [MapStyleKey] in the component styles of a theme to change every map.
 *
 * @since 1.0.0
 */
public fun interface MapStyles {
    /**
     * Returns the style of a map.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a map.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MapStyle

    /**
     * Holds the default map styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default map styles: tiles of sixty-four steps of the spacing on the sunken surface, a grid of hairlines
         * in their place while there are none, markers and routes in the accent color, outline icon buttons, a zoom on
         * the standard easing and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: MapStyles = MapStyles(::defaultMapStyle)
    }
}

/**
 * The key of the map styles in the component styles of a theme, named `map`.
 *
 * @since 1.0.0
 */
public val MapStyleKey: StyleKey<MapStyles> = StyleKey(name = "map") { _ -> MapStyles.Default }

/**
 * Returns the map style of the current theme.
 *
 * @return the style that the [MapStyles] registered under [MapStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun mapStyle(): MapStyle = MapStyleKey.current.resolve(theme)
