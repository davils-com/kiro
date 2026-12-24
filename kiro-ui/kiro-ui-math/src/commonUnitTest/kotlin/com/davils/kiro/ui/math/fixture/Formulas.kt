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

package com.davils.kiro.ui.math.fixture

import com.davils.kiro.ui.math.formula.FormulaFailure
import com.davils.kiro.ui.math.formula.FormulaParser
import com.davils.kiro.ui.math.formula.ParsedFormula
import com.davils.kiro.ui.math.layout.internal.MathBox
import com.davils.kiro.ui.math.layout.internal.MathInk
import com.davils.kiro.ui.math.layout.internal.MathLayout
import com.davils.kiro.ui.math.layout.internal.MathStyle
import com.davils.kiro.ui.math.layout.internal.PlacedBox
import com.davils.kiro.ui.math.layout.internal.WordRuler
import com.davils.kiro.ui.math.tex.internal.MathLevel
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull

private const val WORD_WIDTH: Float = 0.5f

private val ruler = WordRuler { words ->
    MathBox(width = words.text.length * WORD_WIDTH * words.scale, height = words.scale, depth = 0f, ink = words)
}

internal fun formulaOf(source: String): ParsedFormula {
    val outcome = FormulaParser.parse(source)
    return checkNotNull(outcome.getOrNull()) { "$source was not read: $outcome" }
}

internal fun failureOf(source: String): FormulaFailure {
    val outcome = FormulaParser.parse(source)
    return outcome.fold(onSuccess = { error("$source was read") }, onFailure = { failure -> failure })
}

internal fun boxOf(source: String, level: MathLevel = MathLevel.Display): MathBox =
    MathLayout(ruler).layout(node = formulaOf(source).root, style = MathStyle(level))

internal fun MathBox.inks(x: Float = 0f, y: Float = 0f): List<PlacedBox> {
    val own = PlacedBox(box = this, x = x, y = y).takeIf { ink != null }
    return listOfNotNull(own) + children.flatMap { child -> child.box.inks(x = x + child.x, y = y + child.y) }
}

internal fun MathBox.shapes(): List<PlacedBox> = inks().filter { placed -> placed.box.ink is MathInk.Shape }

internal fun MathBox.bars(): List<PlacedBox> = inks().filter { placed -> placed.box.ink is MathInk.Bar }

internal fun PlacedBox.key(): Int? = (box.ink as? MathInk.Shape)?.run { glyph.key }

internal val PlacedBox.middle: Float get() = x + box.width / 2
