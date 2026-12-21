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

package com.davils.kiro.ui.components.relativetime

import com.davils.kiro.ui.components.fixture.formatsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

class RelativeTimeTextTest : FunSpec({
    val formats = formatsOf("en")
    val text = RelativeTimeText(formats)

    test("writes a date and a time as the formats do") {
        text.date(LocalDate.parse("2026-12-20")) shouldBe "2026-12-20"
        text.time(LocalTime.parse("18:30:05")) shouldBe "18:30"
    }

    test("is equal to a text of the same formats") {
        (text == RelativeTimeText(formats)) shouldBe true
        text.hashCode() shouldBe RelativeTimeText(formats).hashCode()
    }
})
