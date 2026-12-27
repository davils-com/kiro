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

package com.davils.kiro.ui.math.layout.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import com.davils.kiro.ui.core.layout.isDrawable
import com.davils.kiro.ui.math.formula.FormulaStyle
import com.davils.kiro.ui.math.formula.ParsedFormula
import com.davils.kiro.ui.math.tex.internal.MathLevel
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val UNITS: Float = 1000f

internal class FormulaDrawing(private val box: MathBox, private val em: Float, private val ruler: ComposeWordRuler) {
    private val paths = GlyphPaths()

    val width: Int = maxOf(a = ceil(box.width * em).toInt(), b = 0)

    val baseline: Int = ceil(box.height * em).toInt()

    val height: Int = heightOf(baseline.toLong() + ceil(box.depth * em).toLong())

    val isDrawable: Boolean get() = isDrawable(width = width, height = height)

    fun draw(scope: DrawScope, color: Color) {
        scope.draw(box = box, x = 0f, y = baseline.toFloat(), color = color)
    }

    private fun DrawScope.draw(box: MathBox, x: Float, y: Float, color: Color) {
        when (val ink = box.ink) {
            is MathInk.Shape -> shape(ink = ink, x = x, y = y, color = color)
            is MathInk.Bar -> bar(ink = ink, x = x, y = y, color = color)
            is MathInk.Words -> words(ink = ink, x = x, y = y - box.height * em, color = color)
            null -> Unit
        }
        box.children.forEach { child ->
            draw(box = child.box, x = x + child.x * em, y = y - child.y * em, color = color)
        }
    }

    private fun DrawScope.words(ink: MathInk.Words, x: Float, y: Float, color: Color) {
        drawText(textLayoutResult = ruler.layoutOf(ink), color = color, topLeft = Offset(x = x, y = y))
    }

    private fun DrawScope.shape(ink: MathInk.Shape, x: Float, y: Float, color: Color) {
        val scale = ink.scale * em / UNITS
        withTransform(
            transformBlock = {
                translate(left = x, top = y)
                scale(scaleX = scale, scaleY = -scale, pivot = Offset.Zero)
            },
        ) { drawPath(path = paths.pathOf(ink.glyph), color = color) }
    }

    private fun DrawScope.bar(ink: MathInk.Bar, x: Float, y: Float, color: Color) {
        val width = snapped(ink.width * em)
        val height = snapped(ink.height * em)
        val top = (y - ink.height * em).roundToInt().toFloat()
        drawRect(color = color, topLeft = Offset(x = x, y = top), size = Size(width = width, height = height))
    }

    private fun heightOf(length: Long): Int = length.coerceIn(0L..Int.MAX_VALUE).toInt()

    private fun snapped(length: Float): Float = maxOf(a = length.roundToInt(), b = 1).toFloat()
}

internal fun Modifier.formulaSize(drawing: FormulaDrawing): Modifier = layout { measurable, _ ->
    val placeable = measurable.measure(Constraints.fixed(width = drawing.width, height = drawing.height))
    val lines = mapOf<AlignmentLine, Int>(FirstBaseline to drawing.baseline, LastBaseline to drawing.baseline)
    layout(width = drawing.width, height = drawing.height, alignmentLines = lines) { placeable.place(x = 0, y = 0) }
}

@Composable
internal fun rememberFormulaDrawing(formula: ParsedFormula, isDisplay: Boolean, style: FormulaStyle): FormulaDrawing {
    val measurer = rememberTextMeasurer()
    val em = with(LocalDensity.current) { style.textStyle.fontSize.toPx() }
    return remember(formula, isDisplay, style, em) {
        val ruler = ComposeWordRuler(measurer = measurer, style = style.textStyle, em = em)
        val level = MathLevel.Display.takeIf { isDisplay } ?: MathLevel.Text
        val box = MathLayout(ruler).layout(node = formula.root, style = MathStyle(level = level))
        FormulaDrawing(box = box, em = em, ruler = ruler)
    }
}
