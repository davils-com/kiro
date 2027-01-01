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

package com.davils.kiro.ui.terminal.drawing.internal

import androidx.compose.ui.geometry.Rect
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private val BOX = SignBox(width = 16, height = 40, line = 2)

private val WHOLE = Rect(left = 0f, top = 0f, right = BOX.width.toFloat(), bottom = BOX.height.toFloat())

private fun boundsOf(code: Int): Rect {
    val shape = SignShapes.of(code, BOX).shouldNotBeNull()
    return shape.path.getBounds()
}

class SignShapesTest : FunSpec({
    test("every line, block, dot and arrow has a shape within its cell") {
        val codes = (0x2500..0x259F) + (0x2801..0x28FF) + (0x1FB00..0x1FB3B) + (0xE0B0..0xE0BF)
        codes.forEach { code ->
            SignShapes.isDrawn(code) shouldBe true
            val bounds = boundsOf(code)
            val isInside = bounds.left >= 0 && bounds.right <= BOX.width
            isInside shouldBe true
            (bounds.top >= 0 && bounds.bottom <= BOX.height) shouldBe true
        }
    }

    test("a letter has none") {
        SignShapes.isDrawn('a'.code) shouldBe false
        SignShapes.of('a'.code, BOX).shouldBeNull()
    }

    test("lines reach the edges, so they meet those of the next cell") {
        boundsOf('\u2500'.code).width shouldBe BOX.width.toFloat()
        boundsOf('\u2502'.code).height shouldBe BOX.height.toFloat()
        boundsOf('\u256C'.code) shouldBe WHOLE
        boundsOf('\u2588'.code) shouldBe WHOLE
    }
})
