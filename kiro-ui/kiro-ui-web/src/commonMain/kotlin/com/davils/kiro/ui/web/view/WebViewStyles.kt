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

package com.davils.kiro.ui.web.view

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.RectangleShape
import com.davils.kiro.ui.components.progress.ProgressStyles
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.GlobeX
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.web.theme

/**
 * Chooses the look of a [WebView] from the tokens of the theme.
 *
 * @since 1.0.0
 */
public fun interface WebViewStyles {
    /**
     * Returns the style of a web view.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a web view.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): WebViewStyle

    /**
     * Holds the default styles of a web view.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a web view: a page with a quiet border and rounded corners.
         *
         * @since 1.0.0
         */
        public val Default: WebViewStyles = WebViewStyles(::defaultWebViewStyle)
    }
}

/**
 * The key under which a theme holds the [WebViewStyles].
 *
 * @since 1.0.0
 */
public val WebViewStyleKey: StyleKey<WebViewStyles> = StyleKey(name = "webView") { _ -> WebViewStyles.Default }

/**
 * Returns the style that the current theme gives a [WebView].
 *
 * @return the style of a web view.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun webViewStyle(): WebViewStyle = WebViewStyleKey.current.resolve(theme)

private fun defaultWebViewStyle(theme: Theme): WebViewStyle {
    val colors = theme.colors
    val progress = ProgressStyles.Default.resolve(theme)
    return WebViewStyle(
        container = colors.surface.raised,
        shape = RoundedCornerShape(theme.radii.lg),
        border = Border(width = theme.borders.thin, color = colors.stroke.strong),
        focusBorder = Border(width = theme.borders.thick, color = colors.stroke.focus),
        progress = progress.copy(trackShape = RectangleShape),
        failureIcon = Lucide.GlobeX,
    )
}
