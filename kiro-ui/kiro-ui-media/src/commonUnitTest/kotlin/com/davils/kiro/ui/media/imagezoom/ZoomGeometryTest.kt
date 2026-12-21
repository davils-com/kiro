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

package com.davils.kiro.ui.media.imagezoom

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val WIDTH: Float = 1000f
private const val HEIGHT: Float = 600f
private const val MARGIN: Float = 50f
private const val WIDE: Float = 4f
private const val SQUARE: Float = 1f
private const val ORIGIN_WIDTH: Float = 300f
private const val ORIGIN_HEIGHT: Float = 200f

class ZoomGeometryTest : FunSpec({
    val window = Size(width = WIDTH, height = HEIGHT)

    test("a wide picture fills the width inside the margin and stands in the middle") {
        val rect = fittedIn(window = window, margin = MARGIN, aspect = WIDE)

        "${rect.left} ${rect.top} ${rect.right} ${rect.bottom}" shouldBe "50.0 187.5 950.0 412.5"
    }

    test("a square picture fills the height inside the margin") {
        val rect = fittedIn(window = window, margin = MARGIN, aspect = SQUARE)

        "${rect.left} ${rect.top} ${rect.right} ${rect.bottom}" shouldBe "250.0 50.0 750.0 550.0"
    }

    test("the proportions come from the picture, else from its place, else it is square") {
        val origin = Rect(left = 0f, top = 0f, right = ORIGIN_WIDTH, bottom = ORIGIN_HEIGHT)

        aspectOf(intrinsic = Size(width = WIDE, height = 1f), origin = origin) shouldBe WIDE
        aspectOf(intrinsic = Size.Unspecified, origin = origin) shouldBe ORIGIN_WIDTH / ORIGIN_HEIGHT
        aspectOf(intrinsic = Size.Zero, origin = Rect.Zero) shouldBe 1f
    }
})
