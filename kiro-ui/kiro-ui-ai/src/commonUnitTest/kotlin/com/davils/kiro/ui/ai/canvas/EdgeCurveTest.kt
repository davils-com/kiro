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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.shouldBe

private const val CURVE: Float = 40f
private const val HALF: Float = 0.5f
private const val END: Float = 80f

class EdgeCurveTest : FunSpec({
    test("leaves the start to the right and enters the end from the left") {
        val curve = EdgeCurve(start = Offset(x = 0f, y = 0f), end = Offset(x = 200f, y = 100f), curve = CURVE)

        curve.first shouldBe Offset(x = 100f, y = 0f)
        curve.second shouldBe Offset(x = 100f, y = 100f)
    }

    test("bends at least by its curve when the ends are close or backwards") {
        val curve = EdgeCurve(start = Offset(x = 100f, y = 0f), end = Offset(x = 60f, y = 50f), curve = CURVE)

        curve.first shouldBe Offset(x = 140f, y = 0f)
        curve.second shouldBe Offset(x = 20f, y = 50f)
    }

    test("runs from its start to its end") {
        val curve = EdgeCurve(start = Offset(x = 0f, y = 0f), end = Offset(x = 200f, y = 100f), curve = CURVE)

        curve.pointAt(fraction = 0f) shouldBe curve.start
        curve.pointAt(fraction = 1f) shouldBe curve.end
        curve.pointAt(fraction = HALF) shouldBe Offset(x = 100f, y = 50f)
        curve.pointAt(fraction = 2f) shouldBe curve.end
    }

    test("writes itself into a path") {
        val path = Path()

        EdgeCurve(start = Offset.Zero, end = Offset(x = END, y = 30f), curve = CURVE).pathInto(path)

        path.isEmpty.shouldBeFalse()
        path.getBounds().right shouldBe END
    }
})
