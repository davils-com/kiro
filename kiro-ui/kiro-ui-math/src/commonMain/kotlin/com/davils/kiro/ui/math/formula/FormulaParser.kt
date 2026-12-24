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

import com.davils.kiro.ui.math.Limits
import com.davils.kiro.ui.math.tex.internal.TexReader
import com.davils.kore.core.outcome.Outcome

/**
 * Reads formulas in the mathematics of LaTeX: fractions, roots, scripts, sums and integrals, matrices, cases and
 * aligned lines, accents, delimiters that grow, the alphabets of mathematics and several hundred symbols.
 *
 * The parser defines no commands and runs nothing. It keeps no state and can be shared.
 *
 * @since 1.0.0
 */
public object FormulaParser {
    /**
     * Reads a formula.
     *
     * @param source the formula without the dollar signs around it.
     * @return the formula, or what is wrong and where.
     * @since 1.0.0
     */
    public fun parse(source: String): Outcome<ParsedFormula, FormulaFailure> {
        if (source.length > Limits.TEXT) {
            return Outcome.Failure(FormulaFailure(reason = FormulaFailureReason.TooLong, position = Limits.TEXT))
        }
        val reader = TexReader(source)
        val root = reader.read()
        return reader.failure?.let { failure -> Outcome.Failure(failure) }
            ?: Outcome.Success(ParsedFormula(source = source, root = root))
    }
}
