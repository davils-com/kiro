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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.internal.NavigationRequest
import com.davils.kiro.platform.web.drive.internal.PageHost
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.fixture.FakeHost
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher

private const val UNKNOWN: Int = 99
private const val START: String = "kiro://app/index.html"
private const val OWN: String = "kiro://app/good.html"
private const val GOOD: String = "https://good.example.com"
private const val PAGE: String = "$GOOD/a"
private const val EVERY_FLAG: Int = 7
private const val LOCATION: Int = 4
private const val MANY: Int = 70

private fun FakeHost.asked(address: String, stage: RemoteStage, flags: Int = 0): NavigationRequest {
    val _ = RemoteGate(this).allows(address = address, stage = stage, flags = flags)
    return requests.last()
}

class RemoteGateTest : FunSpec({
    test("what a page loads is decided by the rules for resources") {
        val policy = webPolicy { resources { allow("https://cdn.example.com") } }
        val gate = RemoteGate(FakeHost(options = WebOptions(policy)))
        val answers = listOf("https://cdn.example.com/a.js", "https://example.com/a.js", "nonsense").map { address ->
            gate.allows(address = address, stage = RemoteStage.Resource, flags = 0)
        }

        answers shouldBe listOf(true, false, false)
    }

    test("the engine says who, how and where") {
        val host = FakeHost()
        val nothing = host.asked(address = PAGE, stage = RemoteStage.Page)
        val everything = host.asked(address = PAGE, stage = RemoteStage.Window, flags = EVERY_FLAG)

        listOf(nothing.isPersonal, nothing.isReturning, nothing.isRedirected, nothing.isNewWindow) shouldBe
            listOf(false, false, false, false)
        listOf(everything.isPersonal, everything.isReturning, everything.isRedirected, everything.isNewWindow) shouldBe
            listOf(true, true, true, true)
        nothing.isMainFrame shouldBe true
        host.asked(address = PAGE, stage = RemoteStage.Frame).isMainFrame shouldBe false
    }

    test("nobody speaks for a page but the engine") {
        val gate = RemoteGate(FakeHost())

        gate.askingOf("") shouldBe null
        gate.onMoved(START)
        gate.askingOf("") shouldBe WebOrigin.Application
        gate.askingOf(PAGE) shouldBe WebOrigin.parse(GOOD)
        gate.askingOf("null") shouldBe null
        gate.onMoved("about:blank")
        gate.askingOf("") shouldBe null
    }

    test("a page with a frame of another origin speaks for nobody, until the next page is there") {
        val gate = RemoteGate(FakeHost())
        gate.onMoved(START)

        gate.allows(address = "https://bad.example.com/", stage = RemoteStage.Anywhere, flags = 0) shouldBe false
        gate.allows(address = "data:good", stage = RemoteStage.Anywhere, flags = 0) shouldBe true
        gate.allows(address = OWN, stage = RemoteStage.Anywhere, flags = 0) shouldBe true
        gate.askingOf("") shouldBe WebOrigin.Application
        gate.grants(wish = LOCATION, address = "") shouldBe true
        gate.allows(address = PAGE, stage = RemoteStage.Anywhere, flags = 0) shouldBe true
        gate.askingOf("") shouldBe null
        gate.onMoved(PAGE)
        gate.askingOf("") shouldBe WebOrigin.parse(GOOD)
    }

    test("a page without a foreign frame speaks for itself, and with one nobody knows who asked") {
        val host = FakeHost()
        val gate = RemoteGate(host)
        gate.onMoved(START)

        gate.allows(address = OWN, stage = RemoteStage.Page, flags = 0) shouldBe true
        host.requests.last().isFromFrame shouldBe false
        gate.allows(address = PAGE, stage = RemoteStage.Frame, flags = 0) shouldBe true
        gate.allows(address = OWN, stage = RemoteStage.Page, flags = 0) shouldBe true
        host.requests.last().isFromFrame shouldBe true
    }

    test("beside a frame of another origin nobody is named as the one who asked") {
        RemoteStage.entries.filterNot(RemoteStage.Resource::equals).forEach { stage ->
            val host = FakeHost()
            val gate = RemoteGate(host)
            gate.onMoved(START)
            gate.allows(address = OWN, stage = stage, flags = 0) shouldBe true
            host.requests.last().source shouldBe WebOrigin.Application
            gate.allows(address = PAGE, stage = RemoteStage.Frame, flags = 0) shouldBe true

            gate.allows(address = OWN, stage = stage, flags = 0) shouldBe true

            host.requests.last().source shouldBe null
        }
    }

    test("a page of the application opens only from one that stands alone") {
        val options = WebOptions(webPolicy { pages { allow(GOOD) } })
        val host = PageHost(options = options, dispatcher = UnconfinedTestDispatcher())
        val gate = RemoteGate(host)
        gate.onMoved(START)
        val stages = listOf(RemoteStage.Anywhere, RemoteStage.Page, RemoteStage.Frame, RemoteStage.Window)
        stages.dropLast(1).forEach { stage ->
            gate.allows(address = OWN, stage = stage, flags = 0) shouldBe true
        }
        gate.allows(address = PAGE, stage = RemoteStage.Frame, flags = 0) shouldBe true
        val refused = async(start = CoroutineStart.UNDISPATCHED) { host.events.first() }

        stages.forEach { stage -> gate.allows(address = OWN, stage = stage, flags = 1) shouldBe false }

        refused.await() shouldBe WebEvent.Blocked(address = OWN, isPersonal = true, origin = null)
        host.close()
    }

    test("a page on its way takes nothing from the one that is still there") {
        val host = FakeHost()
        val gate = RemoteGate(host)
        gate.onMoved(START)
        gate.allows(address = PAGE, stage = RemoteStage.Page, flags = 0) shouldBe true

        gate.allows(address = OWN, stage = RemoteStage.Page, flags = 0) shouldBe true

        host.requests.last().source shouldBe WebOrigin.Application
    }

    test("a device is granted only when everybody in the page may have it") {
        val host = FakeHost()
        val gate = RemoteGate(host)
        gate.onMoved(START)
        gate.allows(address = PAGE, stage = RemoteStage.Anywhere, flags = 0)

        gate.grants(wish = LOCATION, address = "") shouldBe true

        val both = listOf(WebOrigin.Application, WebOrigin.parse(GOOD))
        host.wishes.map { [_, origin] -> origin } shouldBe both
    }

    test("a page of too many origins speaks for nobody and gets nothing") {
        val host = FakeHost()
        val gate = RemoteGate(host)
        gate.onMoved(START)
        repeat(MANY) { number ->
            gate.allows(address = "https://good$number.example.com/", stage = RemoteStage.Anywhere, flags = 0)
        }

        gate.askingOf("") shouldBe null
        gate.grants(wish = LOCATION, address = "") shouldBe true
        host.wishes.first() shouldBe (WebPermission.Location to null)
    }

    test("files are only there for a page of the application, the one that comes included") {
        val gate = RemoteGate(FakeHost())
        gate.serves() shouldBe false

        gate.onMoved(PAGE)
        gate.serves() shouldBe false
        gate.allows(address = OWN, stage = RemoteStage.Page, flags = 0) shouldBe true
        gate.serves() shouldBe true
        gate.onMoved(OWN)
        gate.serves() shouldBe true

        gate.allows(address = PAGE, stage = RemoteStage.Page, flags = 0) shouldBe true
        gate.serves() shouldBe true
        gate.onMoved(PAGE)
        gate.serves() shouldBe false
        gate.onMoved("${WebOrigin.Text}/good")
        gate.serves() shouldBe true
    }

    test("an engine that sends another number means the page") {
        RemoteStage.of(1) shouldBe RemoteStage.Window
        RemoteStage.of(UNKNOWN) shouldBe RemoteStage.Page
    }
})
