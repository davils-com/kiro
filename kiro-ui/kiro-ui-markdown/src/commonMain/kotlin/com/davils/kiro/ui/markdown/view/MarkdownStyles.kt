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

package com.davils.kiro.ui.markdown.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.markdown.theme
import com.davils.kiro.ui.markdown.view.internal.defaultMarkdownStyle

/**
 * Resolves the [MarkdownStyle] of a [Markdown] for a theme.
 *
 * Register your own under [MarkdownStyleKey] in the component styles of a theme to change every document.
 *
 * @since 1.0.0
 */
public fun interface MarkdownStyles {
    /**
     * Returns the style of a document.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a document.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MarkdownStyle

    /**
     * Holds the default styles of a document.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a document: the prose, table and checkbox of the theme, and callouts in its status
         * colors.
         *
         * @since 1.0.0
         */
        public val Default: MarkdownStyles = MarkdownStyles(::defaultMarkdownStyle)
    }
}

/**
 * The key of the document styles in the component styles of a theme, named `markdown`.
 *
 * @since 1.0.0
 */
public val MarkdownStyleKey: StyleKey<MarkdownStyles> = StyleKey(name = "markdown") { _ -> MarkdownStyles.Default }

/**
 * Returns the document style of the current theme.
 *
 * @return the style that the [MarkdownStyles] registered under [MarkdownStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun markdownStyle(): MarkdownStyle = MarkdownStyleKey.current.resolve(theme)
