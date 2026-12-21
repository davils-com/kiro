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

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HUE: Float = 209.6f

class ColorPickerTextTest : FunSpec({
    val english = ColorPickerText(formatsOf("en"))

    test("says the values of the parts") {
        english.area(saturation = 0.4f, brightness = 0.8f) shouldBe "Saturation 40%, brightness 80%"
        english.hue(hue = HUE) shouldBe "210°"
        english.alpha(alpha = 0.5f) shouldBe "50%"
        english.swatch(hex = "#3B82F6") shouldBe "Color #3B82F6"
    }

    test("speaks German when the formats do") {
        val german = ColorPickerText(formatsOf("de"))

        german.swatch(hex = "#3B82F6") shouldBe "Farbe #3B82F6"
    }

    test("is equal to a text of the same formats") {
        val formats = formatsOf("en")

        (ColorPickerText(formats) == ColorPickerText(formats)) shouldBe true
        ColorPickerText(formats).hashCode() shouldBe ColorPickerText(formats).hashCode()
    }
})
