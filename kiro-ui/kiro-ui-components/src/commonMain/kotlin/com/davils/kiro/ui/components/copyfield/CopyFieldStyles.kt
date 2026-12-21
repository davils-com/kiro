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

package com.davils.kiro.ui.components.copyfield

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CopyFieldStyle] of a [CopyField] for a theme.
 *
 * Register your own under [CopyFieldStyleKey] in the component styles of a theme to change every copy field.
 *
 * @since 1.0.0
 */
public fun interface CopyFieldStyles {
    /**
     * Returns the style of a copy field.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a copy field.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CopyFieldStyle

    /**
     * Holds the default copy field styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default copy field styles: a bordered field in the medium control size of the theme with the colors of an
         * input, a subtle label and the copy button of the theme in its smallest size.
         *
         * @since 1.0.0
         */
        public val Default: CopyFieldStyles = CopyFieldStyles(::defaultCopyFieldStyle)
    }
}

/**
 * The key of the copy field styles in the component styles of a theme, named `copy-field`.
 *
 * @since 1.0.0
 */
public val CopyFieldStyleKey: StyleKey<CopyFieldStyles> = StyleKey(name = "copy-field") { _ -> CopyFieldStyles.Default }

/**
 * Returns the copy field style of the current theme.
 *
 * @return the style that the [CopyFieldStyles] registered under [CopyFieldStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun copyFieldStyle(): CopyFieldStyle = CopyFieldStyleKey.current.resolve(theme)
