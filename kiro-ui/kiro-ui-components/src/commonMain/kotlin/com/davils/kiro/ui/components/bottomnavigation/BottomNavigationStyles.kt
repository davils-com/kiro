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

package com.davils.kiro.ui.components.bottomnavigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [BottomNavigationStyle] of a [BottomNavigation] for a theme.
 *
 * Register your own under [BottomNavigationStyleKey] in the component styles of a theme to change every bottom
 * navigation.
 *
 * @since 1.0.0
 */
public fun interface BottomNavigationStyles {
    /**
     * Returns the style of a bottom navigation.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a bottom navigation.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): BottomNavigationStyle

    /**
     * Holds the default bottom navigation styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default bottom navigation styles: a flat bar with a fine border whose items take their height and their
         * icon from the large control size of the theme, with a tile that slides to the chosen item.
         *
         * @since 1.0.0
         */
        public val Default: BottomNavigationStyles = BottomNavigationStyles(::defaultBottomNavigationStyle)
    }
}

/**
 * The key of the bottom navigation styles in the component styles of a theme, named `bottom-navigation`.
 *
 * @since 1.0.0
 */
public val BottomNavigationStyleKey: StyleKey<BottomNavigationStyles> = StyleKey(
    name = "bottom-navigation",
) { _ -> BottomNavigationStyles.Default }

/**
 * Returns the bottom navigation style of the current theme.
 *
 * @return the style that the [BottomNavigationStyles] registered under [BottomNavigationStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun bottomNavigationStyle(): BottomNavigationStyle = BottomNavigationStyleKey.current.resolve(theme)
