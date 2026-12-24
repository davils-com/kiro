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

import java.nio.ByteBuffer

private const val TABLE_COUNT: Int = 4
private const val FIRST_TABLE: Int = 12
private const val TABLE_SIZE: Int = 16
private const val TAG_SIZE: Int = 4
private const val TABLE_OFFSET: Int = 8

internal class MathFont(bytes: ByteArray) {
    private val file = FontBytes(ByteBuffer.wrap(bytes))
    private val characters = CharacterMap(table("cmap"))
    private val metrics = HorizontalMetrics(header = table("hhea"), widths = table("hmtx"))
    private val outlines = CompactFont(table("CFF "))

    val math: MathTable = MathTable(table("MATH"))

    fun glyphOf(code: Int): Int? = characters.glyphOf(code)

    fun widthOf(glyph: Int): Int = metrics.widthOf(glyph)

    fun outlineOf(glyph: Int): Outline = outlines.outlineOf(glyph)

    private fun table(tag: String): FontBytes {
        val entries = (0 until file.unsigned(TABLE_COUNT)).map { index -> FIRST_TABLE + index * TABLE_SIZE }
        val entry = entries.firstOrNull { offset -> file.text(offset = offset, length = TAG_SIZE) == tag }
        val found = requireNotNull(entry) { "The font has no table $tag" }
        return file.at(file.int(found + TABLE_OFFSET))
    }
}
