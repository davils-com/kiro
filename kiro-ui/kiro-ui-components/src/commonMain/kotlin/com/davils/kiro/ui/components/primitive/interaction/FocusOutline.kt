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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.takeOrElse
import com.davils.kiro.ui.components.primitive.surface.borderOnTop
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.style.Border

/**
 * Outlines an element while the keyboard is on it, for an element whose own look does not show its focus. The outline
 * lies over the element, so that nothing the element draws hides it.
 *
 * @param source the interactions of the element.
 * @param shape the shape of the outline.
 * @param color the color of the outline, by default the ring color of the theme.
 * @param width the width of the outline, by default a thick border of the theme.
 * @return the modifier.
 * @since 1.0.0
 */
@Composable
public fun Modifier.focusOutline(
    source: InteractionSource,
    shape: Shape,
    color: Color = Color.Unspecified,
    width: Dp = Dp.Unspecified,
): Modifier {
    val isVisible by source.collectIsFocusVisibleAsState()
    if (!isVisible) return this
    val border = Border(
        width = width.takeOrElse { theme.borders.thick },
        color = color.takeOrElse { theme.colors.stroke.focus },
    )
    return this.borderOnTop(shape = shape, border = border)
}
