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

package com.davils.kiro.ui.ai.generatedimage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [GeneratedImageStyle] of a [GeneratedImage] for a theme.
 *
 * Register your own under [GeneratedImageStyleKey] in the component styles of a theme to change every generated image.
 *
 * @since 1.0.0
 */
public fun interface GeneratedImageStyles {
    /**
     * Returns the style of a generated image.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a generated image.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): GeneratedImageStyle

    /**
     * Holds the default generated image styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of generated images: a frame with rounded corners and a hairline, a calm placeholder in
         * the soft fill of the theme while the picture is generated, and a row of actions below.
         *
         * @since 1.0.0
         */
        public val Default: GeneratedImageStyles = GeneratedImageStyles(::defaultGeneratedImageStyle)
    }
}

/**
 * The key of the generated image styles in the component styles of a theme, named `generated-image`.
 *
 * @since 1.0.0
 */
public val GeneratedImageStyleKey: StyleKey<GeneratedImageStyles> = StyleKey(
    name = "generated-image",
) { _ -> GeneratedImageStyles.Default }

/**
 * Returns the generated image style of the current theme.
 *
 * @return the style that the [GeneratedImageStyles] registered under [GeneratedImageStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun generatedImageStyle(): GeneratedImageStyle = GeneratedImageStyleKey.current.resolve(Theme.current)
