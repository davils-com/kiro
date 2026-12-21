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

package com.davils.kiro.ui.components.dock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [DockStyle] of a [Dock] for a theme.
 *
 * Register your own under [DockStyleKey] in the component styles of a theme to change every dock.
 *
 * @since 1.0.0
 */
public fun interface DockStyles {
    /**
     * Returns the style of a dock.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a dock.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DockStyle

    /**
     * Holds the default dock styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default dock styles: a flat shelf with a fine border, items in the size of a large control that grow
         * under the pointer along the standard easing, and no growth at all while the motion is reduced.
         *
         * @since 1.0.0
         */
        public val Default: DockStyles = DockStyles(::defaultDockStyle)
    }
}

/**
 * The key of the dock styles in the component styles of a theme, named `dock`.
 *
 * @since 1.0.0
 */
public val DockStyleKey: StyleKey<DockStyles> = StyleKey(name = "dock") { _ -> DockStyles.Default }

/**
 * Returns the dock style of the current theme.
 *
 * @return the style that the [DockStyles] registered under [DockStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun dockStyle(): DockStyle = DockStyleKey.current.resolve(theme)
