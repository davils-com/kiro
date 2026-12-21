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

package com.davils.kiro.ui.ai.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ChatStyle] of a [Chat] for a theme.
 *
 * Register your own under [ChatStyleKey] in the component styles of a theme to change every chat.
 *
 * @since 1.0.0
 */
public fun interface ChatStyles {
    /**
     * Returns the style of a chat.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a chat.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ChatStyle

    /**
     * Holds the default chat styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default chat styles: the canvas of the theme, the spacing of the theme, the message scroller and the
         * empty state of the theme with a speech bubble of Lucide, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ChatStyles = ChatStyles(::defaultChatStyle)
    }
}

/**
 * The key of the chat styles in the component styles of a theme, named `chat`.
 *
 * @since 1.0.0
 */
public val ChatStyleKey: StyleKey<ChatStyles> = StyleKey(name = "chat") { _ -> ChatStyles.Default }

/**
 * Returns the chat style of the current theme.
 *
 * @return the style that the [ChatStyles] registered under [ChatStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun chatStyle(): ChatStyle = ChatStyleKey.current.resolve(Theme.current)
