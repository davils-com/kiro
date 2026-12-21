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

package com.davils.kiro.ui.components.status

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [StatusStyle] of a [Status] for a theme.
 *
 * Register your own under [StatusStyleKey] in the component styles of a theme to change every status.
 *
 * @since 1.0.0
 */
public fun interface StatusStyles {
    /**
     * Returns the style of a status.
     *
     * @param theme the theme whose tokens the style follows.
     * @param tone the tone whose color the dot takes.
     * @param size the size of the dot.
     * @return the style of a status.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, tone: StatusTone, size: StatusSize): StatusStyle

    /**
     * Holds the default status styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default status styles: a round dot in the solid color of its tone, sized in steps of the spacing, that
         * rests when the motion is reduced.
         *
         * @since 1.0.0
         */
        public val Default: StatusStyles = StatusStyles(::defaultStatusStyle)
    }
}

/**
 * The key of the status styles in the component styles of a theme, named `status`.
 *
 * @since 1.0.0
 */
public val StatusStyleKey: StyleKey<StatusStyles> = StyleKey(name = "status") { _ -> StatusStyles.Default }

/**
 * Returns the status style of the current theme.
 *
 * @param tone the tone whose color the dot takes.
 * @param size the size of the dot.
 * @return the style that the [StatusStyles] registered under [StatusStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun statusStyle(tone: StatusTone, size: StatusSize): StatusStyle =
    StatusStyleKey.current.resolve(theme, tone, size)
