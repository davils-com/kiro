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

package com.davils.kiro.ui.ai.tool

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ToolStyle] of a [Tool] for a theme.
 *
 * Register your own under [ToolStyleKey] in the component styles of a theme to change every tool call.
 *
 * @since 1.0.0
 */
public fun interface ToolStyles {
    /**
     * Returns the style of a tool call.
     *
     * @param theme the theme whose tokens the style follows.
     * @param state the state of the call.
     * @return the style of a tool call.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, state: RunState): ToolStyle

    /**
     * Holds the default tool call styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a tool call: a card on the raised surface with a hairline border, the state in an
         * outlined badge with an icon in the color of the state, and the code in small code blocks, named in the
         * language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ToolStyles = ToolStyles(::defaultToolStyle)
    }
}

/**
 * The key of the tool call styles in the component styles of a theme, named `tool`.
 *
 * @since 1.0.0
 */
public val ToolStyleKey: StyleKey<ToolStyles> = StyleKey(name = "tool") { _ -> ToolStyles.Default }

/**
 * Returns the tool call style of the current theme.
 *
 * @param state the state of the call.
 * @return the style that the [ToolStyles] registered under [ToolStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun toolStyle(state: RunState): ToolStyle = ToolStyleKey.current.resolve(theme, state)
