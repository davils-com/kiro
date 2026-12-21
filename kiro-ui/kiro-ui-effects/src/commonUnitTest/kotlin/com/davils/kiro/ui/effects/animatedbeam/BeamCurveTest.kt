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

package com.davils.kiro.ui.effects.animatedbeam

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val start: Offset = Offset(x = 0f, y = 0f)
private val end: Offset = Offset(x = 100f, y = 0f)

class BeamCurveTest : FunSpec({
    test("the control point lies on the middle of a straight track") {
        controlOf(start = start, end = end, curvature = 0f) shouldBe Offset(x = 50f, y = 0f)
    }

    test("a curvature bends the middle away by its share of the distance, a negative one to the other side") {
        controlOf(start = start, end = end, curvature = 0.5f) shouldBe Offset(x = 50f, y = 50f)
        controlOf(start = start, end = end, curvature = -0.5f) shouldBe Offset(x = 50f, y = -50f)
    }

    test("a traced track runs from the start to the end") {
        val path = Path()
        path.traceBeam(start = start, end = end, curvature = 0f)
        val bounds = path.getBounds()
        "${bounds.left} ${bounds.right} ${bounds.height}" shouldBe "0.0 100.0 0.0"
    }
})
