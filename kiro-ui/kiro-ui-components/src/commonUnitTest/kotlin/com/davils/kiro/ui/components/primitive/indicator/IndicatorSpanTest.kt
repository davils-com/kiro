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

package com.davils.kiro.ui.components.primitive.indicator

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class IndicatorSpanTest : FunSpec({
    val span = IndicatorSpan(start = 100f, end = 200f)

    test("has the length between its edges, and none while they are crossed") {
        span.length.shouldBe(expected = 100f)
        IndicatorSpan(start = 200f, end = 100f).length.shouldBe(expected = 0f)
    }

    test("keeps its edges without a length") {
        span.fitted(length = null) shouldBe span
    }

    test("centers a shorter length between its edges") {
        val fitted = span.fitted(length = 40f)

        fitted.start.shouldBe(expected = 130f)
        fitted.end.shouldBe(expected = 170f)
    }

    test("never grows past its edges") {
        val fitted = span.fitted(length = 500f)

        fitted.start.shouldBe(expected = 100f)
        fitted.end.shouldBe(expected = 200f)
    }
})
