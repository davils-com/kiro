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

package com.davils.kiro.ui.effects.tiltpin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [TiltPinStyle] of a [TiltPin] for a theme.
 *
 * Register your own under [TiltPinStyleKey] in the component styles of a theme to change every tilt pin.
 *
 * @since 1.0.0
 */
public fun interface TiltPinStyles {
    /**
     * Returns the style of a tilt pin.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a tilt pin.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TiltPinStyle

    /**
     * Holds the default tilt pin styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default tilt pin styles: the content tilts back by thirty degrees and shrinks a little while a pin with a
         * strong line and a label in the strong content color rises by twelve steps of the spacing on the spatial
         * spring.
         *
         * @since 1.0.0
         */
        public val Default: TiltPinStyles = TiltPinStyles(::defaultTiltPinStyle)
    }
}

/**
 * The key of the tilt pin styles in the component styles of a theme, named `tiltPin`.
 *
 * @since 1.0.0
 */
public val TiltPinStyleKey: StyleKey<TiltPinStyles> = StyleKey(name = "tiltPin") { _ -> TiltPinStyles.Default }

/**
 * Returns the tilt pin style of the current theme.
 *
 * @return the style that the [TiltPinStyles] registered under [TiltPinStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tiltPinStyle(): TiltPinStyle = TiltPinStyleKey.current.resolve(theme)
