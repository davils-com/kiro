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

package com.davils.kiro.ui.effects.cursor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val DISTANCE: Float = 10f
private val area: IntSize = IntSize(width = 200, height = 100)
private val pill: IntSize = IntSize(width = 60, height = 20)

private fun placeAt(x: Float, y: Float, label: IntSize = pill): Offset =
    labelPlaceOf(pointer = Offset(x = x, y = y), label = label, area = area, distance = DISTANCE)

class LabelPlaceTest : FunSpec({
    test("the label stands to the right of the pointer and below it") {
        placeAt(x = 20f, y = 30f) shouldBe Offset(x = 30f, y = 40f)
    }

    test("the label changes to the other side before it leaves the area") {
        placeAt(x = 150f, y = 30f) shouldBe Offset(x = 90f, y = 40f)
        placeAt(x = 20f, y = 90f) shouldBe Offset(x = 30f, y = 70f)
    }

    test("a label that fits on neither side ends at the edge of the area") {
        placeAt(x = 100f, y = 30f, label = IntSize(width = 180, height = 20)) shouldBe Offset(x = 20f, y = 40f)
    }

    test("a label larger than the area stays to the right") {
        placeAt(x = 100f, y = 30f, label = IntSize(width = 240, height = 20)) shouldBe Offset(x = 110f, y = 40f)
    }
})
