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

import com.davils.kiro.application.core.fixture.Eager
import com.davils.kiro.application.core.fixture.Errand
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class ControllerTest : FunSpec({
    context("a controller nobody started") {
        test("does nothing, and says where its work belongs") {
            shouldThrow<IllegalStateException> { Eager() }.message shouldContain "onStart"
            val errand = Errand()
            shouldThrow<IllegalStateException> { errand.work { } }.message shouldContain "onStart"
            errand.lifecycle.value shouldBe ControllerLifecycle.Created
        }
    }

    context("no controller") {
        test("is named") {
            NoController.toString() shouldBe "NoController"
            NoController.lifecycle.value shouldBe ControllerLifecycle.Created
        }
    }
})
