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

package com.davils.kiro.ui.ai.promptinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [PromptInputStyle] of a [PromptInput] for a theme.
 *
 * Register your own under [PromptInputStyleKey] in the component styles of a theme to change every prompt input.
 *
 * @since 1.0.0
 */
public fun interface PromptInputStyles {
    /**
     * Returns the style of a prompt input.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a prompt input.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): PromptInputStyle

    /**
     * Holds the default prompt input styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default prompt input styles: a raised panel with the line of a field and the ring of the focus, a bare
         * text area that grows up to a set height and then scrolls, small attachments, a ghost attach button and a
         * solid round send button with the icons of Lucide, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: PromptInputStyles = PromptInputStyles(::defaultPromptInputStyle)
    }
}

/**
 * The key of the prompt input styles in the component styles of a theme, named `prompt-input`.
 *
 * @since 1.0.0
 */
public val PromptInputStyleKey: StyleKey<PromptInputStyles> = StyleKey(
    name = "prompt-input",
) { _ -> PromptInputStyles.Default }

/**
 * Returns the prompt input style of the current theme.
 *
 * @return the style that the [PromptInputStyles] registered under [PromptInputStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun promptInputStyle(): PromptInputStyle = PromptInputStyleKey.current.resolve(Theme.current)
