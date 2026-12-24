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

package com.davils.kiro.ui.math.speech

import com.davils.kiro.ui.math.fixture.spoken
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FormulaSpeechTest : FunSpec({
    test("says fractions, roots and powers in words") {
        spoken("""x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}""") shouldBe
            "x equals minus b plus or minus square root of b squared minus 4 a c over 2 a"
        spoken("""\sqrt[n]{x^3}""") shouldBe "root n of x cubed"
        spoken("f'(x_1)") shouldBe "f prime ( x sub 1 )"
    }

    test("says where a sum starts and ends") {
        spoken("""\sum_{n=1}^{\infty} n""") shouldBe "sum from n equals 1 to infinity n"
        spoken("""\lim_{x \to 0} x""") shouldBe "lim from x to 0 x"
    }

    test("says fences, accents, lines and signs that are struck through") {
        spoken("""\left( a \middle| b \right]""") shouldBe "( a | b ]"
        spoken("""\vec{v} \hat x \dot{y}""") shouldBe "v vector x hat y dot"
        spoken("""\overline{ab}""") shouldBe "a b with a line"
        spoken("""\not=""") shouldBe "not equals"
        spoken("""\big( \binom{n}{k}""") shouldBe "( ( n over k )"
    }

    test("says what is under a brace, in a frame and over another sign, and not what is hidden") {
        spoken("""\underbrace{a}_{b} \boxed{c} \phantom{d} \displaystyle e""") shouldBe "a sub b c e"
        spoken("""\overset{!}{=}""") shouldBe "equals to the power of !"
    }

    test("says a letter of an alphabet by its plain name, also when it was typed itself") {
        spoken("""\mathbb{R} \mathcal{L}""") shouldBe "R L"
        spoken("\uD835\uDC65") shouldBe "x"
    }

    test("speaks the language of the reader") {
        spoken(source = """\sqrt{x} \leq \frac{1}{2}""", tag = "de") shouldBe
            "Wurzel aus x kleiner oder gleich 1 durch 2"
    }
})
