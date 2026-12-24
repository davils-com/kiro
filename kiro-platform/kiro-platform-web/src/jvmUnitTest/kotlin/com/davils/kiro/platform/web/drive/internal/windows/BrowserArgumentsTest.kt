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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BrowserArgumentsTest : FunSpec({
    test("the ways past the rules are closed") {
        val policy: WebPolicy = webPolicy {
            pages { allowAnySecure() }
            resources { allow("https://cdn.example.com") }
        }
        val closed = "--disable-blink-features=WebTransport --dns-prefetch-disable"

        BrowserArguments.of(webPolicy {}) shouldBe closed
        BrowserArguments.of(policy) shouldBe closed
    }

    test("a policy that lets a page load from everywhere closes nothing") {
        val policy: WebPolicy = webPolicy { resources { allowAnySecure() } }

        BrowserArguments.of(policy) shouldBe ""
    }
})
