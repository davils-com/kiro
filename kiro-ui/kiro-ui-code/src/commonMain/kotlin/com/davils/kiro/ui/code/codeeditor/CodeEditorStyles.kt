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

package com.davils.kiro.ui.code.codeeditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CodeEditorStyle] of a [CodeEditor] for a theme.
 *
 * Register your own under [CodeEditorStyleKey] in the component styles of a theme to change every code editor.
 *
 * @since 1.0.0
 */
public fun interface CodeEditorStyles {
    /**
     * Returns the style of a code editor.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a code editor.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CodeEditorStyle

    /**
     * Holds the default code editor styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default code editor styles: the default code block with line numbers, a four space indent and the
         * selection colors of the theme.
         *
         * @since 1.0.0
         */
        public val Default: CodeEditorStyles = CodeEditorStyles(::defaultCodeEditorStyle)
    }
}

/**
 * The key of the code editor styles in the component styles of a theme, named `code-editor`.
 *
 * @since 1.0.0
 */
public val CodeEditorStyleKey: StyleKey<CodeEditorStyles> = StyleKey(
    name = "code-editor",
) { _ -> CodeEditorStyles.Default }

/**
 * Returns the code editor style of the current theme.
 *
 * @return the style that the [CodeEditorStyles] registered under [CodeEditorStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun codeEditorStyle(): CodeEditorStyle = CodeEditorStyleKey.current.resolve(theme)
