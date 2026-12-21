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

package com.davils.kiro.ui.media.imagezoom

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [ImageZoomStyle] of an [ImageZoom] for a theme.
 *
 * Register your own under [ImageZoomStyleKey] in the component styles of a theme to change every image zoom.
 *
 * @since 1.0.0
 */
public fun interface ImageZoomStyles {
    /**
     * Returns the style of an image zoom.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an image zoom.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ImageZoomStyle

    /**
     * Holds the default image zoom styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default image zoom styles: a picture with rounded corners and a hairline border that opens over the scrim
         * of the theme with a margin in steps of the spacing and the emphasized motion of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ImageZoomStyles = ImageZoomStyles(::defaultImageZoomStyle)
    }
}

/**
 * The key of the image zoom styles in the component styles of a theme, named `imageZoom`.
 *
 * @since 1.0.0
 */
public val ImageZoomStyleKey: StyleKey<ImageZoomStyles> = StyleKey(name = "imageZoom") { _ -> ImageZoomStyles.Default }

/**
 * Returns the image zoom style of the current theme.
 *
 * @return the style that the [ImageZoomStyles] registered under [ImageZoomStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun imageZoomStyle(): ImageZoomStyle = ImageZoomStyleKey.current.resolve(theme)
