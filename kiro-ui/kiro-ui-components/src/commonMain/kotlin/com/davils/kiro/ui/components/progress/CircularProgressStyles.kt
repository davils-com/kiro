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

package com.davils.kiro.ui.components.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CircularProgressStyle] of a [CircularProgress] for a theme.
 *
 * Register your own under [CircularProgressStyleKey] in the component styles of a theme to change every circular
 * progress.
 *
 * @since 1.0.0
 */
public fun interface CircularProgressStyles {
    /**
     * Returns the style of a circular progress.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a circular progress.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CircularProgressStyle

    /**
     * Holds the default circular progress styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default circular progress styles, derived from the sizes, colors, typography and motion of the theme,
         * with round ends.
         *
         * @since 1.0.0
         */
        public val Default: CircularProgressStyles = CircularProgressStyles(::defaultCircularProgressStyle)
    }
}

/**
 * The key of the circular progress styles in the component styles of a theme, named `circular-progress`.
 *
 * @since 1.0.0
 */
public val CircularProgressStyleKey: StyleKey<CircularProgressStyles> = StyleKey(
    name = "circular-progress",
) { _ -> CircularProgressStyles.Default }

/**
 * Returns the circular progress style of the current theme.
 *
 * @return the style that the [CircularProgressStyles] registered under [CircularProgressStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun circularProgressStyle(): CircularProgressStyle = CircularProgressStyleKey.current.resolve(theme)
