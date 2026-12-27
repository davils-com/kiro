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

package com.davils.kiro.ui.math.markdown

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.scrollarea.ScrollDirection
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.layout.isDrawable
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.extension.InlineDrawing
import com.davils.kiro.ui.markdown.extension.MarkdownExtension
import com.davils.kiro.ui.markdown.extension.markdownExtension
import com.davils.kiro.ui.math.formula.Formula
import com.davils.kiro.ui.math.formula.FormulaParser
import com.davils.kiro.ui.math.formula.FormulaStyle
import com.davils.kiro.ui.math.formula.ParsedFormula
import com.davils.kiro.ui.math.formula.formulaStyle
import com.davils.kiro.ui.math.layout.internal.rememberFormulaDrawing
import com.davils.kiro.ui.math.speech.internal.rememberSpeech
import com.davils.kore.core.outcome.getOrNull
import kotlin.math.ceil

private const val LANGUAGE: String = "math"

/**
 * Formulas for Markdown: `$…$` and `\(…\)` in a text, `$$…$$` and `\[…\]` on their own, and blocks of code of the
 * language `math`.
 *
 * As a price such as `$5` is no formula, no space may follow the first dollar sign or stand before the last one, and no
 * digit may follow the last one. A formula that cannot be read, or that is larger than a window can hold, shows
 * its source.
 *
 * @return the extension, for a [com.davils.kiro.ui.markdown.parser.MarkdownParser].
 * @since 1.0.0
 */
public fun markdownFormulas(): MarkdownExtension = markdownExtension("formulas") {
    block(FormulaBlockSyntax)
    inline(FormulaPartSyntax)
    showBlock { block ->
        val formula = formulaOf(block)?.let(::parsed)
        formula?.let { found -> { DisplayFormula(found) } }
    }
    showInline { part ->
        val shown = part as? FormulaPart
        val formula = shown?.let { found -> parsed(found.formula) }
        formula?.let { found -> { formulaBox(formula = found, part = shown) } }
    }
}

private fun parsed(source: String): ParsedFormula? = FormulaParser.parse(source).getOrNull()

private fun formulaOf(block: MarkdownBlock): String? {
    val code = (block as? MarkdownBlock.Code)?.takeIf { found -> found.language == LANGUAGE }
    val part = (block as? MarkdownBlock.Paragraph)?.run { content.singleOrNull() as? FormulaPart }
    val alone = part?.takeIf { found -> found.isDisplay }
    return (block as? FormulaBlock)?.formula ?: code?.code ?: alone?.formula
}

@Composable
private fun DisplayFormula(formula: ParsedFormula) {
    val style = textFormulaStyle()
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        ScrollArea(direction = ScrollDirection.Horizontal, label = style.label) {
            Formula(formula = formula, isDisplay = true, style = style)
        }
    }
}

@Composable
private fun textFormulaStyle(): FormulaStyle {
    val style = formulaStyle()
    val size = LocalTextStyle.current.fontSize.takeIf { size -> size != TextUnit.Unspecified }
    return style.copy(
        color = LocalContentColor.current,
        textStyle = style.textStyle.copy(fontSize = size ?: style.textStyle.fontSize),
    )
}

@Composable
private fun formulaBox(formula: ParsedFormula, part: FormulaPart): InlineDrawing {
    val isDisplay = part.isDisplay
    val style = textFormulaStyle()
    val drawing = rememberFormulaDrawing(formula = formula, isDisplay = isDisplay, style = style)
    val middle = middleOf(style.textStyle)
    val reach = maxOf(a = drawing.baseline - middle, b = drawing.height - drawing.baseline + middle)
    val height = ceil(reach * 2).toInt()
    val isShown = isDrawable(width = drawing.width + 1, height = height.coerceAtMost(Int.MAX_VALUE - 1) + 1)
    if (!isShown) return InlineDrawing.Text(AnnotatedString(part.source))
    val density = LocalDensity.current
    val placeholder = with(density) {
        Placeholder(
            width = drawing.width.toSp(),
            height = (reach * 2).toSp(),
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
        )
    }
    val gap = with(density) { (reach - drawing.baseline + middle).toDp() }
    return InlineDrawing.Box(placeholder = placeholder, description = rememberSpeech(formula)) {
        Formula(formula = formula, modifier = Modifier.padding(top = gap), isDisplay = isDisplay, style = style)
    }
}

@Composable
private fun middleOf(style: TextStyle): Float {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(style, density) {
        val text = measurer.measure(text = "x", style = style.copy(lineHeight = TextUnit.Unspecified))
        text.firstBaseline - text.size.height / 2f
    }
}
