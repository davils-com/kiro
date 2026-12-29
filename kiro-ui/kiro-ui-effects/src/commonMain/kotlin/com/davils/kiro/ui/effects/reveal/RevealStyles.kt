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

package com.davils.kiro.ui.effects.reveal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

private const val EDGE_STEPS: Float = 12f

/**
 * Resolves the [RevealStyle] of a [Reveal] for a theme.
 *
 * Register your own under [RevealStyleKey] in the component styles of a theme to change every reveal.
 *
 * @since 1.0.0
 */
public fun interface RevealStyles {
    /**
     * Returns the style of a reveal.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a reveal.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): RevealStyle

    /**
     * Holds the default reveal styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default reveal styles: a circle with a soft edge that takes twice the long duration of the theme.
         *
         * @since 1.0.0
         */
        public val Default: RevealStyles = RevealStyles(::defaultRevealStyle)
    }
}

/**
 * The key of the reveal styles in the component styles of a theme, named `reveal`.
 *
 * @since 1.0.0
 */
public val RevealStyleKey: StyleKey<RevealStyles> = StyleKey(name = "reveal") { _ -> RevealStyles.Default }

/**
 * Returns the reveal style of the current theme.
 *
 * @return the style that the [RevealStyles] registered under [RevealStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun revealStyle(): RevealStyle = RevealStyleKey.current.resolve(theme)

internal fun defaultRevealStyle(theme: Theme): RevealStyle = RevealStyle(
    duration = theme.motion.durations.long * 2,
    easing = theme.motion.easings.standard,
    edge = theme.spacing(steps = EDGE_STEPS),
)
