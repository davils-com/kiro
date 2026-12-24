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

package com.davils.kiro.gradle.glyph.font

private const val GLYPH_INFO: Int = 6
private const val VARIANTS: Int = 8
private const val ACCENTS: Int = 2
private const val VALUE_SIZE: Int = 4
private const val FIRST_CONSTRUCTION: Int = 10
private const val PART_SIZE: Int = 10
private const val FIRST_PART: Int = 6
private const val VERTICAL: Int = 2
private const val HORIZONTAL: Int = 4

internal class MathTable(table: FontBytes) {
    private val numbers = table.at(table.unsigned(2 * 2))
    private val info = table.at(table.unsigned(GLYPH_INFO))
    private val variants = table.at(table.unsigned(VARIANTS))
    private val tallCount = variants.unsigned(GLYPH_INFO)

    val constants: Map<String, Int> = MathConstants.read(numbers)

    val slants: Map<Int, Int> = valuesOf(info.at(info.unsigned(0)))

    val accents: Map<Int, Int> = valuesOf(info.at(info.unsigned(ACCENTS)))

    val tall: Map<Int, GlyphConstruction> = constructionsOf(coverage = VERTICAL, first = FIRST_CONSTRUCTION)

    val wide: Map<Int, GlyphConstruction> =
        constructionsOf(coverage = HORIZONTAL, first = FIRST_CONSTRUCTION + tallCount * 2)

    private fun valuesOf(table: FontBytes): Map<Int, Int> {
        val glyphs = GlyphCoverage.read(table.at(table.unsigned(0)))
        return glyphs.withIndex().associate { (index, glyph) -> glyph to table.short(VALUE_SIZE * (index + 1)) }
    }

    private fun constructionsOf(coverage: Int, first: Int): Map<Int, GlyphConstruction> {
        val glyphs = GlyphCoverage.read(variants.at(variants.unsigned(coverage)))
        return glyphs.withIndex().associate { (index, glyph) ->
            glyph to constructionOf(variants.at(variants.unsigned(first + index * 2)))
        }
    }

    private fun constructionOf(table: FontBytes): GlyphConstruction {
        val sizes = List(table.unsigned(2)) { index -> table.unsigned(VALUE_SIZE * (index + 1)) }
        val assembly = table.unsigned(0).takeIf { offset -> offset > 0 }?.let(table::at)
        val parts = assembly?.let { found ->
            List(found.unsigned(VALUE_SIZE)) { index -> partOf(found.at(FIRST_PART + index * PART_SIZE)) }
        }
        return GlyphConstruction(variants = sizes, parts = parts.orEmpty())
    }

    private fun partOf(table: FontBytes): AssemblyPart = AssemblyPart(
        glyph = table.unsigned(0),
        start = table.unsigned(2),
        end = table.unsigned(VALUE_SIZE),
        length = table.unsigned(VALUE_SIZE + 2),
        isRepeated = table.unsigned(VALUE_SIZE * 2) == 1,
    )
}
