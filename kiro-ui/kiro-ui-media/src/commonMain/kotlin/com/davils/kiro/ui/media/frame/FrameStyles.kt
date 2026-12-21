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

package com.davils.kiro.ui.media.frame

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.media.theme

/**
 * Resolves the [FrameStyle] of a [Frame] for a theme.
 *
 * Register your own under [FrameStyleKey] in the component styles of a theme to change every frame.
 *
 * @since 1.0.0
 */
public fun interface FrameStyles {
    /**
     * Returns the style of a frame.
     *
     * @param theme the theme whose tokens the style follows.
     * @param variant the variant of the frame.
     * @return the style of a frame.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, variant: FrameVariant): FrameStyle

    /**
     * Holds the default frame styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default frame styles: a sunken frame around raised panels with a hairline border, or panels joined by
         * hairlines, with lengths in steps of the spacing.
         *
         * @since 1.0.0
         */
        public val Default: FrameStyles = FrameStyles(::defaultFrameStyle)
    }
}

/**
 * The key of the frame styles in the component styles of a theme, named `frame`.
 *
 * @since 1.0.0
 */
public val FrameStyleKey: StyleKey<FrameStyles> = StyleKey(name = "frame") { _ -> FrameStyles.Default }

/**
 * Returns the frame style of the current theme.
 *
 * @param variant the variant of the frame.
 * @return the style that the [FrameStyles] registered under [FrameStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun frameStyle(variant: FrameVariant = FrameVariant.Default): FrameStyle =
    FrameStyleKey.current.resolve(theme, variant)
