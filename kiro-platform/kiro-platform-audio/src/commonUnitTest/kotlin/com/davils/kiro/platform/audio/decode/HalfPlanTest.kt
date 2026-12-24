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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.decode.internal.mpeg.HalfPlan
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.shouldBe

class HalfPlanTest : FunSpec({
    context("a plain code gives its four sizes") {
        val plans = mapOf(
            0 to listOf(0, 0, 0, 0),
            399 to listOf(4, 4, 3, 3),
            400 to listOf(0, 0, 0, 0),
            499 to listOf(4, 4, 3, 0),
            511 to listOf(3, 2, 0, 0),
        )
        withTests(plans.keys) { code ->
            HalfPlan.of(code = code, isIntensity = false).sizes shouldBe plans[code]
        }
    }

    context("a code of the intensity channel gives its sizes") {
        val plans = mapOf(
            359 to listOf(4, 5, 5, 0),
            360 to listOf(0, 0, 0, 0),
            487 to listOf(3, 3, 3, 0),
            488 to listOf(0, 0, 0, 0),
            511 to listOf(3, 2, 0, 0),
        )
        withTests(plans.keys) { code ->
            HalfPlan.of(code = code, isIntensity = true).sizes shouldBe plans[code]
        }
    }

    test("only the last plain codes are boosted") {
        val plain = listOf(0, 399, 400, 499)
        plain.none { code -> HalfPlan.of(code = code, isIntensity = false).hasBoost } shouldBe true
        HalfPlan.of(code = 500, isIntensity = false).hasBoost shouldBe true
        HalfPlan.of(code = 511, isIntensity = true).hasBoost shouldBe false
    }

    test("the counts cover every band of a granule") {
        val plans = listOf(0, 400, 500).map { code -> HalfPlan.of(code = code, isIntensity = false) } +
            listOf(0, 360, 488).map { code -> HalfPlan.of(code = code, isIntensity = true) }
        val bands = listOf(21, 36, 33)
        plans.forEach { plan -> List(bands.size) { kind -> plan.countsOf(kind).sum() } shouldBe bands }
    }
})
