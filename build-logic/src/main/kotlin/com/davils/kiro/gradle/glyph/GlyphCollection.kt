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

package com.davils.kiro.gradle.glyph

import com.davils.kiro.gradle.glyph.font.GlyphConstruction
import com.davils.kiro.gradle.glyph.font.MathFont

private const val FIRST_HIDDEN: Int = 0x110000
private const val HEX: Int = 16

internal class GlyphCollection(private val font: MathFont, codes: List<Int>) {
    private val keys: MutableMap<Int, Int> = linkedMapOf()

    private val roots: Map<Int, Int> = codes.associateWith { code ->
        requireNotNull(font.glyphOf(code)) { "The font has no glyph for ${code.toString(HEX)}" }
    }

    init {
        roots.forEach { (code, glyph) -> keys.putIfAbsent(glyph, code) }
        val constructions = listOf(font.math.tall, font.math.wide)
        roots.values.flatMap { glyph -> constructions.mapNotNull { found -> found[glyph] } }.forEach { construction ->
            val glyphs = construction.variants + construction.parts.map { part -> part.glyph }
            glyphs.forEach { glyph -> keys.putIfAbsent(glyph, FIRST_HIDDEN + glyph) }
        }
    }

    fun lines(): List<String> = buildList {
        font.math.constants.forEach { (name, value) -> add("c $name $value") }
        keys.forEach { (glyph, key) -> add(glyphLine(key = key, glyph = glyph)) }
        roots.forEach { (code, glyph) ->
            if (keys[glyph] != code) add(glyphLine(key = code, glyph = glyph))
            font.math.tall[glyph]?.let { found -> addAll(linesOf(mark = "v", code = code, construction = found)) }
            font.math.wide[glyph]?.let { found -> addAll(linesOf(mark = "h", code = code, construction = found)) }
        }
    }

    private fun glyphLine(key: Int, glyph: Int): String {
        val outline = font.outlineOf(glyph)
        val advance = font.widthOf(glyph)
        val isMark = advance == 0
        val width = (outline.right - outline.left).takeIf { isMark } ?: advance
        val middle = ((outline.left + outline.right) / 2).takeIf { isMark } ?: (advance / 2)
        val accent = font.math.accents[glyph] ?: middle
        val slant = font.math.slants[glyph] ?: 0
        val numbers = listOf(width, outline.top, -outline.bottom, slant, accent, outline.left, outline.right)
        return "g ${hex(key)} ${numbers.joinToString(separator = " ")} ${outline.path}"
    }

    private fun linesOf(mark: String, code: Int, construction: GlyphConstruction): List<String> {
        val variants = construction.variants.joinToString(separator = " ") { glyph -> hex(keyOf(glyph)) }
        val parts = construction.parts.joinToString(separator = " ") { part ->
            val repeated = 1.takeIf { part.isRepeated } ?: 0
            listOf(hex(keyOf(part.glyph)), repeated, part.start, part.end, part.length).joinToString(separator = ":")
        }
        return listOfNotNull("$mark ${hex(code)} $variants", "a ${hex(code)} $parts".takeIf { parts.isNotEmpty() })
    }

    private fun keyOf(glyph: Int): Int = keys[glyph] ?: (FIRST_HIDDEN + glyph)

    private fun hex(number: Int): String = number.toString(HEX)
}
