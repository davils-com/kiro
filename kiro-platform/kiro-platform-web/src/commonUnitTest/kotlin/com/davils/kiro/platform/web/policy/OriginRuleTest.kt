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

package com.davils.kiro.platform.web.policy

import com.davils.kiro.platform.web.address.WebOrigin
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val ONE: String = "https://example.com"
private const val BELOW: String = "https://*.example.com"
private const val BELOW_PORT: String = "https://*.example.com:81"

private fun covers(rule: String, origin: String): Boolean =
    OriginRule.parse(rule).covers(WebOrigin.parse(origin).shouldNotBeNull())

class OriginRuleTest : FunSpec({
    test("a rule covers exactly its origin") {
        covers(rule = ONE, origin = ONE) shouldBe true
        covers(rule = ONE, origin = "https://docs.example.com") shouldBe false
        covers(rule = ONE, origin = ONE.replace(oldValue = "https", newValue = "http")) shouldBe false
        covers(rule = ONE, origin = "https://example.com:8443") shouldBe false
        covers(rule = ONE, origin = "https://example.com.evil.com") shouldBe false
    }

    test("a star covers the hosts below, not the one it stands before") {
        covers(rule = BELOW, origin = "https://a.b.example.com") shouldBe true
        covers(rule = BELOW, origin = ONE) shouldBe false
        covers(rule = BELOW, origin = "https://evilexample.com") shouldBe false
        covers(rule = BELOW_PORT, origin = "https://a.example.com") shouldBe false
    }

    listOf(
        "https://*.com",
        "https://*",
        "https://a.*.com",
        "*.example.com",
        "https://*.[::1]",
        "nonsense",
    ).forEach { text ->
        test("'$text' is no rule") {
            shouldThrow<IllegalArgumentException> { OriginRule.parse(text) }
        }
    }

    test("a rule is written the way it is read") {
        OriginRule.parse(BELOW_PORT).toString() shouldBe BELOW_PORT
        OriginRule.parse(ONE).toString() shouldBe ONE
    }
})
