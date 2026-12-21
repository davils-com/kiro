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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SPACING: Float = 4f
private const val WIDTH: Float = 200f
private const val HEIGHT: Float = 100f
private const val NEAR: Float = 3f
private const val FAR: Float = 50f
private const val OUTSIDE: Float = 500f

class StrokeBuilderTest : FunSpec({
    val size = Size(width = WIDTH, height = HEIGHT)

    test("leaves out points closer than the spacing and keeps every point inside the pad") {
        val builder = StrokeBuilder(spacing = SPACING)
        builder.start(point = Offset.Zero, size = size)
        builder.add(point = Offset(x = NEAR, y = 0f), size = size)
        builder.add(point = Offset(x = FAR, y = FAR), size = size)
        builder.add(point = Offset(x = OUTSIDE, y = -OUTSIDE), size = size)

        builder.current shouldBe listOf(Offset.Zero, Offset(x = FAR, y = FAR), Offset(x = WIDTH, y = 0f))
    }

    test("finishes a stroke in fractions of the pad and starts empty again") {
        val builder = StrokeBuilder(spacing = SPACING)
        builder.start(point = Offset(x = FAR, y = FAR), size = size)
        val stroke = builder.finish(size = size)

        stroke?.points shouldBe listOf(Offset(x = FAR / WIDTH, y = FAR / HEIGHT))
        builder.current shouldBe emptyList()
        builder.finish(size = size) shouldBe null
    }

    test("cancels a stroke and finishes nothing on a pad without a size") {
        val builder = StrokeBuilder(spacing = SPACING)
        builder.add(point = Offset(x = FAR, y = FAR), size = size)
        builder.cancel()
        builder.current shouldBe emptyList()
        builder.start(point = Offset.Zero, size = size)

        builder.finish(size = Size.Zero) shouldBe null
    }

    test("a signature is empty without strokes and without a name") {
        Signature().isEmpty shouldBe true
        Signature(typedName = " ").isEmpty shouldBe true
        Signature(typedName = "Ada").isEmpty shouldBe false
        Signature(strokes = listOf(SignatureStroke(points = emptyList()))).isEmpty shouldBe false
    }

    test("a smooth path passes from the first point to the last") {
        val points = listOf(Offset.Zero, Offset(x = FAR, y = FAR), Offset(x = WIDTH, y = 0f))
        val bounds = smoothPath(points = points).getBounds()

        "${bounds.left} ${bounds.right}" shouldBe "0.0 200.0"
        smoothPath(points = emptyList()).isEmpty shouldBe true
    }
})
