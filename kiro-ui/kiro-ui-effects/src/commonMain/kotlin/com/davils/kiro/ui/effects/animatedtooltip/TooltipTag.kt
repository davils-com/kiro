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

package com.davils.kiro.ui.effects.animatedtooltip

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text

private val bottomCenter: TransformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)

@Composable
internal fun BoxScope.TooltipTag(person: TooltipPerson, tilt: FloatState, style: AnimatedTooltipStyle) {
    val entrance = remember { Animatable(initialValue = 0f) }
    LaunchedEffect(key1 = entrance, key2 = style.entrance) {
        entrance.animateTo(targetValue = 1f, animationSpec = style.entrance)
    }
    val placed = Modifier
        .matchParentSize()
        .clearAndSetSemantics {}
        .layout { measurable, constraints ->
            val tag = measurable.measure(Constraints())
            val gap = style.gap.roundToPx()
            val rise = style.rise.toPx()
            layout(width = constraints.maxWidth, height = constraints.maxHeight) {
                tag.placeWithLayer(x = (constraints.maxWidth - tag.width) / 2, y = -tag.height - gap) {
                    val shown = entrance.value
                    val scale = style.initialScale + (1f - style.initialScale) * shown
                    scaleX = scale
                    scaleY = scale
                    translationY = (1f - shown) * rise
                    rotationZ = style.lean * tilt.floatValue
                    transformOrigin = bottomCenter
                }
            }
        }
    Box(modifier = placed) {
        val surface = Modifier
            .surface(shape = style.tagShape, color = style.tagColor)
            .padding(style.tagPadding)
        Column(modifier = surface, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = person.name, style = style.nameStyle, color = style.tagContentColor, maxLines = 1)
            Text(text = person.description, style = style.descriptionStyle, color = style.tagContentColor, maxLines = 1)
        }
    }
}
