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

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val A: String = "https://a.com"
private const val B: String = "https://b.com/"
private const val START: String = "kiro://app/index.html"
private const val SHOWN: String = "kiro://text/1"
private const val BLANK: String = "about:blank"

class NavigationGateTest : FunSpec({
    val gate = NavigationGate(
        webPolicy {
            pages { allow(A) }
            downloads { allow(A) }
            bridge { allow(A) }
        },
    )
    val foreign = WebOrigin.parse(A)

    fun passes(address: String, isMainFrame: Boolean = true, source: WebOrigin? = foreign): Boolean =
        gate.allows(NavigationRequest(address = address, source = source, isMainFrame = isMainFrame), isOwn = false)

    test("a page moves on only to what the policy names") {
        passes("https://a.com/next") shouldBe true
        passes(B) shouldBe false
        passes(A.replace(oldValue = "https", newValue = "http")) shouldBe false
        passes("mailto:a@b.com") shouldBe false
        passes("javascript:alert(1)") shouldBe false
        passes("file:///etc/passwd") shouldBe false
        passes(address = B, isMainFrame = false) shouldBe false
    }

    test("inline addresses stay inside of frames") {
        listOf("data:text/html,x", "blob:https://a.com/1").forEach { address ->
            passes(address) shouldBe false
            passes(address = address, isMainFrame = false) shouldBe true
        }
        passes(BLANK) shouldBe true
        passes(address = "about:srcdoc", isMainFrame = false) shouldBe true
        passes("$BLANK#part") shouldBe true
        passes(address = "about:srcdoc#part", isMainFrame = false) shouldBe true
        passes("about:config") shouldBe false
        passes("about:config#$BLANK") shouldBe false
    }

    test("no foreign page opens one of the application") {
        passes(START) shouldBe false
        passes(address = START, source = WebOrigin.Text) shouldBe false
        passes(address = START, source = WebOrigin.Application) shouldBe true
        passes(address = "kiro://other/index.html", source = WebOrigin.Application) shouldBe false
        gate.allows(NavigationRequest(START), isOwn = true) shouldBe true
        gate.allows(NavigationRequest(address = SHOWN, isReturning = true), isOwn = false) shouldBe true
    }

    test("no server sends anybody to a page of the application") {
        listOf(START, SHOWN).forEach { address ->
            val returning = NavigationRequest(address = address, isReturning = true, isRedirected = true)
            val linked = NavigationRequest(address = address, source = WebOrigin.Application, isRedirected = true)

            gate.allows(request = returning, isOwn = false) shouldBe false
            gate.allows(request = linked, isOwn = false) shouldBe false
        }
        gate.allows(NavigationRequest(address = "https://a.com/x", isRedirected = true), isOwn = false) shouldBe true
        gate.allows(NavigationRequest(address = B, isRedirected = true), isOwn = false) shouldBe false
    }

    test("an empty window is no way around") {
        gate.allows(NavigationRequest(address = BLANK, isNewWindow = true), isOwn = false) shouldBe false
    }

    test("messages and files follow their own rules") {
        gate.hears(WebOrigin.Application) shouldBe true
        gate.hears(foreign.shouldNotBeNull()) shouldBe true
        gate.hears(WebOrigin.Text) shouldBe false
        gate.offers(WebAddress.parse("https://a.com/x.pdf").shouldNotBeNull()) shouldBe true
        gate.offers(WebAddress.parse(B).shouldNotBeNull()) shouldBe false
    }
})
