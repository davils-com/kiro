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
 * Resolves the [CopyButtonStyle] of a [CopyButton] for a theme.
 *
 * Register your own under [CopyButtonStyleKey] in the component styles of a theme to change every copy button.
 *
 * @since 1.0.0
 */
public fun interface CopyButtonStyles {
    /**
     * Returns the style of a copy button.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a copy button.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CopyButtonStyle

    /**
     * Holds the default copy button styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default copy button styles: a small ghost icon button of the theme with the copy icon of Lucide, a check
         * in the success color after a copy and a cross in the critical color after a refusal, named in the language of
         * the theme.
         *
         * @since 1.0.0
         */
        public val Default: CopyButtonStyles = CopyButtonStyles(::defaultCopyButtonStyle)
    }
}

/**
 * The key of the copy button styles in the component styles of a theme, named `copy-button`.
 *
 * @since 1.0.0
 */
public val CopyButtonStyleKey: StyleKey<CopyButtonStyles> = StyleKey(
    name = "copy-button",
) { _ -> CopyButtonStyles.Default }

/**
 * Returns the copy button style of the current theme.
 *
 * @return the style that the [CopyButtonStyles] registered under [CopyButtonStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun copyButtonStyle(): CopyButtonStyle = CopyButtonStyleKey.current.resolve(theme)
