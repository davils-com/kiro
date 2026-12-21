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

package com.davils.kiro.ui.media.comparison

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

/**
 * The handle on the line of a [Comparison]: a round knob with an icon that takes the active colors of the style while
 * the comparison is hovered, dragged or focused. It is decoration and says nothing to a screen reader.
 *
 * @param isActive whether the comparison is hovered, dragged or focused.
 * @param modifier the modifier of the handle.
 * @param style the look of the comparison the handle belongs to.
 * @since 1.0.0
 */
@Composable
public fun ComparisonHandle(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    style: ComparisonStyle = comparisonStyle(),
) {
    val container by animateColorAsState(
        targetValue = style.handleActiveContainer.takeIf { isActive } ?: style.handleContainer,
        animationSpec = style.colorAnimation,
    )
    val content by animateColorAsState(
        targetValue = style.handleActiveContent.takeIf { isActive } ?: style.handleContent,
        animationSpec = style.colorAnimation,
    )
    val knob = Modifier
        .size(style.handleSize)
        .surface(shape = style.handleShape, color = container, border = style.handleBorder)
    Box(modifier = modifier.then(knob), contentAlignment = Alignment.Center) {
        val look = IconStyle(size = style.iconSize, color = content)
        Icon(icon = style.handleIcon, contentDescription = null, style = look)
    }
}
