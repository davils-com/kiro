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

package com.davils.kiro.ui.effects.tiltmarquee

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [TiltMarqueeStyle] of a [TiltMarquee] for a theme.
 *
 * Register your own under [TiltMarqueeStyleKey] in the component styles of a theme to change every tilt marquee.
 *
 * @since 1.0.0
 */
public fun interface TiltMarqueeStyles {
    /**
     * Returns the style of a tilt marquee.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a tilt marquee.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TiltMarqueeStyle

    /**
     * Holds the default tilt marquee styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default tilt marquee styles: four columns that scroll like the default marquee, four steps of the spacing
         * apart, in a plane tilted back by forty degrees, turned by twenty and grown by half.
         *
         * @since 1.0.0
         */
        public val Default: TiltMarqueeStyles = TiltMarqueeStyles(::defaultTiltMarqueeStyle)
    }
}

/**
 * The key of the tilt marquee styles in the component styles of a theme, named `tiltMarquee`.
 *
 * @since 1.0.0
 */
public val TiltMarqueeStyleKey: StyleKey<TiltMarqueeStyles> = StyleKey(
    name = "tiltMarquee",
) { _ -> TiltMarqueeStyles.Default }

/**
 * Returns the tilt marquee style of the current theme.
 *
 * @return the style that the [TiltMarqueeStyles] registered under [TiltMarqueeStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tiltMarqueeStyle(): TiltMarqueeStyle = TiltMarqueeStyleKey.current.resolve(theme)
