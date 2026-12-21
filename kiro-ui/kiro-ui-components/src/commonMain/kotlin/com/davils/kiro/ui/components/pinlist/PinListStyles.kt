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

package com.davils.kiro.ui.components.pinlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [PinListStyle] of a [PinList] for a theme.
 *
 * Register your own under [PinListStyleKey] in the component styles of a theme to change every pin list.
 *
 * @since 1.0.0
 */
public fun interface PinListStyles {
    /**
     * Returns the style of a pin list.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a pin list.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): PinListStyle

    /**
     * Holds the default pin list styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default pin list styles: bordered rows with a ghost button that shows a pin, a soft fill on a pinned row,
         * a row that glides to its place on the spatial spring of the theme and jumps when the motion is reduced, named
         * and announced in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: PinListStyles = PinListStyles(::defaultPinListStyle)
    }
}

/**
 * The key of the pin list styles in the component styles of a theme, named `pin-list`.
 *
 * @since 1.0.0
 */
public val PinListStyleKey: StyleKey<PinListStyles> = StyleKey(name = "pin-list") { _ -> PinListStyles.Default }

/**
 * Returns the pin list style of the current theme.
 *
 * @return the style that the [PinListStyles] registered under [PinListStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun pinListStyle(): PinListStyle = PinListStyleKey.current.resolve(theme)
