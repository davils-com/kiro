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

package com.davils.kiro.ui.effects.animatedcursor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [AnimatedCursorStyle] of an [AnimatedCursor] for a theme.
 *
 * Register your own under [AnimatedCursorStyleKey] in the component styles of a theme to change every animated cursor.
 *
 * @since 1.0.0
 */
public fun interface AnimatedCursorStyles {
    /**
     * Returns the style of an animated cursor.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an animated cursor.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): AnimatedCursorStyle

    /**
     * Holds the default animated cursor styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default animated cursor styles: a pointer in the solid accent color with a raised outline, a label in the
         * colors of the solid accent, and a journey of four long durations to every stop with a pause of three at it,
         * at the speed of ambient motion.
         *
         * @since 1.0.0
         */
        public val Default: AnimatedCursorStyles = AnimatedCursorStyles(::defaultAnimatedCursorStyle)
    }
}

/**
 * The key of the animated cursor styles in the component styles of a theme, named `animatedCursor`.
 *
 * @since 1.0.0
 */
public val AnimatedCursorStyleKey: StyleKey<AnimatedCursorStyles> = StyleKey(
    name = "animatedCursor",
) { _ -> AnimatedCursorStyles.Default }

/**
 * Returns the animated cursor style of the current theme.
 *
 * @return the style that the [AnimatedCursorStyles] registered under [AnimatedCursorStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun animatedCursorStyle(): AnimatedCursorStyle = AnimatedCursorStyleKey.current.resolve(theme)
