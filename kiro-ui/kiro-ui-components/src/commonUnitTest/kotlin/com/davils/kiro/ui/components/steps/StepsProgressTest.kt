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

package com.davils.kiro.ui.components.steps

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class StepsProgressTest : FunSpec({
    val free = StepsProgress(current = 1, isLinear = false)
    val linear = StepsProgress(current = 1, isLinear = true)

    test("marks the steps before the current one as done and those after it as still to come") {
        free.statusOf(index = 0) shouldBe StepStatus.Completed
        free.statusOf(index = 1) shouldBe StepStatus.Current
        free.statusOf(index = 2) shouldBe StepStatus.Upcoming
        free.isDone(index = 0) shouldBe true
        free.isDone(index = 1) shouldBe false
    }

    test("marks every step as done once the current place lies behind the last") {
        StepsProgress(current = 3, isLinear = false).statusOf(index = 2) shouldBe StepStatus.Completed
    }

    test("opens every step unless the steps are linear") {
        free.isReachable(index = 3) shouldBe true
        linear.isReachable(index = 0) shouldBe true
        linear.isReachable(index = 2) shouldBe true
        linear.isReachable(index = 3) shouldBe false
    }
})
