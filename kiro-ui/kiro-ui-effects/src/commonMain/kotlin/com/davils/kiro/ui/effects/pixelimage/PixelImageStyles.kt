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

package com.davils.kiro.ui.effects.pixelimage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [PixelImageStyle] of a [PixelImage] for a theme.
 *
 * Register your own under [PixelImageStyleKey] in the component styles of a theme to change every pixel image.
 *
 * @since 1.0.0
 */
public fun interface PixelImageStyles {
    /**
     * Returns the style of a pixel image.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a pixel image.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): PixelImageStyle

    /**
     * Holds the default pixel image styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default pixel image styles: a grid of twelve columns and eight rows whose blocks appear in a random order
         * over four long durations, covered until then in the soft fill color.
         *
         * @since 1.0.0
         */
        public val Default: PixelImageStyles = PixelImageStyles(::defaultPixelImageStyle)
    }
}

/**
 * The key of the pixel image styles in the component styles of a theme, named `pixelImage`.
 *
 * @since 1.0.0
 */
public val PixelImageStyleKey: StyleKey<PixelImageStyles> = StyleKey(
    name = "pixelImage",
) { _ -> PixelImageStyles.Default }

/**
 * Returns the pixel image style of the current theme.
 *
 * @return the style that the [PixelImageStyles] registered under [PixelImageStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun pixelImageStyle(): PixelImageStyle = PixelImageStyleKey.current.resolve(theme)
