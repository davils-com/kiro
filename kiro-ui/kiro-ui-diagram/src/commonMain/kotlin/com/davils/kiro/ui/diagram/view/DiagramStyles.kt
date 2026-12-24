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

package com.davils.kiro.ui.diagram.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.diagram.texts.DiagramTexts
import com.davils.kiro.ui.diagram.theme

/**
 * Chooses the look of a [Diagram] from the tokens of the theme.
 *
 * @since 1.0.0
 */
public fun interface DiagramStyles {
    /**
     * Returns the style of a diagram.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a diagram.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): DiagramStyle

    /**
     * Holds the default styles of a diagram.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a diagram: raised nodes on the surface of the theme, with quiet groups.
         *
         * @since 1.0.0
         */
        public val Default: DiagramStyles = DiagramStyles(::defaultDiagramStyle)
    }
}

/**
 * The key under which a theme holds the [DiagramStyles].
 *
 * @since 1.0.0
 */
public val DiagramStyleKey: StyleKey<DiagramStyles> = StyleKey(name = "diagram") { _ -> DiagramStyles.Default }

/**
 * Returns the style that the current theme gives a [Diagram].
 *
 * @return the style of a diagram.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun diagramStyle(): DiagramStyle = DiagramStyleKey.current.resolve(theme)

private fun defaultDiagramStyle(theme: Theme): DiagramStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val mono = theme.typography.families.mono
    val node = DiagramShapeStyle(
        fill = colors.surface.raised,
        border = Border(width = 1.dp, color = colors.stroke.field),
        cornerRadius = theme.radii.lg,
        color = colors.content.strong,
    )
    return DiagramStyle(
        node = node,
        group = node.copy(
            fill = colors.fill.faint,
            border = Border(width = 1.dp, color = colors.stroke.strong),
            color = colors.content.default,
        ),
        note = node.copy(
            fill = colors.accent.soft,
            border = Border(width = 1.dp, color = colors.stroke.strong),
            color = colors.accent.content,
        ),
        line = DiagramLineStyle(
            color = colors.content.subtle,
            width = 1.dp,
            labelColor = colors.content.default,
            labelFill = colors.surface.canvas,
        ),
        spacing = DiagramSpacing(
            padding = theme.spacing(steps = 4f),
            gap = theme.spacing(steps = 10f),
            levelGap = theme.spacing(steps = 12f),
            labelWidth = theme.spacing(steps = 50f),
        ),
        textStyle = theme.textStyleOf(size = scale.sm),
        labelStyle = theme.textStyleOf(size = scale.xs),
        sourceStyle = theme.textStyleOf(size = scale.sm, family = mono).copy(color = colors.content.default),
        label = DiagramTexts.diagram.label.text(theme.formats),
    )
}
