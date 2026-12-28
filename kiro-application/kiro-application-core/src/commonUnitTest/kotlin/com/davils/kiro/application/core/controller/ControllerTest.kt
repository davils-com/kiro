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

package com.davils.kiro.application.core.controller

import com.davils.kiro.application.core.fixture.Counter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow

class ControllerTest : FunSpec({
    context("a controller") {
        test("starts with its initial state and shows every change") {
            val counter = Counter()
            counter.state.value shouldBe 1
            counter.count()
            counter.state.value shouldBe 2
        }

        test("offers its state for reading only") {
            val state: Any = Counter().state
            (state is MutableStateFlow<*>) shouldBe false
        }

        test("is named when there is none") {
            NoController.state.value shouldBe Unit
            NoController.toString() shouldBe "NoController"
        }
    }
})
