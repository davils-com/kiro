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

package com.davils.kiro.ui.media.device

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val WIDTH: Float = 104f
private const val HEIGHT: Float = 200f

private fun look(cornerRadius: Float = 0.2f): PhoneLook = PhoneLook(
    width = Dp.Unspecified,
    aspectRatio = 0.5f,
    bodyColor = Color.Black,
    bodyBorder = Border(width = Dp.Hairline, color = Color.Black),
    bezel = 0.05f,
    cornerRadius = cornerRadius,
    screenColor = Color.White,
    screenBorder = Border(width = Dp.Hairline, color = Color.Black),
    cutoutColor = Color.Black,
    cutout = Size(width = 0.3f, height = 0.1f),
    cutoutTop = 0.05f,
    buttonColor = Color.Black,
    buttonDepth = 0.02f,
    buttons = emptyList(),
)

class PhoneGeometryTest : FunSpec({
    val geometry = PhoneGeometry(width = WIDTH, height = HEIGHT, look = look())

    test("the body leaves the depth of the side buttons on both sides") {
        geometry.depth.shouldBe(expected = 2f)
        geometry.body shouldBe Rect(left = 2f, top = 0f, right = 102f, bottom = 200f)
        geometry.bodyRadius.shouldBe(expected = 20f)
    }

    test("the screen lies inside the bezel and its corners follow the body") {
        geometry.screen shouldBe Rect(left = 7f, top = 5f, right = 97f, bottom = 195f)
        geometry.screenRadius.shouldBe(expected = 15f)
        PhoneGeometry(width = WIDTH, height = HEIGHT, look = look(cornerRadius = 0.01f)).screenRadius shouldBe 0f
    }

    test("the cutout is centered below the top of the screen") {
        geometry.cutout shouldBe Rect(left = 37f, top = 10f, right = 67f, bottom = 20f)
    }

    test("a side button stands out of its edge and reaches under the body") {
        val left = PhoneButton(edge = PhoneEdge.Left, offset = 0.25f, length = 0.1f)
        val right = PhoneButton(edge = PhoneEdge.Right, offset = 0.5f, length = 0.2f)

        geometry.button(left) shouldBe Rect(left = 0f, top = 50f, right = 4f, bottom = 70f)
        geometry.button(right) shouldBe Rect(left = 100f, top = 100f, right = 104f, bottom = 140f)
    }

    test("the shape of the screen takes its radius from the width of the screen") {
        val shape = screenShapeOf(look())

        shape shouldBe ScreenShape(radius = 0.15f / 0.9f)
        shape.hashCode() shouldBe ScreenShape(radius = 0.15f / 0.9f).hashCode()
        (shape == ScreenShape(radius = 0.5f)) shouldBe false
    }
})
