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
package com.davils.kiro.ui.components.docking.style

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [DockAreaStyle] of a dock area for a theme.
 *
 * Register your own under [DockAreaStyleKey] in the component styles of a theme to change every dock area.
 *
 * @since 1.0.0
 */
public fun interface DockAreaStyles {
    /**
     * Returns the style of a dock area.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a dock area.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DockAreaStyle

    /**
     * Holds the default dock area styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default dock area styles: flat tabs with a line below the one that is shown, in the accent color where
         * it was used last, stripes in the sunken color, thin dividers, and the accent color over the place a dragged
         * view would take. The texts follow the language of the theme, and the place jumps when the motion is reduced.
         *
         * @since 1.0.0
         */
        public val Default: DockAreaStyles = DockAreaStyles(::defaultDockAreaStyle)
    }
}

/**
 * The key of the dock area styles in the component styles of a theme, named `dock-area`.
 *
 * @since 1.0.0
 */
public val DockAreaStyleKey: StyleKey<DockAreaStyles> = StyleKey(name = "dock-area") { _ -> DockAreaStyles.Default }

/**
 * Returns the dock area style of the current theme.
 *
 * @return the style that the [DockAreaStyles] registered under [DockAreaStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun dockAreaStyle(): DockAreaStyle = DockAreaStyleKey.current.resolve(theme)
