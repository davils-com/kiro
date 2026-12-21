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

package com.davils.kiro.ui.effects.marquee

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [MarqueeStyle] of a [Marquee] for a theme.
 *
 * Register your own under [MarqueeStyleKey] in the component styles of a theme to change every marquee.
 *
 * @since 1.0.0
 */
public fun interface MarqueeStyles {
    /**
     * Returns the style of a marquee.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a marquee.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MarqueeStyle

    /**
     * Holds the default marquee styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default marquee styles: a gap and a speed in steps of the spacing, at the speed of ambient motion,
         * resting while the pointer or the focus is on the marquee.
         *
         * @since 1.0.0
         */
        public val Default: MarqueeStyles = MarqueeStyles(::defaultMarqueeStyle)
    }
}

/**
 * The key of the marquee styles in the component styles of a theme, named `marquee`.
 *
 * @since 1.0.0
 */
public val MarqueeStyleKey: StyleKey<MarqueeStyles> = StyleKey(name = "marquee") { _ -> MarqueeStyles.Default }

/**
 * Returns the marquee style of the current theme.
 *
 * @return the style that the [MarqueeStyles] registered under [MarqueeStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun marqueeStyle(): MarqueeStyle = MarqueeStyleKey.current.resolve(theme)
