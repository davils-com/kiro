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

package com.davils.kiro.ui.code.highlight

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [HighlightStyle] of code for a theme.
 *
 * Register your own under [HighlightStyleKey] in the component styles of a theme to change all highlighted code.
 *
 * @since 1.0.0
 */
public fun interface HighlightStyles {
    /**
     * Returns the style of highlighted code.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of highlighted code.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): HighlightStyle

    /**
     * Holds the default highlight styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default highlight styles: the content colors of the accent and of the statuses, which stay readable on
         * every surface of the theme, and subtle comments.
         *
         * @since 1.0.0
         */
        public val Default: HighlightStyles = HighlightStyles(::defaultHighlightStyle)
    }
}

/**
 * The key of the highlight styles in the component styles of a theme, named `code-highlight`.
 *
 * @since 1.0.0
 */
public val HighlightStyleKey: StyleKey<HighlightStyles> = StyleKey(name = "code-highlight") { _ ->
    HighlightStyles.Default
}

/**
 * Returns the highlight style of the current theme.
 *
 * @return the style that the [HighlightStyles] registered under [HighlightStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun highlightStyle(): HighlightStyle = HighlightStyleKey.current.resolve(theme)

private fun defaultHighlightStyle(theme: Theme): HighlightStyle {
    val colors = theme.colors
    val accent = SpanStyle(color = colors.accent.content)
    val success = SpanStyle(color = colors.status.success.content)
    val warning = SpanStyle(color = colors.status.warning.content)
    val info = SpanStyle(color = colors.status.info.content)
    return HighlightStyle(
        mapOf(
            TokenKind.Comment to SpanStyle(color = colors.content.subtle),
            TokenKind.Text to success,
            TokenKind.Number to warning,
            TokenKind.Keyword to accent,
            TokenKind.Type to info,
            TokenKind.Annotation to warning,
            TokenKind.Property to info,
            TokenKind.Tag to accent,
            TokenKind.Heading to accent.copy(fontWeight = FontWeight.SemiBold),
            TokenKind.Added to success,
            TokenKind.Removed to SpanStyle(color = colors.status.critical.content),
        ),
    )
}
