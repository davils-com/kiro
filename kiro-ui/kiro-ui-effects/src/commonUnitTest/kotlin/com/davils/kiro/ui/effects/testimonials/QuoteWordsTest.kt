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

package com.davils.kiro.ui.effects.testimonials

import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TILT: Float = 6f
private const val TOTAL: Int = 3

class QuoteWordsTest : FunSpec({
    test("a word ends where whitespace or the text follows") {
        wordEndsOf("Fast and calm.").joinToString(separator = " ") shouldBe "4 8 14"
        wordEndsOf("  two  words ").joinToString(separator = " ") shouldBe "5 12"
        wordEndsOf("").size shouldBe 0
    }

    test("the pictures behind turn by different angles within the tilt") {
        val turns = (0 until 5).map { index -> tiltOf(index = index, tilt = TILT) }
        turns.joinToString(separator = " ") shouldBe "-6.0 0.0 6.0 -3.0 3.0"
    }

    test("a step goes round at both ends") {
        stepOf(current = 2, by = 1, total = TOTAL) shouldBe 0
        stepOf(current = 0, by = -1, total = TOTAL) shouldBe 2
        stepOf(current = 1, by = 1, total = 0) shouldBe 0
    }

    test("the position names the testimonial and the count") {
        val texts = TestimonialsTexts(Theme.light().formats)
        texts.position(current = 2, total = TOTAL) shouldBe "Testimonial 2 of 3"
        texts shouldBe TestimonialsTexts(Theme.light().formats)
        texts.hashCode() shouldBe TestimonialsTexts(Theme.light().formats).hashCode()
        (texts == Any()) shouldBe false
    }

    test("a testimonial equals its copy and names its values") {
        val testimonial = Testimonial(quote = "Calm.", name = "Ada", role = "CTO")
        testimonial.copy() shouldBe testimonial
        testimonial.copy().hashCode() shouldBe testimonial.hashCode()
        (testimonial.copy(role = "CEO") == testimonial) shouldBe false
        (testimonial == Any()) shouldBe false
        testimonial.toString() shouldBe "Testimonial(quote=Calm., name=Ada, role=CTO, picture=null)"
    }
})
