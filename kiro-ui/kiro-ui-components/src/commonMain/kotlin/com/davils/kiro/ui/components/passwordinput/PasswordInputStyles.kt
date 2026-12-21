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

package com.davils.kiro.ui.components.passwordinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [PasswordInputStyle] of a [PasswordInput] for a theme.
 *
 * Register your own under [PasswordInputStyleKey] in the component styles of a theme to change every password input.
 *
 * @since 1.0.0
 */
public fun interface PasswordInputStyles {
    /**
     * Returns the style of a password input.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a password input.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): PasswordInputStyle

    /**
     * Holds the default password input styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default password input styles: the input group of the theme with a ghost button that shows an eye, named
         * in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: PasswordInputStyles = PasswordInputStyles(::defaultPasswordInputStyle)
    }
}

/**
 * The key of the password input styles in the component styles of a theme, named `password-input`.
 *
 * @since 1.0.0
 */
public val PasswordInputStyleKey: StyleKey<PasswordInputStyles> = StyleKey(
    name = "password-input",
) { _ -> PasswordInputStyles.Default }

/**
 * Returns the password input style of the current theme.
 *
 * @return the style that the [PasswordInputStyles] registered under [PasswordInputStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun passwordInputStyle(): PasswordInputStyle = PasswordInputStyleKey.current.resolve(theme)
