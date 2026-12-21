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

package com.davils.kiro.ui.components.numberinput

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class NumberTextTest : FunSpec({
    val english = NumberText(formatsOf("en"))
    val german = NumberText(decimal = ',', grouping = '.')
    val french = NumberText(decimal = ',', grouping = '\u202F')

    test("writes a whole number without a fraction and a fraction with the separator of the language") {
        english.format(value = 3.0) shouldBe "3"
        english.format(value = -2.5) shouldBe "-2.5"
        english.format(value = 1234.5) shouldBe "1234.5"
        german.format(value = 2.5) shouldBe "2,5"
    }

    test("reads the separators of the language and digits of other scripts") {
        english.parse(" 12.5 ").shouldBe(expected = 12.5)
        english.parse("1,234.5").shouldBe(expected = 1234.5)
        german.parse("12,5").shouldBe(expected = 12.5)
        german.parse("1.234,5").shouldBe(expected = 1234.5)
        french.parse("1\u202F234,5").shouldBe(expected = 1234.5)
        english.parse("\u0663.\u0665").shouldBe(expected = 3.5)
    }

    test("reads nothing from a text that is no number") {
        english.parse("") shouldBe null
        english.parse("abc") shouldBe null
        english.parse("NaN") shouldBe null
        english.parse("Infinity") shouldBe null
    }

    test("equals a text with the same separators") {
        NumberText(formatsOf("en")) shouldBe english
        NumberText(formatsOf("en")).hashCode() shouldBe english.hashCode()
        english shouldNotBe german
        german shouldNotBe french
        english shouldNotBe Any()
    }
})
