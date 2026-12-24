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

import com.davils.kiro.ui.math.glyphs.GlyphData

private const val HEX: Int = 16
private const val UNITS: Float = 1000f
private const val GLYPH: String = "g"
private const val FIELDS: Int = 10

internal object GlyphBook {
    private val lines: List<List<String>> by lazy {
        val all = GlyphData.all.flatMap { part -> part.split('\n') }
        all.map { line -> line.split(' ', limit = FIELDS.takeIf { line.startsWith(GLYPH) } ?: 0) }
    }

    private val glyphs: Map<Int, Glyph> by lazy {
        linesOf(GLYPH).associate { words -> words[1].toInt(HEX) to glyphOf(words) }
    }

    private val constants: Map<String, Float> by lazy {
        linesOf("c").associate { [_, name, value] -> name to unitsOf(value) }
    }

    private val tall: Map<Int, List<Int>> by lazy { variantsOf("v") }

    private val wide: Map<Int, List<Int>> by lazy { variantsOf("h") }

    private val parts: Map<Int, List<GlyphPart>> by lazy {
        linesOf("a").associate { words -> words[1].toInt(HEX) to words.drop(2).map(::partOf) }
    }

    fun glyph(key: Int): Glyph? = glyphs[key]

    fun constant(name: MathConstant): Float = constants[name.name] ?: 0f

    fun tallVariants(key: Int): List<Glyph> = tall[key].orEmpty().mapNotNull(glyphs::get)

    fun wideVariants(key: Int): List<Glyph> = wide[key].orEmpty().mapNotNull(glyphs::get)

    fun parts(key: Int): List<GlyphPart> = parts[key].orEmpty()

    private fun linesOf(mark: String): List<List<String>> = lines.filter { words -> words.first() == mark }

    private fun variantsOf(mark: String): Map<Int, List<Int>> =
        linesOf(mark).associate { words -> words[1].toInt(HEX) to words.drop(2).map { word -> word.toInt(HEX) } }

    private fun glyphOf(words: List<String>): Glyph {
        val numbers = words.subList(fromIndex = 2, toIndex = words.lastIndex).map(::unitsOf)
        val [width, height, depth, slant, accent] = numbers
        val [left, right] = numbers.takeLast(2)
        return Glyph(
            key = words[1].toInt(HEX),
            width = width,
            height = height,
            depth = depth,
            slant = slant,
            accent = accent,
            left = left,
            right = right,
            outline = words.last(),
        )
    }

    private fun partOf(word: String): GlyphPart {
        val [key, repeated, start, end, length] = word.split(':')
        return GlyphPart(
            key = key.toInt(HEX),
            isRepeated = repeated == "1",
            start = unitsOf(start),
            end = unitsOf(end),
            length = unitsOf(length),
        )
    }

    private fun unitsOf(text: String): Float = text.toInt() / UNITS
}
