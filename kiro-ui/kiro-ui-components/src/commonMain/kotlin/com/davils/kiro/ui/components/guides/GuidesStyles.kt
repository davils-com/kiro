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

package com.davils.kiro.ui.components.guides

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [GuidesStyle] of a [Guides] for a theme.
 *
 * Register your own under [GuidesStyleKey] in the component styles of a theme to change every guides.
 *
 * @since 1.0.0
 */
public fun interface GuidesStyles {
    /**
     * Returns the style of a guides.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a guides.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): GuidesStyle

    /**
     * Holds the default guides styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default guides styles: twelve columns with hatched gutters, hairlines in the stroke colors and a plus at
         * each corner.
         *
         * @since 1.0.0
         */
        public val Default: GuidesStyles = GuidesStyles(::defaultGuidesStyle)
    }
}

/**
 * The key of the guides styles in the component styles of a theme, named `guides`.
 *
 * @since 1.0.0
 */
public val GuidesStyleKey: StyleKey<GuidesStyles> = StyleKey(name = "guides") { _ -> GuidesStyles.Default }

/**
 * Returns the guides style of the current theme.
 *
 * @return the style that the [GuidesStyles] registered under [GuidesStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun guidesStyle(): GuidesStyle = GuidesStyleKey.current.resolve(theme)
