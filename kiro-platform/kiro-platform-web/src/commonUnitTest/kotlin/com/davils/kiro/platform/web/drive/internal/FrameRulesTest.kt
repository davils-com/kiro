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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val PAGE: String = "https://a.com"
private const val HOST: String = "https://me.com"
private const val OWN: String = "allow-same-origin"

class FrameRulesTest : FunSpec({
    val foreign = WebOrigin.parse(PAGE).shouldNotBeNull()
    val policy = webPolicy {
        pages { allow(PAGE) }
        permit(WebPermission.Camera) { allow(PAGE) }
        permit(WebPermission.Location) { allow("https://b.com") }
    }

    test("a frame never shares the origin of the application") {
        val rules = FrameRules(policy)

        rules.sandboxOf(origin = foreign, here = HOST) shouldContain OWN
        rules.sandboxOf(origin = foreign, here = PAGE) shouldNotContain OWN
        rules.sandboxOf(origin = WebOrigin.Text, here = HOST) shouldNotContain OWN
        rules.sandboxOf(origin = WebOrigin.Application, here = HOST) shouldNotContain OWN
        rules.sandboxOf(origin = foreign, here = HOST) shouldNotContain "top-navigation"
        rules.sandboxOf(origin = foreign, here = HOST) shouldNotContain "popups"
        FrameRules(webPolicy { isScriptAllowed = false }).sandboxOf(foreign, "x") shouldNotContain "allow-scripts"
    }

    test("a frame that may lead to the application shares no origin at all") {
        val everywhere = FrameRules(webPolicy { pages { allowAnySecure() } })
        val named = webPolicy {
            pages {
                allow(PAGE)
                allow(HOST)
            }
        }
        everywhere.sandboxOf(origin = foreign, here = HOST) shouldNotContain OWN
        everywhere.sandboxOf(origin = foreign, here = "http://localhost:8080") shouldContain OWN
        FrameRules(named).sandboxOf(origin = foreign, here = HOST) shouldNotContain OWN
        FrameRules(policy).sandboxOf(origin = foreign, here = "https://b\u00fccher.example") shouldNotContain OWN
        FrameRules(policy).sandboxOf(origin = foreign, here = "null") shouldContain OWN
    }

    test("a frame gets the permissions of its origin") {
        FrameRules(policy).permissionsOf(foreign) shouldBe "camera https://a.com"
        FrameRules(policy).permissionsOf(WebOrigin.Text) shouldBe ""
    }

    test("the window around a page opens only what the policy names") {
        FrameRules(policy).host shouldBe "frame-src https://a.com"
        FrameRules(webPolicy { }).host shouldBe "frame-src 'none'"
        FrameRules(webPolicy { pages { allowAnySecure() } }).host shouldBe "frame-src https:"
    }

    test("a page of the application keeps to the policy inside of a frame") {
        val content = FrameRules(policy).content

        content shouldContain "default-src https://a.com wss://a.com data: blob:;"
        content shouldContain "frame-src https://a.com data: blob:; form-action https://a.com;"
        content shouldNotContain "'self'"
    }
})
