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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TagsInputStyle] of a [TagsInput] for a theme.
 *
 * Register your own under [TagsInputStyleKey] in the component styles of a theme to change every tags input.
 *
 * @since 1.0.0
 */
public fun interface TagsInputStyles {
    /**
     * Returns the style of a tags input.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a tags input.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TagsInputStyle

    /**
     * Holds the default tags input styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default tags input styles: a bordered field in the medium control size of the theme with the colors of an
         * input, tags on the soft fill that take the accent while the keys highlight them, and texts in the language of
         * the theme.
         *
         * @since 1.0.0
         */
        public val Default: TagsInputStyles = TagsInputStyles(::defaultTagsInputStyle)
    }
}

/**
 * The key of the tags input styles in the component styles of a theme, named `tags-input`.
 *
 * @since 1.0.0
 */
public val TagsInputStyleKey: StyleKey<TagsInputStyles> = StyleKey(name = "tags-input") { _ -> TagsInputStyles.Default }

/**
 * Returns the tags input style of the current theme.
 *
 * @return the style that the [TagsInputStyles] registered under [TagsInputStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun tagsInputStyle(): TagsInputStyle = TagsInputStyleKey.current.resolve(theme)
