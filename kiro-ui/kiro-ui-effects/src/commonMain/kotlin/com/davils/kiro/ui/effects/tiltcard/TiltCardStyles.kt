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

package com.davils.kiro.ui.effects.tiltcard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [TiltCardStyle] of a [TiltCard] for a theme.
 *
 * Register your own under [TiltCardStyleKey] in the component styles of a theme to change every tilt card.
 *
 * @since 1.0.0
 */
public fun interface TiltCardStyles {
    /**
     * Returns the style of a tilt card.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a tilt card.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TiltCardStyle

    /**
     * Holds the default tilt card styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default tilt card styles: the default card of the theme, turned by up to ten degrees towards the pointer
         * and back on the spatial spring.
         *
         * @since 1.0.0
         */
        public val Default: TiltCardStyles = TiltCardStyles(::defaultTiltCardStyle)
    }
}

/**
 * The key of the tilt card styles in the component styles of a theme, named `tiltCard`.
 *
 * @since 1.0.0
 */
public val TiltCardStyleKey: StyleKey<TiltCardStyles> = StyleKey(name = "tiltCard") { _ -> TiltCardStyles.Default }

/**
 * Returns the tilt card style of the current theme.
 *
 * @return the style that the [TiltCardStyles] registered under [TiltCardStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tiltCardStyle(): TiltCardStyle = TiltCardStyleKey.current.resolve(theme)
