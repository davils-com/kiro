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

package com.davils.kiro.ui.components.dial

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DialTextTest : FunSpec({
    val english = DialText(formatsOf("en"))

    test("writes an angle with the sign of degrees and a number as the language does") {
        english.angle(value = 45f) shouldBe "45°"
        english.angle(value = 22.5f) shouldBe "22.5°"
        english.number(value = 0.1f) shouldBe "0.1"
        english.number(value = -0.25f) shouldBe "-0.25"
        english.number(value = 28f) shouldBe "28"
    }

    test("is equal to a text of the same formats") {
        val formats = formatsOf("en")

        (DialText(formats) == DialText(formats)) shouldBe true
        DialText(formats).hashCode() shouldBe DialText(formats).hashCode()
    }
})
