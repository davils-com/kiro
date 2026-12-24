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

package com.davils.kiro.ui.math.layout

import com.davils.kiro.ui.math.layout.internal.Glyph
import com.davils.kiro.ui.math.layout.internal.GlyphBook
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThan
import org.jetbrains.skia.Data
import org.jetbrains.skia.Font
import org.jetbrains.skia.FontMgr
import kotlin.math.abs

private const val FONT: String = "/STIXTwoMath-Regular.otf"
private const val CHARACTERS: String = "/characters.txt"
private const val UNITS: Float = 1000f
private const val HEX: Int = 16
private const val TOLERANCE: Float = 0.002f
private const val LEAST: Int = 1000

private fun bytesOf(name: String): ByteArray {
    val stream = checkNotNull(Glyph::class.java.getResourceAsStream(name))
    return stream.use { input -> input.readBytes() }
}

private fun codes(): List<Int> {
    val text = bytesOf(CHARACTERS).decodeToString()
    val ranges = text.split(' ', '\n')
    val written = ranges.filter { range -> range.isNotEmpty() }
    return written.flatMap { range -> range.substringBefore('-').toInt(HEX)..range.substringAfter('-').toInt(HEX) }
}

private fun Font.differs(code: Int): Boolean {
    val glyph = checkNotNull(GlyphBook.glyph(code))
    val shape = shortArrayOf(getUTF32Glyph(code))
    val bounds = checkNotNull(getPath(shape.first())).use { path -> path.computeTightBounds() }
    val advance = getWidths(shape).first()
    val pairs = listOf(
        glyph.width to (advance.takeIf { value -> value > 0f } ?: bounds.width),
        glyph.height to -bounds.top,
        glyph.depth to bounds.bottom,
        glyph.left to bounds.left,
        glyph.right to bounds.right,
    )
    return pairs.any { [own, other] -> abs(own - other / UNITS) > TOLERANCE }
}

class GlyphBookTest : FunSpec({
    test("the glyphs are those of the font, as another reader of fonts sees them") {
        val codes = codes()
        codes.size shouldBeGreaterThan LEAST

        val different = Data.makeFromBytes(bytesOf(FONT)).use { data ->
            FontMgr.default.makeFromData(data).use { typeface ->
                Font(typeface = typeface, size = UNITS).use { font -> codes.filter(font::differs) }
            }
        }
        different.map { code -> code.toString(HEX) }.shouldBeEmpty()
    }
})
