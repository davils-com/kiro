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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [FloatingPanelStyle] of a [FloatingPanel] for a theme.
 *
 * Register your own under [FloatingPanelStyleKey] in the component styles of a theme to change every floating panel.
 *
 * @since 1.0.0
 */
public fun interface FloatingPanelStyles {
    /**
     * Returns the style of a floating panel.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a floating panel.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): FloatingPanelStyle

    /**
     * Holds the default floating panel styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default floating panel styles: a flat surface in the overlay color with a border, a large shadow and a
         * raised header, ghost buttons with the icons of Lucide, sized in steps of the spacing and named in the
         * language of the theme; it jumps when the motion is reduced.
         *
         * @since 1.0.0
         */
        public val Default: FloatingPanelStyles = FloatingPanelStyles(::defaultFloatingPanelStyle)
    }
}

/**
 * The key of the floating panel styles in the component styles of a theme, named `floating-panel`.
 *
 * @since 1.0.0
 */
public val FloatingPanelStyleKey: StyleKey<FloatingPanelStyles> = StyleKey(
    name = "floating-panel",
) { _ -> FloatingPanelStyles.Default }

/**
 * Returns the floating panel style of the current theme.
 *
 * @return the style that the [FloatingPanelStyles] registered under [FloatingPanelStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun floatingPanelStyle(): FloatingPanelStyle = FloatingPanelStyleKey.current.resolve(theme)
