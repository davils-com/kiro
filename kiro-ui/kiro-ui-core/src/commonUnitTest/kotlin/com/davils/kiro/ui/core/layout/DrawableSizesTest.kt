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

package com.davils.kiro.ui.core.layout

import androidx.compose.ui.unit.Constraints
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LARGEST: Int = 262_142

private const val BESIDE_LARGEST: Int = 8_190

private const val LARGE: Int = 65_534

private const val BESIDE_LARGE: Int = 32_766

private const val LONGEST: Int = 16_777_215

private const val SIDE: Int = 400

class DrawableSizesTest : FunSpec({
    test("a size is drawable as long as both sides fit into one measurement") {
        isDrawable(width = LARGEST, height = BESIDE_LARGEST) shouldBe true
        isDrawable(width = BESIDE_LARGE, height = LARGE) shouldBe true
        isDrawable(width = 0, height = 0) shouldBe true
        isDrawable(width = LARGEST, height = BESIDE_LARGEST + 1) shouldBe false
        isDrawable(width = LARGEST + 1, height = 0) shouldBe false
        isDrawable(width = LARGE, height = LARGE) shouldBe false
        isDrawable(width = Int.MAX_VALUE, height = Int.MAX_VALUE) shouldBe false
    }

    test("a negative side is not drawable") {
        isDrawable(width = -1, height = SIDE) shouldBe false
        isDrawable(width = SIDE, height = -1) shouldBe false
    }

    test("constraints that can be represented stay as they are") {
        fittingConstraints() shouldBe Constraints()
        fittingConstraints(minWidth = 1, maxWidth = SIDE, minHeight = 2, maxHeight = LARGE) shouldBe
            Constraints(minWidth = 1, maxWidth = SIDE, minHeight = 2, maxHeight = LARGE)
    }

    test("a width that is too large becomes the largest one, and the height what fits beside it") {
        fittingConstraints(
            minWidth = Int.MAX_VALUE - 1,
            maxWidth = Int.MAX_VALUE - 1,
            minHeight = LARGE,
            maxHeight = LARGE,
        ) shouldBe Constraints.fixed(width = LARGEST, height = BESIDE_LARGEST)
    }

    test("a negative side counts as nothing and the largest side is never below the smallest") {
        fittingConstraints(minWidth = -SIDE, maxWidth = -1, minHeight = SIDE, maxHeight = 1) shouldBe
            Constraints.fixed(width = 0, height = SIDE)
    }

    test("a length stays within what a layout can report") {
        drawableLength(SIDE.toLong()) shouldBe SIDE
        drawableLength(-1L) shouldBe 0
        drawableLength(Long.MAX_VALUE) shouldBe LONGEST
    }
})
