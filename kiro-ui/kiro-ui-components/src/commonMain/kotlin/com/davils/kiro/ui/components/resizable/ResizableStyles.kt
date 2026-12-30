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

package com.davils.kiro.ui.components.resizable

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private const val KEYBOARD_STEP: Float = 10f
private const val CONTENT_MARGIN: Float = 0.1f

/**
 * Resolves the [ResizableStyle] of a [ResizablePanelGroup] for a theme.
 *
 * Register your own under [ResizableStyleKey] in the component styles of a theme to change every panel group.
 *
 * @since 1.0.0
 */
public fun interface ResizableStyles {
    /**
     * Returns the style of a resizable panel group.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a resizable panel group.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ResizableStyle

    /**
     * Holds the default resizable styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default resizable styles, derived from the colors and radii of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ResizableStyles = ResizableStyles(::defaultResizableStyle)
    }
}

/**
 * The key of the resizable styles in the component styles of a theme, named `resizable`.
 *
 * @since 1.0.0
 */
public val ResizableStyleKey: StyleKey<ResizableStyles> = StyleKey(name = "resizable") { _ -> ResizableStyles.Default }

/**
 * Returns the resizable style of the current theme.
 *
 * @return the style that the [ResizableStyles] registered under [ResizableStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun resizableStyle(): ResizableStyle = ResizableStyleKey.current.resolve(theme)

internal fun defaultResizableStyle(theme: Theme): ResizableStyle = ResizableStyle(
    thickness = theme.borders.thin,
    hitArea = theme.spacing(steps = 3f),
    color = theme.colors.stroke.default,
    hoverColor = theme.colors.accent.solid,
    focusColor = theme.colors.stroke.focus,
    focusWidth = theme.borders.thin,
    gripLength = theme.spacing(steps = 6f),
    gripThickness = theme.spacing(steps = 1f),
    gripShape = RoundedCornerShape(theme.radii.lg),
    gripColor = theme.colors.stroke.default,
    keyboardStep = KEYBOARD_STEP,
    contentMargin = CONTENT_MARGIN,
    snapDistance = theme.spacing(steps = 2f),
    junctionLabel = ComponentTexts.resizable.junction.text(theme.formats),
)
