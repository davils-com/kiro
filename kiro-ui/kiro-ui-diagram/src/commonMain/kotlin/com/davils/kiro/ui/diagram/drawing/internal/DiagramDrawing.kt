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

package com.davils.kiro.ui.diagram.drawing.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.davils.kiro.ui.core.layout.isDrawable
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.diagram.flow.internal.FlowPicture
import com.davils.kiro.ui.diagram.model.internal.DiagramModel
import com.davils.kiro.ui.diagram.model.internal.FlowModel
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.model.internal.SequenceModel
import com.davils.kiro.ui.diagram.picture.internal.Mark
import com.davils.kiro.ui.diagram.picture.internal.Measures
import com.davils.kiro.ui.diagram.picture.internal.Picture
import com.davils.kiro.ui.diagram.sequence.internal.SequencePicture
import com.davils.kiro.ui.diagram.speech.internal.FrameNames
import com.davils.kiro.ui.diagram.view.DiagramStyle
import kotlin.math.roundToInt

internal class DiagramDrawing(
    private val picture: Picture,
    private val words: MeasuredWords,
    private val style: DiagramStyle,
    private val unit: Float,
) {
    private val shapes = ShapeDrawing(style = style, unit = unit)
    private val links = LinkDrawing(style = style.line, unit = unit)

    val size: Size get() = picture.size
    val isDrawable: Boolean
        get() = isDrawable(width = size.width.roundToInt(), height = size.height.roundToInt())

    fun draw(scope: DrawScope) {
        scope.translate(left = -picture.origin.x, top = -picture.origin.y) {
            picture.marks.forEach { mark ->
                when (mark) {
                    is Mark.Shape -> shapes.draw(scope = this, mark = mark)
                    is Mark.Line -> links.draw(scope = this, mark = mark)
                    is Mark.Text -> text(mark)
                }
            }
        }
    }

    private fun DrawScope.text(mark: Mark.Text) {
        if (mark.look == null) {
            drawRect(color = style.line.labelFill, topLeft = mark.place.topLeft, size = mark.place.size)
        }
        val color = shapes.textColorOf(mark.look)
        var top = mark.place.top
        words.layoutOf(mark.words).pieces.forEach { piece ->
            val left = mark.place.left + (mark.place.width - piece.size.width) / 2
            drawText(textLayoutResult = piece, color = color, topLeft = Offset(x = left, y = top))
            top += piece.size.height
        }
    }
}

@Composable
internal fun rememberDrawing(model: DiagramModel, style: DiagramStyle): DiagramDrawing {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val formats = LocalFormats.current
    return remember(model, style, density, formats) {
        with(density) {
            val words = MeasuredWords(measurer = measurer, style = style, width = style.spacing.labelWidth.roundToPx())
            val measures = Measures(
                ruler = words,
                unit = density.density,
                padding = style.spacing.padding.toPx(),
                gap = style.spacing.gap.toPx(),
                levelGap = style.spacing.levelGap.toPx(),
            )
            val names = FrameNames(formats)
            val picture = when (model) {
                is FlowModel -> FlowPicture(model = model, measures = measures).draw()
                is SequenceModel -> SequencePicture(model = model, measures = measures, names = names).draw()
                is PieModel -> Picture.of(marks = emptyList(), margin = 0f)
            }
            DiagramDrawing(picture = picture, words = words, style = style, unit = density.density)
        }
    }
}
