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

package com.davils.kiro.ui.components.editable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [EditableStyle] of an [Editable] for a theme.
 *
 * Register your own under [EditableStyleKey] in the component styles of a theme to change every editable.
 *
 * @since 1.0.0
 */
public fun interface EditableStyles {
    /**
     * Returns the style of an editable.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the text.
     * @return the style of an editable.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: EditableSize): EditableStyle

    /**
     * Holds the default editable styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default editable styles: a text in a control size of the theme that shows the hover fill under the
         * pointer and becomes a bordered input with the colors of a field, with ghost icon buttons named in the
         * language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: EditableStyles = EditableStyles(::defaultEditableStyle)
    }
}

/**
 * The key of the editable styles in the component styles of a theme, named `editable`.
 *
 * @since 1.0.0
 */
public val EditableStyleKey: StyleKey<EditableStyles> = StyleKey(name = "editable") { _ -> EditableStyles.Default }

/**
 * Returns the editable style of the current theme.
 *
 * @param size the size of the text.
 * @return the style that the [EditableStyles] registered under [EditableStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun editableStyle(size: EditableSize = EditableSize.Default): EditableStyle =
    EditableStyleKey.current.resolve(theme, size)
