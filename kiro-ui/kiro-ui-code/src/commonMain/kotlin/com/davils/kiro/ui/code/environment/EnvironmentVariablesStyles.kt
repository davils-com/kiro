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

package com.davils.kiro.ui.code.environment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [EnvironmentVariablesStyle] of [EnvironmentVariables] for a theme.
 *
 * Register your own under [EnvironmentVariablesStyleKey] in the component styles of a theme to change every environment
 * variables list.
 *
 * @since 1.0.0
 */
public fun interface EnvironmentVariablesStyles {
    /**
     * Returns the style of an environment variables list.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an environment variables list.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): EnvironmentVariablesStyle

    /**
     * Holds the default environment variables list styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default environment variables styles: a raised card with a hairline border, names and values in the
         * monospaced font, values hidden behind a mask of a fixed length and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: EnvironmentVariablesStyles = EnvironmentVariablesStyles(::defaultEnvironmentStyle)
    }
}

/**
 * The key of the environment variables list styles in the component styles of a theme, named `environment-variables`.
 *
 * @since 1.0.0
 */
public val EnvironmentVariablesStyleKey: StyleKey<EnvironmentVariablesStyles> = StyleKey(
    name = "environment-variables",
) { _ -> EnvironmentVariablesStyles.Default }

/**
 * Returns the environment variables list style of the current theme.
 *
 * @return the style that the [EnvironmentVariablesStyles] registered under [EnvironmentVariablesStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun environmentVariablesStyle(): EnvironmentVariablesStyle = EnvironmentVariablesStyleKey.current.resolve(theme)
