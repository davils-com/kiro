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

package com.davils.kiro.ui.ai.micselector

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [MicSelectorStyle] of a [MicSelector] for a theme.
 *
 * Register your own under [MicSelectorStyleKey] in the component styles of a theme to change every mic selector.
 *
 * @since 1.0.0
 */
public fun interface MicSelectorStyles {
    /**
     * Returns the style of a mic selector.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a mic selector.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MicSelectorStyle

    /**
     * Holds the default mic selector styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of mic selectors: the combobox of the theme and a quiet request for access on the sunken
         * surface, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: MicSelectorStyles = MicSelectorStyles(::defaultMicSelectorStyle)
    }
}

/**
 * The key of the mic selector styles in the component styles of a theme, named `mic-selector`.
 *
 * @since 1.0.0
 */
public val MicSelectorStyleKey: StyleKey<MicSelectorStyles> = StyleKey(
    name = "mic-selector",
) { _ -> MicSelectorStyles.Default }

/**
 * Returns the mic selector style of the current theme.
 *
 * @return the style that the [MicSelectorStyles] registered under [MicSelectorStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun micSelectorStyle(): MicSelectorStyle = MicSelectorStyleKey.current.resolve(Theme.current)
