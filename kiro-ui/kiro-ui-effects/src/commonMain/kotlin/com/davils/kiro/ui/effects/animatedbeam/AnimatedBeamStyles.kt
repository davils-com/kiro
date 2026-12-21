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

package com.davils.kiro.ui.effects.animatedbeam

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [AnimatedBeamStyle] of an [AnimatedBeam] for a theme.
 *
 * Register your own under [AnimatedBeamStyleKey] in the component styles of a theme to change every animated beam.
 *
 * @since 1.0.0
 */
public fun interface AnimatedBeamStyles {
    /**
     * Returns the style of an animated beam.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an animated beam.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): AnimatedBeamStyle

    /**
     * Holds the default animated beam styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default animated beam styles: a thick track in the default stroke color and a beam in the solid accent
         * color that travels the gently curved track in ten long durations at the speed of ambient motion.
         *
         * @since 1.0.0
         */
        public val Default: AnimatedBeamStyles = AnimatedBeamStyles(::defaultAnimatedBeamStyle)
    }
}

/**
 * The key of the animated beam styles in the component styles of a theme, named `animatedBeam`.
 *
 * @since 1.0.0
 */
public val AnimatedBeamStyleKey: StyleKey<AnimatedBeamStyles> = StyleKey(
    name = "animatedBeam",
) { _ -> AnimatedBeamStyles.Default }

/**
 * Returns the animated beam style of the current theme.
 *
 * @return the style that the [AnimatedBeamStyles] registered under [AnimatedBeamStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun animatedBeamStyle(): AnimatedBeamStyle = AnimatedBeamStyleKey.current.resolve(theme)
