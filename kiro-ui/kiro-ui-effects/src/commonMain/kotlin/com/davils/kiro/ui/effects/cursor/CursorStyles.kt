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

package com.davils.kiro.ui.effects.cursor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.effects.theme

/**
 * Resolves the [CursorStyle] of a [Cursor] for a theme.
 *
 * Register your own under [CursorStyleKey] in the component styles of a theme to change every cursor.
 *
 * @since 1.0.0
 */
public fun interface CursorStyles {
    /**
     * Returns the style of a cursor.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a cursor.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CursorStyle

    /**
     * Holds the default cursor styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default cursor styles: a rounded pointer in the solid accent color with a raised outline, a name tag in
         * the colors of the solid accent that trails on a spring and a message on a raised surface with a hairline.
         *
         * @since 1.0.0
         */
        public val Default: CursorStyles = CursorStyles(::defaultCursorStyle)
    }
}

/**
 * The key of the cursor styles in the component styles of a theme, named `cursor`.
 *
 * @since 1.0.0
 */
public val CursorStyleKey: StyleKey<CursorStyles> = StyleKey(name = "cursor") { _ -> CursorStyles.Default }

/**
 * Returns the cursor style of the current theme.
 *
 * @return the style that the [CursorStyles] registered under [CursorStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun cursorStyle(): CursorStyle = CursorStyleKey.current.resolve(theme)
