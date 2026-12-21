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

package com.davils.kiro.ui.ai.subagent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [SubagentStyle] of a [Subagent] for a theme.
 *
 * Register your own under [SubagentStyleKey] in the component styles of a theme to change every subagent.
 *
 * @since 1.0.0
 */
public fun interface SubagentStyles {
    /**
     * Returns the style of a subagent.
     *
     * @param theme the theme whose tokens the style follows.
     * @param state the state of the work.
     * @return the style of a subagent.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, state: RunState): SubagentStyle

    /**
     * Holds the default subagent styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a subagent: a card on the raised surface with a hairline border, the state in an
         * outlined badge with an icon in the color of the state, and the work behind a line below the icon.
         *
         * @since 1.0.0
         */
        public val Default: SubagentStyles = SubagentStyles(::defaultSubagentStyle)
    }
}

/**
 * The key of the subagent styles in the component styles of a theme, named `subagent`.
 *
 * @since 1.0.0
 */
public val SubagentStyleKey: StyleKey<SubagentStyles> = StyleKey(name = "subagent") { _ -> SubagentStyles.Default }

/**
 * Returns the subagent style of the current theme.
 *
 * @param state the state of the work.
 * @return the style that the [SubagentStyles] registered under [SubagentStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun subagentStyle(state: RunState): SubagentStyle = SubagentStyleKey.current.resolve(theme, state)
