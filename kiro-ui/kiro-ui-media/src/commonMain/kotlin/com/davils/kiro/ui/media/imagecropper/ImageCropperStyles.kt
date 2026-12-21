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

package com.davils.kiro.ui.media.imagecropper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [ImageCropperStyle] of an [ImageCropper] for a theme.
 *
 * Register your own under [ImageCropperStyleKey] in the component styles of a theme to change every image cropper.
 *
 * @since 1.0.0
 */
public fun interface ImageCropperStyles {
    /**
     * Returns the style of an image cropper.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an image cropper.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ImageCropperStyle

    /**
     * Holds the default image cropper styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default image cropper styles: the picture on the sunken surface, the scrim of the theme outside the crop
         * area, a frame with thirds and corner squares in the knob color and lengths from the borders and the spacing.
         *
         * @since 1.0.0
         */
        public val Default: ImageCropperStyles = ImageCropperStyles(::defaultImageCropperStyle)
    }
}

/**
 * The key of the image cropper styles in the component styles of a theme, named `imageCropper`.
 *
 * @since 1.0.0
 */
public val ImageCropperStyleKey: StyleKey<ImageCropperStyles> = StyleKey(
    name = "imageCropper",
) { _ -> ImageCropperStyles.Default }

/**
 * Returns the image cropper style of the current theme.
 *
 * @return the style that the [ImageCropperStyles] registered under [ImageCropperStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun imageCropperStyle(): ImageCropperStyle = ImageCropperStyleKey.current.resolve(theme)
