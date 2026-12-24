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

internal class MathBox(
    val width: Float,
    val height: Float,
    val depth: Float,
    val children: List<PlacedBox> = emptyList(),
    val ink: MathInk? = null,
    val slant: Float = 0f,
    val accent: Float = width / 2,
    val isSingle: Boolean = false,
) {
    val total: Float get() = height + depth

    companion object {
        val Empty: MathBox = MathBox(width = 0f, height = 0f, depth = 0f)

        fun space(width: Float): MathBox = MathBox(width = width, height = 0f, depth = 0f)

        fun bar(width: Float, height: Float): MathBox =
            MathBox(width = width, height = height, depth = 0f, ink = MathInk.Bar(width = width, height = height))

        fun shape(glyph: Glyph, scale: Float): MathBox = MathBox(
            width = glyph.width * scale,
            height = glyph.height * scale,
            depth = glyph.depth * scale,
            ink = MathInk.Shape(glyph = glyph, scale = scale),
            slant = glyph.slant * scale,
            accent = glyph.accent * scale,
            isSingle = true,
        )

        fun of(children: List<PlacedBox>, width: Float): MathBox = MathBox(
            width = width,
            height = children.maxOfOrNull { child -> child.box.height + child.y } ?: 0f,
            depth = children.maxOfOrNull { child -> child.box.depth - child.y } ?: 0f,
            children = children,
        )

        fun row(boxes: List<MathBox>): MathBox {
            var x = 0f
            val placed = boxes.map { box -> PlacedBox(box = box, x = x, y = 0f).also { x += box.width } }
            return of(children = placed, width = x)
        }
    }
}
