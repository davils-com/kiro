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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.engine

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.WebSurface
import com.davils.kiro.platform.web.drive.internal.linux.GtkDialect
import com.davils.kiro.platform.web.drive.internal.linux.GtkView
import com.davils.kiro.platform.web.drive.internal.linux.HelperProcesses
import com.davils.kiro.platform.web.drive.internal.remote.RemoteDriver
import com.davils.kiro.platform.web.drive.internal.remote.RemoteSetup
import com.davils.kiro.platform.web.fixture.FakeHost
import com.davils.kiro.platform.web.fixture.becomes
import com.davils.kiro.platform.web.fixture.isEngineTest
import com.davils.kiro.platform.web.fixture.openedPage
import com.davils.kiro.platform.web.fixture.patience
import com.davils.kiro.platform.web.fixture.run
import com.davils.kiro.platform.web.fixture.shown
import com.davils.kiro.platform.web.fixture.system
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kiro.platform.web.view.PaintedView
import com.davils.kiro.platform.web.view.ViewGesture
import com.davils.kiro.platform.web.view.ViewPoint
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout

private const val LIST: String = "<style>body { margin: 0 } select { width: 200px; height: 50px }</style>" +
    "<title>List</title><select onchange='document.title = value'><option>A<option>B<option>C</select>"
private const val INSIDE: Double = 20.0

private val isLinuxTest: Boolean = system == "Linux" && isEngineTest

private fun viewOf(page: WebPage): PaintedView = ((page as? WebSurface)?.surface as? PaintedView).shouldNotBeNull()

class LinuxHelperTest : FunSpec({
    test("a page whose helper ends says how, shows nothing and comes back").config(enabled = isLinuxTest) {
        val page = openedPage(WebOptions())
        page.shown(WebContent.Text("<title>One</title><p>text"))
        page.shown(WebContent.Text("<title>Two</title><p>text"))
        page.becomes { state -> state.title == "Two" && state.hasPrevious }
        page.back()
        page.becomes { state -> state.title == "One" && !state.isLoading }
        val shown = page.state.value.address

        val helpers = ProcessHandle.current().children()
        helpers.forEach { helper -> val _ = helper.destroyForcibly() }

        val failure = page.becomes { state -> state.failure != null }.failure.shouldNotBeNull()
        failure.reason shouldBe WebFailureReason.Crashed
        failure.detail.shouldNotBeNull() shouldStartWith "the helper ended with signal 9"
        viewOf(page).read { error("There is a picture") }
        page.reload()
        page.becomes { state -> state.failure == null && !state.isLoading }.address shouldBe shown
        page.close()
    }

    test("a profile that cannot be kept says why").config(enabled = isLinuxTest) {
        val host = FakeHost(WebOptions(webPolicy { profile = WebProfile.Stored("kept") }))
        val helper = HelperProcesses()
        val setup = RemoteSetup(options = host.options, dialect = GtkDialect) { "/dev/null/kept" }
        val driver = RemoteDriver(host = host, setup = setup, starter = helper) { send ->
            GtkView(opener = helper, send = send)
        }

        driver.start() shouldBe WebFailure(WebFailureReason.NotLoaded, "Not a directory")
    }

    test("every search gets its own answer").config(enabled = isLinuxTest) {
        val page = openedPage(WebOptions())
        page.shown(WebContent.Text("<title>Search</title><p>here"))
        val words = List(6) { listOf("here", "nowhere") }.flatten()

        words.map { word -> async { page.find(word) } }.awaitAll() shouldBe words.map { word -> word == "here" }
        page.close()
    }

    test("a choice of the list that is open reaches the page").config(enabled = isLinuxTest) {
        val page = openedPage(WebOptions())
        val view = viewOf(page)
        val inside = ViewPoint(left = INSIDE, top = INSIDE)
        view.show(true)
        page.shown(WebContent.Text(LIST))
        page.run("await new Promise(done => requestAnimationFrame(done))", WebOrigin.Text)

        view.input.point(gesture = ViewGesture.Press, at = inside, button = 1)
        val menu = withTimeout(patience) { view.menu.first { menu -> menu != null } }.shouldNotBeNull()
        menu.options.map { option -> option.label } shouldBe listOf("A", "B", "C")
        view.choose(2)

        page.becomes { state -> state.title == "C" }
        page.close()
    }
})
