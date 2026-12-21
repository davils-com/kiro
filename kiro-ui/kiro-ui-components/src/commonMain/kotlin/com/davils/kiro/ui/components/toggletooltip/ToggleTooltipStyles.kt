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

package com.davils.kiro.ui.components.toggletooltip

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ToggleTooltipStyle] of a [ToggleTooltip] for a theme.
 *
 * Register your own under [ToggleTooltipStyleKey] in the component styles of a theme to change every toggle tooltip.
 *
 * @since 1.0.0
 */
public fun interface ToggleTooltipStyles {
    /**
     * Returns the style of a toggle tooltip.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a toggle tooltip.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ToggleTooltipStyle

    /**
     * Holds the default toggle tooltip styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default toggle tooltip styles: a panel in the overlay color with a hairline ring, a ghost button with the
         * info icon of Lucide, sized in steps of the spacing and named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ToggleTooltipStyles = ToggleTooltipStyles(::defaultToggleTooltipStyle)
    }
}

/**
 * The key of the toggle tooltip styles in the component styles of a theme, named `toggle-tooltip`.
 *
 * @since 1.0.0
 */
public val ToggleTooltipStyleKey: StyleKey<ToggleTooltipStyles> = StyleKey(
    name = "toggle-tooltip",
) { _ -> ToggleTooltipStyles.Default }

/**
 * Returns the toggle tooltip style of the current theme.
 *
 * @return the style that the [ToggleTooltipStyles] registered under [ToggleTooltipStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun toggleTooltipStyle(): ToggleTooltipStyle = ToggleTooltipStyleKey.current.resolve(theme)
