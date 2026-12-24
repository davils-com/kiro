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

private const val HEADER_SIZE: Int = 2
private const val CHAR_STRINGS: Int = 17
private const val PRIVATE: Int = 18
private const val SUBROUTINES: Int = 19

internal class CompactFont(table: FontBytes) {
    private val names = table.at(table.byte(HEADER_SIZE))
    private val tops = names.at(FontIndex(names).end)
    private val strings = tops.at(FontIndex(tops).end)
    private val global = FontIndex(strings.at(FontIndex(strings).end))
    private val top = FontDictionary(FontIndex(tops)[0])
    private val glyphs = FontIndex(table.at(valueOf(CHAR_STRINGS).first()))
    private val local: FontIndex? = localOf(table)

    fun outlineOf(glyph: Int): Outline = GlyphProgram(global = global, local = local).run(glyphs[glyph])

    private fun valueOf(operator: Int): List<Int> =
        requireNotNull(top[operator]) { "The font has no entry $operator" }

    private fun localOf(table: FontBytes): FontIndex? {
        val (size, offset) = valueOf(PRIVATE)
        val bytes = table.at(offset)
        val entry = FontDictionary(FontEntry(bytes = bytes, length = size))[SUBROUTINES] ?: return null
        return FontIndex(bytes.at(entry.first()))
    }
}
