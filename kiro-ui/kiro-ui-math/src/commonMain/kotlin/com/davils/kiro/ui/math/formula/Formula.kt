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

package com.davils.kiro.ui.math.formula

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.code.text.LongText
import com.davils.kiro.ui.math.layout.internal.formulaSize
import com.davils.kiro.ui.math.layout.internal.rememberFormulaDrawing
import com.davils.kiro.ui.math.speech.internal.rememberSpeech
import com.davils.kore.core.outcome.fold

/**
 * Shows a formula in the mathematics of LaTeX, typeset by the rules of TeX.
 *
 * A formula that cannot be read, or that is larger than a window can hold, shows its source, so nothing gets lost. A
 * screen reader says the formula in words, in the language of the theme. The formula is as wide as it needs to be; put
 * a long one into a [com.davils.kiro.ui.components.scrollarea.ScrollArea] with a label, so that the keyboard scrolls it
 * as well.
 *
 * @param source the formula without the dollar signs around it, such as `\frac{a}{b}`.
 * @param modifier the modifier of the formula.
 * @param isDisplay whether the formula stands on its own, with full fractions and limits above and below, instead of
 *   in a line of text.
 * @param style the look of the formula.
 * @since 1.0.0
 */
@Composable
public fun Formula(
    source: String,
    modifier: Modifier = Modifier,
    isDisplay: Boolean = false,
    style: FormulaStyle = formulaStyle(),
) {
    val parsed = remember(source) { FormulaParser.parse(source) }
    parsed.fold(
        onSuccess = { formula ->
            Formula(formula = formula, modifier = modifier, isDisplay = isDisplay, style = style)
        },
        onFailure = { LongText(text = source, modifier = modifier, style = style.sourceStyle) },
    )
}

/**
 * Shows a formula that was read before, or its source if the formula is larger than a window can hold.
 *
 * @param formula the formula.
 * @param modifier the modifier of the formula.
 * @param isDisplay whether the formula stands on its own instead of in a line of text.
 * @param style the look of the formula.
 * @since 1.0.0
 */
@Composable
public fun Formula(
    formula: ParsedFormula,
    modifier: Modifier = Modifier,
    isDisplay: Boolean = false,
    style: FormulaStyle = formulaStyle(),
) {
    val drawing = rememberFormulaDrawing(formula = formula, isDisplay = isDisplay, style = style)
    val spoken = rememberSpeech(formula)
    if (!drawing.isDrawable) {
        val named = modifier.semantics(mergeDescendants = true) { contentDescription = spoken }
        LongText(text = formula.source, modifier = named, style = style.sourceStyle)
        return
    }
    val described = Modifier.semantics {
        contentDescription = spoken
        role = Role.Image
    }
    val drawn = Modifier.drawBehind { drawing.draw(scope = this, color = style.color) }
    val sized = modifier.formulaSize(drawing)
    Spacer(modifier = sized.then(described).then(drawn))
}
