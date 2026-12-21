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

package com.davils.kiro.ui.components.rating

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [RatingStyle] of a [Rating] for a theme.
 *
 * Register your own under [RatingStyleKey] in the component styles of a theme to change every rating.
 *
 * @since 1.0.0
 */
public fun interface RatingStyles {
    /**
     * Returns the style of a rating.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the stars.
     * @return the style of a rating.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: RatingSize): RatingStyle

    /**
     * Holds the default rating styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default rating styles: the star of Lucide, outlined and filled, sized in steps of the spacing, in the
         * warning color, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: RatingStyles = RatingStyles(::defaultRatingStyle)
    }
}

/**
 * The key of the rating styles in the component styles of a theme, named `rating`.
 *
 * @since 1.0.0
 */
public val RatingStyleKey: StyleKey<RatingStyles> = StyleKey(name = "rating") { _ -> RatingStyles.Default }

/**
 * Returns the rating style of the current theme.
 *
 * @param size the size of the stars.
 * @return the style that the [RatingStyles] registered under [RatingStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun ratingStyle(size: RatingSize = RatingSize.Default): RatingStyle = RatingStyleKey.current.resolve(theme, size)
