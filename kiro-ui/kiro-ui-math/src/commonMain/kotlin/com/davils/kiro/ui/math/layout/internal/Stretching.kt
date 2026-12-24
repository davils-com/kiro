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

import kotlin.math.ceil

private const val OVERLAP: Float = 0.02f
private const val MOST_REPEATS: Int = 200

internal object Stretching {
    fun tall(code: Int, size: Float, scale: Float): MathBox {
        val variants = GlyphBook.tallVariants(code)
        val fitting = variants.firstOrNull { glyph -> (glyph.height + glyph.depth) * scale >= size }
        val parts = GlyphBook.parts(code)
        if (fitting == null && parts.isNotEmpty()) return assembled(parts = parts, size = size, scale = scale)
        val glyph = fitting ?: variants.lastOrNull() ?: GlyphBook.glyph(code)
        return glyph?.let { found -> MathBox.shape(glyph = found, scale = scale) } ?: MathBox.Empty
    }

    fun centered(code: Int, size: Float, style: MathStyle): MathBox {
        val box = tall(code = code, size = size, scale = style.scale)
        val shift = style.of(MathConstant.AxisHeight) - (box.height - box.depth) / 2
        return MathBox(
            width = box.width,
            height = box.height + shift,
            depth = box.depth - shift,
            children = listOf(PlacedBox(box = box, x = 0f, y = shift)),
            slant = box.slant,
        )
    }

    fun wide(code: Int, size: Float, scale: Float, isLeast: Boolean): MathBox {
        val variants = GlyphBook.wideVariants(code)
        val least = variants.firstOrNull { glyph -> glyph.ink * scale >= size }
        val most = variants.lastOrNull { glyph -> glyph.ink * scale <= size }
        val parts = GlyphBook.parts(code)
        val isBeyond = least == null && parts.isNotEmpty()
        if (isBeyond) return assembledWide(parts = parts, size = size, scale = scale)
        val found = least.takeIf { isLeast } ?: most ?: variants.firstOrNull()
        val glyph = found ?: GlyphBook.glyph(code)
        return glyph?.let { shown -> inkedAlone(glyph = shown, scale = scale) } ?: MathBox.Empty
    }

    private fun inkedAlone(glyph: Glyph, scale: Float): MathBox =
        MathBox.of(children = listOf(inked(glyph = glyph, x = 0f, scale = scale)), width = glyph.ink * scale)

    private fun inked(glyph: Glyph, x: Float, scale: Float): PlacedBox =
        PlacedBox(box = MathBox.shape(glyph = glyph, scale = scale), x = x - glyph.left * scale, y = 0f)

    private fun assembled(parts: List<GlyphPart>, size: Float, scale: Float): MathBox {
        val all = repeated(parts = parts, size = size, scale = scale)
        val overlap = overlapOf(all = all, size = size, scale = scale)
        var y = 0f
        val placed = all.mapNotNull { part ->
            val glyph = GlyphBook.glyph(part.key)
            val box = glyph?.let { found -> MathBox.shape(glyph = found, scale = scale) }
            val bottom = y
            y += part.length * scale - overlap
            box?.let { found -> PlacedBox(box = found, x = 0f, y = bottom + found.depth) }
        }
        val width = placed.maxOfOrNull { part -> part.box.width } ?: 0f
        return MathBox(width = width, height = y + overlap, depth = 0f, children = placed)
    }

    private fun assembledWide(parts: List<GlyphPart>, size: Float, scale: Float): MathBox {
        val all = repeated(parts = parts, size = size, scale = scale)
        val overlap = overlapOf(all = all, size = size, scale = scale)
        var x = 0f
        val placed = all.mapNotNull { part ->
            val glyph = GlyphBook.glyph(part.key)
            val left = x
            x += part.length * scale - overlap
            glyph?.let { found -> inked(glyph = found, x = left, scale = scale) }
        }
        return MathBox.of(children = placed, width = x + overlap)
    }

    private fun repeated(parts: List<GlyphPart>, size: Float, scale: Float): List<GlyphPart> {
        val [repeating, fixed] = parts.partition { part -> part.isRepeated }
        val least = OVERLAP * scale
        val step = repeating.sumOf { part -> (part.length * scale - least).toDouble() }
        val missing = size - fixed.sumOf { part -> (part.length * scale - least).toDouble() }
        val count = ceil(missing / step.coerceAtLeast(OVERLAP.toDouble()))
        val repeats = count.toInt().coerceIn(0..MOST_REPEATS)
        return parts.flatMap { part -> List(repeats.takeIf { part.isRepeated } ?: 1) { part } }
    }

    private fun overlapOf(all: List<GlyphPart>, size: Float, scale: Float): Float {
        val length = all.sumOf { part -> (part.length * scale).toDouble() }.toFloat()
        val joints = all.size - 1
        val limits = all.zipWithNext { left, right -> minOf(a = left.end, b = right.start) * scale }
        val most = limits.minOrNull() ?: 0f
        if (joints < 1) return 0f
        val least = minOf(a = OVERLAP * scale, b = most)
        return ((length - size) / joints).coerceIn(least..most)
    }
}
