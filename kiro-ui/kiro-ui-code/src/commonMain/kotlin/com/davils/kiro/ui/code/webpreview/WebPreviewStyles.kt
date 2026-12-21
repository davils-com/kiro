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

package com.davils.kiro.ui.code.webpreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [WebPreviewStyle] of a [WebPreview] for a theme.
 *
 * Register your own under [WebPreviewStyleKey] in the component styles of a theme to change every web preview.
 *
 * @since 1.0.0
 */
public fun interface WebPreviewStyles {
    /**
     * Returns the style of a web preview.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a web preview.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): WebPreviewStyle

    /**
     * Holds the default web preview styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default web preview styles: a frame with a hairline border, a toolbar on a muted surface with ghost
         * buttons and an address field, and texts in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: WebPreviewStyles = WebPreviewStyles(::defaultWebPreviewStyle)
    }
}

/**
 * The key of the web preview styles in the component styles of a theme, named `web-preview`.
 *
 * @since 1.0.0
 */
public val WebPreviewStyleKey: StyleKey<WebPreviewStyles> = StyleKey(
    name = "web-preview",
) { _ -> WebPreviewStyles.Default }

/**
 * Returns the web preview style of the current theme.
 *
 * @return the style that the [WebPreviewStyles] registered under [WebPreviewStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun webPreviewStyle(): WebPreviewStyle = WebPreviewStyleKey.current.resolve(theme)
