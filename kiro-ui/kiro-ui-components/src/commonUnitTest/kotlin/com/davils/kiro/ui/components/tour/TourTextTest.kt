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

package com.davils.kiro.ui.components.tour

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val TOTAL: Int = 5

class TourTextTest : FunSpec({
    val german = TourText(formatsOf("de"))

    test("says the step and the number of steps in the language") {
        german.progress(current = 2, total = TOTAL) shouldBe "Schritt 2 von 5"
        TourText(formatsOf("en")).progress(current = 1, total = TOTAL) shouldBe "Step 1 of 5"
    }

    test("equals a text of the same language") {
        german shouldBe TourText(formatsOf("de"))
        german.hashCode() shouldBe TourText(formatsOf("de")).hashCode()
        german shouldNotBe TourText(formatsOf("en"))
    }
})
