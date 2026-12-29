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

package com.davils.kiro.application.testing

import com.davils.kiro.application.core.controller.ControllerLifecycle
import com.davils.kiro.application.testing.fixture.Bell
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val BROKEN: String = "broken"

private const val START: String = "start"

private const val STOP: String = "stop"

class ControllersTest : FunSpec({
    context("a controller in a test") {
        test("is started, works and is stopped") {
            val rings = mutableListOf<String>()
            val bell = Bell(rings)
            runController(bell) { controller ->
                controller.lifecycle.value shouldBe ControllerLifecycle.Started
                controller.ring()
            }
            rings shouldBe listOf(START, "ring", STOP)
        }

        test("fails the test with a failure of its work, after it stopped") {
            val rings = mutableListOf<String>()
            val bell = Bell(rings = rings, failure = IllegalStateException(BROKEN))
            shouldThrow<IllegalStateException> { runController(bell) { controller -> controller.ring() } }
                .message shouldBe BROKEN
            rings shouldBe listOf(START, STOP)
        }

        test("is stopped when the test fails") {
            val rings = mutableListOf<String>()
            shouldThrow<IllegalStateException> { runController(Bell(rings)) { error(BROKEN) } }.message shouldBe BROKEN
            rings shouldBe listOf(START, STOP)
        }
    }
})
