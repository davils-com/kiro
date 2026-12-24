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
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldNotContain

class ContentSecurityTest : FunSpec({
    test("without a rule a page of the application reaches only its own files") {
        val security = ContentSecurity(webPolicy { })

        security.headerOf(WebOrigin.Application) shouldBe "default-src 'self' data: blob:; " +
            "style-src 'unsafe-inline' 'self' data: blob:; " +
            "script-src 'unsafe-inline' 'unsafe-eval' 'self' data: blob:; frame-src * 'self' data: blob:"
    }

    test("a text reaches no file and shares nothing with another page") {
        val security = ContentSecurity(webPolicy { })

        security.headerOf(WebOrigin.Text) shouldBe "default-src data: blob:; " +
            "style-src 'unsafe-inline' data: blob:; " +
            "script-src 'unsafe-inline' 'unsafe-eval' data: blob:; frame-src * data: blob:; " +
            "sandbox allow-downloads allow-forms allow-modals allow-popups allow-scripts"
    }

    test("what the policy names counts for sockets too") {
        val policy = webPolicy {
            resources {
                allow("https://cdn.example.com")
                allowInsecure("http://localhost:8080")
            }
        }

        ContentSecurity(policy).headerOf(WebOrigin.Application) shouldContain "default-src 'self' " +
            "https://cdn.example.com wss://cdn.example.com http://localhost:8080 ws://localhost:8080 data: blob:;"
    }

    test("any secure origin leaves http out") {
        val security = ContentSecurity(webPolicy { resources { allowAnySecure() } })

        security.headerOf(WebOrigin.Application) shouldContain "default-src 'self' https: wss: data: blob:;"
    }

    test("a foreign page is held to the same sources, without the files of the application") {
        val policy = webPolicy { resources { allow("https://cdn.example.com") } }

        ContentSecurity(policy).guestOf() shouldBe "default-src https://cdn.example.com wss://cdn.example.com " +
            "data: blob:; style-src 'unsafe-inline' https://cdn.example.com wss://cdn.example.com data: blob:; " +
            "script-src 'unsafe-inline' 'unsafe-eval' https://cdn.example.com wss://cdn.example.com data: blob:; " +
            "frame-src * data: blob:"
    }

    test("a policy without scripts allows none") {
        val security = ContentSecurity(webPolicy { isScriptAllowed = false })
        val text = security.headerOf(WebOrigin.Text)

        text shouldContain "script-src 'none';"
        text shouldNotContain "allow-scripts"
        text shouldEndWith "allow-popups"
        security.frameOf() shouldContain "script-src 'none';"
    }

    test("a frame of a browser has no way out but the pages of the policy") {
        val security = ContentSecurity(webPolicy { })

        security.frameOf() shouldEndWith
            "frame-src data: blob:; form-action 'none'; object-src 'none'; base-uri 'none'"
        security.hostOf() shouldBe "frame-src 'none'"
    }
})
