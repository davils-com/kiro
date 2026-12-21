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

package com.davils.kiro.ui.data.treeview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.data.theme

/**
 * Resolves the [TreeViewStyle] of a [TreeView] for a theme.
 *
 * Register your own under [TreeViewStyleKey] in the component styles of a theme to change every tree view.
 *
 * @since 1.0.0
 */
public fun interface TreeViewStyles {
    /**
     * Returns the style of a tree view.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a tree view.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TreeViewStyle

    /**
     * Holds the default tree view styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default tree view styles: compact rows with lines that show their depth, a turning chevron, the chosen
         * rows in the soft accent, the check boxes of the theme and a bordered field for renaming.
         *
         * @since 1.0.0
         */
        public val Default: TreeViewStyles = TreeViewStyles(::defaultTreeViewStyle)
    }
}

/**
 * The key of the tree view styles in the component styles of a theme, named `tree-view`.
 *
 * @since 1.0.0
 */
public val TreeViewStyleKey: StyleKey<TreeViewStyles> = StyleKey(name = "tree-view") { _ -> TreeViewStyles.Default }

/**
 * Returns the tree view style of the current theme.
 *
 * @return the style that the [TreeViewStyles] registered under [TreeViewStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun treeViewStyle(): TreeViewStyle = TreeViewStyleKey.current.resolve(theme)
