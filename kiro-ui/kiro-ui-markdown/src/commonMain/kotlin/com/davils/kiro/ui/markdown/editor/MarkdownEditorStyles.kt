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

package com.davils.kiro.ui.markdown.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.markdown.editor.internal.defaultMarkdownEditorStyle
import com.davils.kiro.ui.markdown.theme

/**
 * Resolves the [MarkdownEditorStyle] of a [MarkdownEditor] for a theme.
 *
 * Register your own under [MarkdownEditorStyleKey] in the component styles of a theme to change every editor.
 *
 * @since 1.0.0
 */
public fun interface MarkdownEditorStyles {
    /**
     * Returns the style of an editor.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an editor.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MarkdownEditorStyle

    /**
     * Holds the default styles of an editor.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of an editor: the code editor and the Markdown of the theme, side by side at one height.
         *
         * @since 1.0.0
         */
        public val Default: MarkdownEditorStyles = MarkdownEditorStyles(::defaultMarkdownEditorStyle)
    }
}

/**
 * The key of the editor styles in the component styles of a theme, named `markdown-editor`.
 *
 * @since 1.0.0
 */
public val MarkdownEditorStyleKey: StyleKey<MarkdownEditorStyles> =
    StyleKey(name = "markdown-editor") { _ -> MarkdownEditorStyles.Default }

/**
 * Returns the editor style of the current theme.
 *
 * @return the style that the [MarkdownEditorStyles] registered under [MarkdownEditorStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun markdownEditorStyle(): MarkdownEditorStyle = MarkdownEditorStyleKey.current.resolve(theme)
