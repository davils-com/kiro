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

package com.davils.kiro.ui.effects.tiltpin

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text

private val FOOT: TransformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)

@Composable
internal fun PinFigure(label: String, progress: Animatable<Float, AnimationVector1D>, style: TiltPinStyle) {
    val footed = Modifier
        .clearAndSetSemantics {}
        .layout { measurable, constraints ->
            val pin = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            layout(width = 0, height = 0) { pin.place(x = -pin.width / 2, y = -pin.height) }
        }
    Column(modifier = footed, horizontalAlignment = Alignment.CenterHorizontally) {
        val rising = Modifier.graphicsLayer {
            val shown = progress.value
            scaleX = shown
            scaleY = shown
            translationY = (1f - shown) * style.lineLength.toPx()
            transformOrigin = FOOT
        }
        val tag = rising.surface(shape = style.labelShape, color = style.labelColor).padding(style.labelPadding)
        Box(modifier = tag) { Text(text = label, style = style.labelTextStyle, color = style.labelContentColor) }
        val growing = Modifier.graphicsLayer {
            scaleY = progress.value
            transformOrigin = FOOT
        }
        val sized = Modifier.size(width = style.lineWidth, height = style.lineLength)
        val line = sized.then(growing).surface(shape = RectangleShape, color = style.lineColor)
        Spacer(modifier = line)
        Spacer(modifier = Modifier.size(style.dotSize).surface(shape = CircleShape, color = style.lineColor))
    }
}
