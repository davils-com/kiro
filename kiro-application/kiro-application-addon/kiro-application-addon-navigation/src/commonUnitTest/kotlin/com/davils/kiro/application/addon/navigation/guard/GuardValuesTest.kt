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

package com.davils.kiro.application.addon.navigation.guard

import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val CODE: String = "servers.locked"

private const val SECRET_ID: Long = 424_242

class GuardValuesTest : FunSpec({
    context("denials") {
        test("are compared and shown by their code") {
            Denial(CODE) shouldBe Denial(CODE)
            Denial(CODE).hashCode() shouldBe CODE.hashCode()
            Denial(CODE) shouldNotBe Denial.STACK_FULL
            Denial(CODE).equals(CODE) shouldBe false
            Denial(CODE).toString() shouldBe "Denial($CODE)"
            Denial.TOO_MANY_REDIRECTS.code shouldBe "navigation.too-many-redirects"
            Denial.NOT_A_PAGE.code shouldBe "navigation.not-a-page"
        }

        test("refuse a code that is no dotted name in lower case") {
            listOf("", "Servers", "servers locked", "x".repeat(n = 65)).forEach { code ->
                shouldThrow<IllegalArgumentException> { Denial(code) }
            }
        }
    }

    context("decisions") {
        test("never show a route") {
            GuardDecision.Allow.toString() shouldBe "Allow"
            GuardDecision.Deny(Denial(CODE)).toString() shouldBe "Deny($CODE)"
            val redirect = GuardDecision.Redirect(ServerRoute(id = SECRET_ID))
            redirect.toString() shouldBe "Redirect(ServerRoute)"
            redirect.route shouldBe ServerRoute(id = SECRET_ID)
        }
    }
})
