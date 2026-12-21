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

package com.davils.kiro.ui.ai.context

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ContextStyle] of a [Context] for a theme.
 *
 * Register your own under [ContextStyleKey] in the component styles of a theme to change every context meter.
 *
 * @since 1.0.0
 */
public fun interface ContextStyles {
    /**
     * Returns the style of a context meter.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a context meter.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ContextStyle

    /**
     * Holds the default context meter styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of context meters: a quiet trigger with a ring in the accent color that turns to warning
         * and critical as the window fills, and a card on the surface of popovers with the numbers written in the
         * language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ContextStyles = ContextStyles(::defaultContextStyle)
    }
}

/**
 * The key of the context meter styles in the component styles of a theme, named `context`.
 *
 * @since 1.0.0
 */
public val ContextStyleKey: StyleKey<ContextStyles> = StyleKey(name = "context") { _ -> ContextStyles.Default }

/**
 * Returns the context meter style of the current theme.
 *
 * @return the style that the [ContextStyles] registered under [ContextStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun contextStyle(): ContextStyle = ContextStyleKey.current.resolve(Theme.current)
