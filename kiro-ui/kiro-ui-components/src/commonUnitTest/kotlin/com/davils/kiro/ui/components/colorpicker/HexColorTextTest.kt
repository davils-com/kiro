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
import io.kotest.matchers.shouldBe

private const val BLUE: Long = 0xFF3B82F6
private const val HALF_BLUE: Long = 0x803B82F6
private const val BLUE_TEXT: String = "#3B82F6"
private const val HALF_BLUE_TEXT: String = "#3B82F680"

class HexColorTextTest : FunSpec({
    val opaque = HexColorText(isAlphaAllowed = false)
    val translucent = HexColorText(isAlphaAllowed = true)

    test("writes a color as six digits, and its opacity as two more when it is allowed and not full") {
        opaque.format(Color(BLUE)) shouldBe BLUE_TEXT
        opaque.format(Color(HALF_BLUE)) shouldBe BLUE_TEXT
        translucent.format(Color(BLUE)) shouldBe BLUE_TEXT
        translucent.format(Color(HALF_BLUE)) shouldBe HALF_BLUE_TEXT
        opaque.format(Color(red = 0, green = 0, blue = 0)) shouldBe "#000000"
    }

    test("reads six and eight digits with or without the sign, in any case") {
        opaque.parse("#3b82f6") shouldBe Color(BLUE)
        opaque.parse(" 3B82F6 ") shouldBe Color(BLUE)
        translucent.parse(HALF_BLUE_TEXT) shouldBe Color(HALF_BLUE)
        opaque.parse(HALF_BLUE_TEXT) shouldBe Color(BLUE)
    }

    test("reads the short forms unless they are not wanted") {
        opaque.parse("#fa0") shouldBe Color(red = 255, green = 170, blue = 0)
        translucent.parse("fa08") shouldBe Color(red = 255, green = 170, blue = 0, alpha = 136)
        opaque.parse(text = "#fa0", isShortAllowed = false) shouldBe null
    }

    test("refuses what is no color") {
        opaque.parse("") shouldBe null
        opaque.parse("#12") shouldBe null
        opaque.parse("#12345") shouldBe null
        opaque.parse("#GGGGGG") shouldBe null
        opaque.parse("#1234567") shouldBe null
    }

    test("is equal to a text with the same rule") {
        (opaque == HexColorText(isAlphaAllowed = false)) shouldBe true
        (opaque == translucent) shouldBe false
        opaque.hashCode() shouldBe HexColorText(isAlphaAllowed = false).hashCode()
    }
})
