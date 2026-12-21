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

package com.davils.kiro.ui.data.filetree

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.data.theme

/**
 * Resolves the [FileTreeStyle] of a [FileTree] for a theme.
 *
 * Register your own under [FileTreeStyleKey] in the component styles of a theme to change every file tree.
 *
 * @since 1.0.0
 */
public fun interface FileTreeStyles {
    /**
     * Returns the style of a file tree.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a file tree.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): FileTreeStyle

    /**
     * Holds the default file tree styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default file tree styles: compact rows with lines that show their depth, a turning chevron, subtle icons
         * of folders and files, the chosen file in the soft accent and the letters of a status in the colors of the
         * status roles.
         *
         * @since 1.0.0
         */
        public val Default: FileTreeStyles = FileTreeStyles(::defaultFileTreeStyle)
    }
}

/**
 * The key of the file tree styles in the component styles of a theme, named `file-tree`.
 *
 * @since 1.0.0
 */
public val FileTreeStyleKey: StyleKey<FileTreeStyles> = StyleKey(name = "file-tree") { _ -> FileTreeStyles.Default }

/**
 * Returns the file tree style of the current theme.
 *
 * @return the style that the [FileTreeStyles] registered under [FileTreeStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun fileTreeStyle(): FileTreeStyle = FileTreeStyleKey.current.resolve(theme)
