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

import androidx.compose.ui.input.key.Key
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val TOLERANCE: Float = 0.0001f
private const val LARGE: Int = 10

private fun near(value: Float) = value plusOrMinus TOLERANCE

class ColorAreaKeysTest : FunSpec({
    val keys = ColorAreaKeys(largeSteps = LARGE)
    val color = HsvColor(hue = 0f, saturation = 0.5f, value = 0.5f)

    test("moves the saturation sideways and the brightness up and down by a hundredth") {
        keys.target(key = Key.DirectionRight, color = color, isLarge = false)?.saturation shouldBe
            near(value = 0.51f)
        keys.target(key = Key.DirectionLeft, color = color, isLarge = false)?.saturation shouldBe
            near(value = 0.49f)
        keys.target(key = Key.DirectionUp, color = color, isLarge = false)?.value shouldBe
            near(value = 0.51f)
        keys.target(key = Key.DirectionDown, color = color, isLarge = false)?.value shouldBe
            near(value = 0.49f)
    }

    test("moves by the large step with Shift and with the Page keys") {
        keys.target(key = Key.DirectionRight, color = color, isLarge = true)?.saturation shouldBe
            near(value = 0.6f)
        keys.target(key = Key.DirectionDown, color = color, isLarge = true)?.value shouldBe
            near(value = 0.4f)
        keys.target(key = Key.PageUp, color = color, isLarge = false)?.value shouldBe near(value = 0.6f)
        keys.target(key = Key.PageDown, color = color, isLarge = false)?.value shouldBe near(value = 0.4f)
    }

    test("gives the ends of the saturation with Home and End and stays inside the area") {
        val corner = color.copy(saturation = 1f, value = 0f)

        keys.target(key = Key.MoveHome, color = color, isLarge = false)?.saturation.shouldBe(expected = 0f)
        keys.target(key = Key.MoveEnd, color = color, isLarge = false)?.saturation.shouldBe(expected = 1f)
        keys.target(key = Key.DirectionRight, color = corner, isLarge = true)?.saturation.shouldBe(expected = 1f)
        keys.target(key = Key.DirectionDown, color = corner, isLarge = false)?.value.shouldBe(expected = 0f)
        keys.target(key = Key.A, color = color, isLarge = false) shouldBe null
    }
})
