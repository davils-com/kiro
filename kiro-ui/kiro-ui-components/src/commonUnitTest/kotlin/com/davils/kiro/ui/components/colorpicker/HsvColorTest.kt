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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.ui.graphics.Color
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val TOLERANCE: Float = 0.01f
private const val HUE_TOLERANCE: Float = 0.5f
private const val ORANGE_HUE: Float = 30f
private const val TEAL_HUE: Float = 180f
private const val VIOLET_HUE: Float = 270f
private const val GREEN_HUE: Float = 120f

private fun near(value: Float) = value plusOrMinus TOLERANCE

class HsvColorTest : FunSpec({
    test("makes a color out of parts that are no numbers") {
        val color = HsvColor(hue = Float.NaN, saturation = Float.NaN, value = Float.NaN, alpha = 1f)

        color.toColor() shouldBe Color.Black
    }

    test("reads the hue, the saturation and the brightness of a color") {
        val orange = HsvColor.of(Color(red = 1f, green = 0.5f, blue = 0f))
        val teal = HsvColor.of(Color(red = 0f, green = 0.5f, blue = 0.5f, alpha = 0.25f))
        val violet = HsvColor.of(Color(red = 0.5f, green = 0f, blue = 1f))

        orange.hue shouldBe (ORANGE_HUE plusOrMinus HUE_TOLERANCE)
        orange.saturation.shouldBe(expected = 1f)
        orange.value.shouldBe(expected = 1f)
        teal.hue shouldBe (TEAL_HUE plusOrMinus HUE_TOLERANCE)
        teal.value shouldBe near(value = 0.5f)
        teal.alpha shouldBe near(value = 0.25f)
        violet.hue shouldBe (VIOLET_HUE plusOrMinus HUE_TOLERANCE)
    }

    test("gives the color back") {
        val color = Color(red = 0.2f, green = 0.4f, blue = 0.6f, alpha = 0.5f)
        val back = HsvColor.of(color).toColor()

        back.red shouldBe (color.red plusOrMinus TOLERANCE)
        back.green shouldBe (color.green plusOrMinus TOLERANCE)
        back.blue shouldBe (color.blue plusOrMinus TOLERANCE)
        back.alpha shouldBe (color.alpha plusOrMinus TOLERANCE)
    }

    test("keeps the hue of a gray and the saturation of black from the color before") {
        val before = HsvColor(hue = VIOLET_HUE, saturation = 0.75f, value = 1f)
        val gray = HsvColor.of(color = Color(red = 0.5f, green = 0.5f, blue = 0.5f), fallback = before)
        val black = HsvColor.of(color = Color(red = 0f, green = 0f, blue = 0f), fallback = before)

        gray.hue.shouldBe(expected = VIOLET_HUE)
        gray.saturation.shouldBe(expected = 0f)
        black.hue.shouldBe(expected = VIOLET_HUE)
        black.saturation.shouldBe(expected = 0.75f)
        HsvColor.of(Color(red = 0f, green = 0f, blue = 0f)).hue.shouldBe(expected = 0f)
    }

    test("follows a color from outside and stays itself for its own color") {
        val held = HsvColor(hue = VIOLET_HUE, saturation = 0f, value = 1f)
        val green = Color(red = 0f, green = 1f, blue = 0f)

        (held.followed(held.toColor()) === held) shouldBe true
        held.followed(green).hue shouldBe (GREEN_HUE plusOrMinus HUE_TOLERANCE)
        held.opaque() shouldBe held
        held.copy(alpha = 0.5f).opaque() shouldBe held
    }

    test("is a value") {
        val color = HsvColor(hue = ORANGE_HUE, saturation = 0.5f, value = 0.25f)

        (color == color.copy()) shouldBe true
        (color == color.copy(hue = TEAL_HUE)) shouldBe false
        color.hashCode() shouldBe color.copy().hashCode()
        color.toString() shouldBe "HsvColor(hue=30.0, saturation=0.5, value=0.25, alpha=1.0)"
    }
})
