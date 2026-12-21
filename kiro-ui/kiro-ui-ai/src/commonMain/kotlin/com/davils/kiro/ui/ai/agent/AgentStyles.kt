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

package com.davils.kiro.ui.ai.agent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [AgentStyle] of an [Agent] for a theme.
 *
 * Register your own under [AgentStyleKey] in the component styles of a theme to change every agent.
 *
 * @since 1.0.0
 */
public fun interface AgentStyles {
    /**
     * Returns the style of an agent.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of an agent.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): AgentStyle

    /**
     * Holds the default agent styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default agent styles: a card on the raised surface with a hairline border, the model in a secondary
         * badge, the tools in an accordion and the schemas in small code blocks, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: AgentStyles = AgentStyles(::defaultAgentStyle)
    }
}

/**
 * The key of the agent styles in the component styles of a theme, named `agent`.
 *
 * @since 1.0.0
 */
public val AgentStyleKey: StyleKey<AgentStyles> = StyleKey(name = "agent") { _ -> AgentStyles.Default }

/**
 * Returns the agent style of the current theme.
 *
 * @return the style that the [AgentStyles] registered under [AgentStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun agentStyle(): AgentStyle = AgentStyleKey.current.resolve(theme)
