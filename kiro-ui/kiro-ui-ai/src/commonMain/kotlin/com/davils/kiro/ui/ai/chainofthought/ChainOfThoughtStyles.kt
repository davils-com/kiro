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

package com.davils.kiro.ui.ai.chainofthought

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ChainOfThoughtStyle] of a [ChainOfThought] for a theme.
 *
 * Register your own under [ChainOfThoughtStyleKey] in the component styles of a theme to change every chain of thought.
 *
 * @since 1.0.0
 */
public fun interface ChainOfThoughtStyles {
    /**
     * Returns the style of a chain of thought.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a chain of thought.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ChainOfThoughtStyle

    /**
     * Holds the default chain of thought styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a chain of thought: a quiet header with a light bulb, steps whose icons are joined by a
         * hairline, the step that goes on in the strong content color and results as secondary badges, named in the
         * language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ChainOfThoughtStyles = ChainOfThoughtStyles(::defaultChainOfThoughtStyle)
    }
}

/**
 * The key of the chain of thought styles in the component styles of a theme, named `chain-of-thought`.
 *
 * @since 1.0.0
 */
public val ChainOfThoughtStyleKey: StyleKey<ChainOfThoughtStyles> = StyleKey(
    name = "chain-of-thought",
) { _ -> ChainOfThoughtStyles.Default }

/**
 * Returns the chain of thought style of the current theme.
 *
 * @return the style that the [ChainOfThoughtStyles] registered under [ChainOfThoughtStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun chainOfThoughtStyle(): ChainOfThoughtStyle = ChainOfThoughtStyleKey.current.resolve(theme)
