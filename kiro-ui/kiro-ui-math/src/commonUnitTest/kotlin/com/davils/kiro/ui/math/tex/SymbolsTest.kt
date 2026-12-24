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

package com.davils.kiro.ui.math.tex

import com.davils.kiro.ui.math.fixture.formulaOf
import com.davils.kiro.ui.math.layout.internal.GlyphBook
import com.davils.kiro.ui.math.layout.internal.MathConstant
import com.davils.kiro.ui.math.tex.internal.MathAlphabet
import com.davils.kiro.ui.math.tex.internal.MathNode
import com.davils.kiro.ui.math.tex.internal.TexCommands
import com.davils.kiro.ui.math.tex.internal.TexSymbols
import com.davils.kiro.ui.math.tex.internal.textOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith

private const val HEX: Int = 16

private fun missing(codes: Collection<Int>): List<String> =
    codes.filter { code -> GlyphBook.glyph(code) == null }.map { code -> code.toString(HEX) }

class SymbolsTest : FunSpec({
    test("every symbol, sum and accent has a glyph") {
        missing(TexSymbols.commands.values.map { symbol -> symbol.code }).shouldBeEmpty()
        missing(TexSymbols.sums.values).shouldBeEmpty()
        missing(TexCommands.accents.values + TexCommands.wideAccents.values).shouldBeEmpty()
    }

    test("every letter and digit has a glyph in every alphabet and finds its way back") {
        val letters = listOf('A'..'Z', 'a'..'z', '0'..'9').flatten()
        val codes = letters.map { letter -> letter.code }
        MathAlphabet.entries.forEach { alphabet ->
            missing(codes.map(alphabet::letterOf)).shouldBeEmpty()
            codes.map { code -> MathAlphabet.plainOf(alphabet.letterOf(code)) } shouldBe codes
        }
    }

    test("small Greek letters are italic, great ones are upright, and both follow an alphabet") {
        val sources = listOf("""\alpha""", """\Gamma""", """\epsilon""", """\mathbf\alpha""", """\mathbf\Gamma""")
        val symbols = sources.map { source -> formulaOf(source).root as? MathNode.Symbol }
        symbols.map { symbol -> symbol?.let { found -> textOf(found.code) } } shouldBe
            listOf("\uD835\uDEFC", "\u0393", "\uD835\uDF16", "\uD835\uDEC2", "\uD835\uDEAA")
    }

    test("every measure of the font is there") {
        MathConstant.entries.filter { constant -> GlyphBook.constant(constant) == 0f }.shouldBeEmpty()
        GlyphBook.glyph('x'.code)?.outline.orEmpty() shouldStartWith "M"
    }
})
