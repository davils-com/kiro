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

package com.davils.kiro.ui.components.hint

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [HintStyle] of a [Hint] for a theme.
 *
 * Register your own under [HintStyleKey] in the component styles of a theme to change every hint.
 *
 * @since 1.0.0
 */
public fun interface HintStyles {
    /**
     * Returns the style of a hint.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a hint.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): HintStyle

    /**
     * Holds the default hint styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default hint styles: the tooltip of the theme with a gap in steps of the spacing, keys in the colors of
         * the canvas and a description in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: HintStyles = HintStyles(::defaultHintStyle)
    }
}

/**
 * The key of the hint styles in the component styles of a theme, named `hint`.
 *
 * @since 1.0.0
 */
public val HintStyleKey: StyleKey<HintStyles> = StyleKey(name = "hint") { _ -> HintStyles.Default }

/**
 * Returns the hint style of the current theme.
 *
 * @return the style that the [HintStyles] registered under [HintStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun hintStyle(): HintStyle = HintStyleKey.current.resolve(theme)
