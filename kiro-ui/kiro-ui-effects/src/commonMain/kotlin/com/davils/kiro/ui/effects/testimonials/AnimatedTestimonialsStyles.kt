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

package com.davils.kiro.ui.effects.testimonials

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [AnimatedTestimonialsStyle] of an [AnimatedTestimonials] for a theme.
 *
 * Register your own under [AnimatedTestimonialsStyleKey] in the component styles of a theme to change every animated
 * testimonials.
 *
 * @since 1.0.0
 */
public fun interface AnimatedTestimonialsStyles {
    /**
     * Returns the style of an animated testimonials.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an animated testimonials.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): AnimatedTestimonialsStyle

    /**
     * Holds the default animated testimonials styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default animated testimonials styles: a stack of pictures with the third extra large radius that shuffles
         * on the spatial spring, a quote whose words appear one stagger step after another, a new testimonial every
         * fifteen long durations at the speed of ambient motion, outline icon buttons and texts in the language of the
         * theme.
         *
         * @since 1.0.0
         */
        public val Default: AnimatedTestimonialsStyles = AnimatedTestimonialsStyles(::defaultTestimonialsStyle)
    }
}

/**
 * The key of the animated testimonials styles in the component styles of a theme, named `animatedTestimonials`.
 *
 * @since 1.0.0
 */
public val AnimatedTestimonialsStyleKey: StyleKey<AnimatedTestimonialsStyles> = StyleKey(
    name = "animatedTestimonials",
) { _ -> AnimatedTestimonialsStyles.Default }

/**
 * Returns the animated testimonials style of the current theme.
 *
 * @return the style that the [AnimatedTestimonialsStyles] registered under [AnimatedTestimonialsStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun animatedTestimonialsStyle(): AnimatedTestimonialsStyle = AnimatedTestimonialsStyleKey.current.resolve(theme)
