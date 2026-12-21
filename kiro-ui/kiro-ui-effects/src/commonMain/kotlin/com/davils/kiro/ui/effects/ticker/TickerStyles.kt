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

package com.davils.kiro.ui.effects.ticker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [TickerStyle] of a [Ticker] for a theme.
 *
 * Register your own under [TickerStyleKey] in the component styles of a theme to change every ticker.
 *
 * @since 1.0.0
 */
public fun interface TickerStyles {
    /**
     * Returns the style of a ticker.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a ticker.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TickerStyle

    /**
     * Holds the default ticker styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default ticker styles: small tabular figures, the success color for a price that rose and the critical
         * color for one that fell, digits that roll with the emphasized easing and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: TickerStyles = TickerStyles(::defaultTickerStyle)
    }
}

/**
 * The key of the ticker styles in the component styles of a theme, named `ticker`.
 *
 * @since 1.0.0
 */
public val TickerStyleKey: StyleKey<TickerStyles> = StyleKey(name = "ticker") { _ -> TickerStyles.Default }

/**
 * Returns the ticker style of the current theme.
 *
 * @return the style that the [TickerStyles] registered under [TickerStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tickerStyle(): TickerStyle = TickerStyleKey.current.resolve(theme)
