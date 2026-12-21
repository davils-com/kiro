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

package com.davils.kiro.ui.components.linkoverlay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [LinkBoxStyle] of a [LinkBox] for a theme.
 *
 * Register your own under [LinkBoxStyleKey] in the component styles of a theme to change every link box.
 *
 * @since 1.0.0
 */
public fun interface LinkBoxStyles {
    /**
     * Returns the style of a link box.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a link box.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): LinkBoxStyle

    /**
     * Holds the default link box styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default link box styles: a raised surface with a hairline border whose hover and pressed colors come from
         * the fill roles.
         *
         * @since 1.0.0
         */
        public val Default: LinkBoxStyles = LinkBoxStyles(::defaultLinkBoxStyle)
    }
}

/**
 * The key of the link box styles in the component styles of a theme, named `link-box`.
 *
 * @since 1.0.0
 */
public val LinkBoxStyleKey: StyleKey<LinkBoxStyles> = StyleKey(name = "link-box") { _ -> LinkBoxStyles.Default }

/**
 * Returns the link box style of the current theme.
 *
 * @return the style that the [LinkBoxStyles] registered under [LinkBoxStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun linkBoxStyle(): LinkBoxStyle = LinkBoxStyleKey.current.resolve(theme)
