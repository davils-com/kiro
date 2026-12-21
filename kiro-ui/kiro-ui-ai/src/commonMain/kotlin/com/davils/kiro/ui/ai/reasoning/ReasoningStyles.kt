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

package com.davils.kiro.ui.ai.reasoning

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ReasoningStyle] of a [Reasoning] for a theme.
 *
 * Register your own under [ReasoningStyleKey] in the component styles of a theme to change every reasoning.
 *
 * @since 1.0.0
 */
public fun interface ReasoningStyles {
    /**
     * Returns the style of a reasoning.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a reasoning.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ReasoningStyle

    /**
     * Holds the default reasoning styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default reasoning styles: a quiet header with a brain whose text turns between the subtle and the strong
         * content color while the assistant thinks, and stays still when the motion is reduced.
         *
         * @since 1.0.0
         */
        public val Default: ReasoningStyles = ReasoningStyles(::defaultReasoningStyle)
    }
}

/**
 * The key of the reasoning styles in the component styles of a theme, named `reasoning`.
 *
 * @since 1.0.0
 */
public val ReasoningStyleKey: StyleKey<ReasoningStyles> = StyleKey(name = "reasoning") { _ -> ReasoningStyles.Default }

/**
 * Returns the reasoning style of the current theme.
 *
 * @return the style that the [ReasoningStyles] registered under [ReasoningStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun reasoningStyle(): ReasoningStyle = ReasoningStyleKey.current.resolve(theme)
