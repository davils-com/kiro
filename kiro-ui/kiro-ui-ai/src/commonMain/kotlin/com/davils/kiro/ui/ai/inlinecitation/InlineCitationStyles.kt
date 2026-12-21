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

package com.davils.kiro.ui.ai.inlinecitation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [InlineCitationStyle] of an [InlineCitation] for a theme.
 *
 * Register your own under [InlineCitationStyleKey] in the component styles of a theme to change every inline citation.
 *
 * @since 1.0.0
 */
public fun interface InlineCitationStyles {
    /**
     * Returns the style of an inline citation.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an inline citation.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): InlineCitationStyle

    /**
     * Holds the default inline citation styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default inline citation styles: a round pill on the soft fill that turns to the hover and pressed fills,
         * and the tooltip of the theme as the card of a source, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: InlineCitationStyles = InlineCitationStyles(::defaultInlineCitationStyle)
    }
}

/**
 * The key of the inline citation styles in the component styles of a theme, named `inline-citation`.
 *
 * @since 1.0.0
 */
public val InlineCitationStyleKey: StyleKey<InlineCitationStyles> = StyleKey(
    name = "inline-citation",
) { _ -> InlineCitationStyles.Default }

/**
 * Returns the inline citation style of the current theme.
 *
 * @return the style that the [InlineCitationStyles] registered under [InlineCitationStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun inlineCitationStyle(): InlineCitationStyle = InlineCitationStyleKey.current.resolve(theme)
