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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [CanvasStyle] of a [Canvas] for a theme.
 *
 * Register your own under [CanvasStyleKey] in the component styles of a theme to change every canvas.
 *
 * @since 1.0.0
 */
public fun interface CanvasStyles {
    /**
     * Returns the style of a canvas.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a canvas.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): CanvasStyle

    /**
     * Holds the default canvas styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of canvases: a sunken surface with a dot grid, raised nodes with hairline borders, edges
         * in the strong stroke and the accent, and controls on the panel of the theme, named in its language.
         *
         * @since 1.0.0
         */
        public val Default: CanvasStyles = CanvasStyles(::defaultCanvasStyle)
    }
}

/**
 * The key of the canvas styles in the component styles of a theme, named `canvas`.
 *
 * @since 1.0.0
 */
public val CanvasStyleKey: StyleKey<CanvasStyles> = StyleKey(name = "canvas") { _ -> CanvasStyles.Default }

/**
 * Returns the canvas style of the current theme.
 *
 * @return the style that the [CanvasStyles] registered under [CanvasStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun canvasStyle(): CanvasStyle = CanvasStyleKey.current.resolve(Theme.current)
