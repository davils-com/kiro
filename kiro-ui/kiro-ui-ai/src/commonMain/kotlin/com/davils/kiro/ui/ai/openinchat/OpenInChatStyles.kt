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

package com.davils.kiro.ui.ai.openinchat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [OpenInChatStyle] of an [OpenInChat] for a theme.
 *
 * Register your own under [OpenInChatStyleKey] in the component styles of a theme to change every open in chat menu.
 *
 * @since 1.0.0
 */
public fun interface OpenInChatStyles {
    /**
     * Returns the style of an open in chat menu.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an open in chat menu.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): OpenInChatStyle

    /**
     * Holds the default open in chat menu styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default open in chat styles: a small outlined button with the chevron of Lucide, the menu of the theme
         * and the copy icon of Lucide, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: OpenInChatStyles = OpenInChatStyles(::defaultOpenInChatStyle)
    }
}

/**
 * The key of the open in chat menu styles in the component styles of a theme, named `open-in-chat`.
 *
 * @since 1.0.0
 */
public val OpenInChatStyleKey: StyleKey<OpenInChatStyles> = StyleKey(
    name = "open-in-chat",
) { _ -> OpenInChatStyles.Default }

/**
 * Returns the open in chat menu style of the current theme.
 *
 * @return the style that the [OpenInChatStyles] registered under [OpenInChatStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun openInChatStyle(): OpenInChatStyle = OpenInChatStyleKey.current.resolve(Theme.current)
