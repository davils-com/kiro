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

package com.davils.kiro.ui.code.disclosure

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [DisclosureStyle] of the disclosure rows for a theme.
 *
 * Register your own under [DisclosureStyleKey] in the component styles of a theme to change every disclosure.
 *
 * @since 1.0.0
 */
public fun interface DisclosureStyles {
    /**
     * Returns the style of a disclosure.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a disclosure.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DisclosureStyle

    /**
     * Holds the default disclosure styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default disclosure styles: a row without a fill that takes the hover and pressed fills of the theme, with
         * a chevron in the subtle content color and the transitions of the collapsible of the theme.
         *
         * @since 1.0.0
         */
        public val Default: DisclosureStyles = DisclosureStyles(::defaultDisclosureStyle)
    }
}

/**
 * The key of the disclosure styles in the component styles of a theme, named `code-disclosure`.
 *
 * @since 1.0.0
 */
public val DisclosureStyleKey: StyleKey<DisclosureStyles> = StyleKey(
    name = "code-disclosure",
) { _ -> DisclosureStyles.Default }

/**
 * Returns the disclosure style of the current theme.
 *
 * @return the style that the [DisclosureStyles] registered under [DisclosureStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun disclosureStyle(): DisclosureStyle = DisclosureStyleKey.current.resolve(theme)
