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

package com.davils.kiro.ui.effects.tiltcard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val WIDTH: Int = 200
private const val HEIGHT: Int = 100

private val card: IntSize = IntSize(width = WIDTH, height = HEIGHT)

class TiltFractionTest : FunSpec({
    test("the fraction runs from minus one at the start to one at the end of each side") {
        tiltFractionOf(position = Offset(x = WIDTH / 2f, y = HEIGHT / 2f), size = card) shouldBe Offset.Zero
        tiltFractionOf(position = Offset.Zero, size = card) shouldBe Offset(x = -1f, y = -1f)
        tiltFractionOf(position = Offset(x = WIDTH.toFloat(), y = HEIGHT / 4f), size = card) shouldBe
            Offset(x = 1f, y = -0.5f)
    }

    test("a pointer outside the card and a card without size give no more than the edge") {
        val outside = Offset(x = -WIDTH.toFloat(), y = HEIGHT * 2f)
        tiltFractionOf(position = outside, size = card) shouldBe Offset(x = -1f, y = 1f)
        tiltFractionOf(position = Offset(x = 1f, y = 1f), size = IntSize.Zero) shouldBe Offset.Zero
    }
})
