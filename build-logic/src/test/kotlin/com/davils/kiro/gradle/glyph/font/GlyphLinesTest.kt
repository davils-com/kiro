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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun drawn(operator: GlyphOperator, vararg values: Int): String {
    val pen = OutlinePen()
    pen.move(Step(x = 0, y = 0))
    GlyphLines(pen).draw(operator = operator, values = values.toList())
    return pen.outline().path.removePrefix("M0,0 ").removeSuffix(" Z")
}

class GlyphLinesTest : FunSpec({
    test("lines go to points, or across and up in turn") {
        drawn(GlyphOperator.Line, 1, 2, 3, 4) shouldBe "l1,2 l3,4"
        drawn(GlyphOperator.HorizontalLine, 1, 2, 3) shouldBe "l1,0 l0,2 l3,0"
        drawn(GlyphOperator.VerticalLine, 1, 2) shouldBe "l0,1 l2,0"
    }

    test("curves add their steps up") {
        drawn(GlyphOperator.Curve, 1, 2, 3, 4, 5, 6) shouldBe "c1,2,4,6,9,12"
        drawn(GlyphOperator.CurvesThenLine, 1, 2, 3, 4, 5, 6, 7, 8) shouldBe "c1,2,4,6,9,12 l7,8"
        drawn(GlyphOperator.LinesThenCurve, 7, 8, 1, 2, 3, 4, 5, 6) shouldBe "l7,8 c1,2,4,6,9,12"
    }

    test("curves that start and end straight need fewer numbers") {
        drawn(GlyphOperator.HorizontalCurves, 1, 2, 3, 4) shouldBe "c1,0,3,3,7,3"
        drawn(GlyphOperator.HorizontalCurves, 9, 1, 2, 3, 4) shouldBe "c1,9,3,12,7,12"
        drawn(GlyphOperator.VerticalCurves, 9, 1, 2, 3, 4) shouldBe "c9,1,11,4,11,8"
        drawn(GlyphOperator.HorizontalStart, 1, 2, 3, 4) shouldBe "c1,0,3,3,3,7"
        drawn(GlyphOperator.VerticalStart, 1, 2, 3, 4, 5) shouldBe "c0,1,2,4,6,9"
    }

    test("a flex is two curves that end where they began") {
        drawn(GlyphOperator.HorizontalFlex, 1, 2, 3, 4, 5, 6, 7) shouldBe "c1,0,3,3,7,3 c5,0,11,-3,18,-3"
        drawn(GlyphOperator.Flex, 1, 0, 1, 1, 1, 0, 1, 0, 1, -1, 1, 0, 50) shouldBe "c1,0,2,1,3,1 c1,0,2,-1,3,-1"
        drawn(GlyphOperator.ShortFlex, 1, 1, 1, 1, 1, 1, 1, -1, 1) shouldBe "c1,1,2,2,3,2 c1,0,2,-1,3,-2"
        drawn(GlyphOperator.CornerFlex, 1, 0, 1, 1, 1, 0, 1, 0, 1, 0, 7) shouldBe "c1,0,2,1,3,1 c1,0,2,0,9,-1"
        drawn(GlyphOperator.CornerFlex, 0, 1, 1, 1, 0, 1, 0, 1, 0, 1, 7) shouldBe "c0,1,1,2,1,3 c0,1,0,2,-1,9"
    }
})
