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

package com.davils.kiro.ui.effects.motionhighlight

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [MotionHighlightStyle] of a [MotionHighlight] for a theme.
 *
 * Register your own under [MotionHighlightStyleKey] in the component styles of a theme to change every motion
 * highlight.
 *
 * @since 1.0.0
 */
public fun interface MotionHighlightStyles {
    /**
     * Returns the style of a motion highlight.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a motion highlight.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MotionHighlightStyle

    /**
     * Holds the default motion highlight styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default motion highlight styles: the hover fill with the medium radius, moving on the leading spring of
         * the indicators, with the focus ring of the theme around an item the keyboard is on.
         *
         * @since 1.0.0
         */
        public val Default: MotionHighlightStyles = MotionHighlightStyles(::defaultMotionHighlightStyle)
    }
}

/**
 * The key of the motion highlight styles in the component styles of a theme, named `motionHighlight`.
 *
 * @since 1.0.0
 */
public val MotionHighlightStyleKey: StyleKey<MotionHighlightStyles> = StyleKey(
    name = "motionHighlight",
) { _ -> MotionHighlightStyles.Default }

/**
 * Returns the motion highlight style of the current theme.
 *
 * @return the style that the [MotionHighlightStyles] registered under [MotionHighlightStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun motionHighlightStyle(): MotionHighlightStyle = MotionHighlightStyleKey.current.resolve(theme)
