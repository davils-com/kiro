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

package com.davils.kiro.ui.web.view

import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.ui.web.fixture.FakeEngine
import com.davils.kiro.ui.web.fixture.FakePage
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

private const val HALF: Float = 0.5f
private const val TITLE: String = "Title"
private const val CLOSE: String = "close"
private const val FOUND: String = "found"

private val first = WebContent.Resource("first.html")
private val second = WebContent.Resource("second.html")
private val loadsFirst = "load $first"
private val question = WebDialog(kind = WebDialogKind.Message, origin = null, text = "Hello", suggestion = "") {}

@OptIn(ExperimentalCoroutinesApi::class)
class WebViewStateTest : FunSpec({
    test("opens a page with its first content and closes it when nobody keeps it any more") {
        val page = FakePage()
        val state = WebViewState(engine = FakeEngine(page), content = first)

        runTest(UnconfinedTestDispatcher()) {
            val kept = launch { state.keep() }
            state.opened shouldBe page
            page.state.value = WebPageState(title = TITLE)
            state.page.title shouldBe TITLE
            kept.cancel()
        }

        page.calls shouldContainExactly listOf(loadsFirst, CLOSE)
        state.opened.shouldBeNull()
    }

    test("loads what was asked for before there was a page") {
        val page = FakePage()
        val state = WebViewState(engine = FakeEngine(page), content = first)
        state.load(second)

        runTest(UnconfinedTestDispatcher()) {
            val kept = launch { state.keep() }
            state.load(first)
            kept.cancel()
        }

        page.calls shouldContainExactly listOf("load $second", loadsFirst, CLOSE)
    }

    test("hands everything on to its page") {
        val page = FakePage()
        val state = WebViewState(FakeEngine(page))

        runTest(UnconfinedTestDispatcher()) {
            val kept = launch { state.keep() }
            state.reload()
            state.stop()
            state.back()
            state.forward()
            state.zoom(HALF)
            state.print()
            state.tell(name = "name", text = "text")
            state.evaluate(script = "return 1", origin = WebOrigin.Application) shouldBe
                Outcome.Success("kiro://app return 1")
            state.find(FOUND) shouldBe true
            state.find(text = FOUND, isBackward = true) shouldBe false
            kept.cancel()
        }

        page.calls shouldContainExactly
            listOf("reload", "stop", "back", "forward", "zoom 0.5", "print", "tell name text", CLOSE)
    }

    test("does nothing without a page and says so where it has to answer") {
        val page = FakePage()
        val state = WebViewState(FakeEngine(page))

        state.stop()
        state.back()
        state.forward()
        state.zoom(HALF)
        state.print()
        state.tell(name = "name", text = "text")

        state.find(FOUND) shouldBe false
        state.evaluate(script = "return 1", origin = WebOrigin.Application) shouldBe
            Outcome.Failure(WebFailure(WebFailureReason.Closed))
        state.capabilities.engine shouldBe "Fake"
        page.calls.shouldBeEmpty()
    }

    test("tells the events of its page") {
        val page = FakePage()
        val state = WebViewState(FakeEngine(page))
        val event = WebEvent.Loaded(WebAddress.parse("https://kiro.example/").shouldNotBeNull())
        val heard = mutableListOf<WebEvent>()

        runTest(UnconfinedTestDispatcher()) {
            val kept = launch { state.keep() }
            val listening = launch { state.events.collect(heard::add) }
            page.events.emit(event)
            listening.cancel()
            kept.cancel()
        }

        heard shouldContainExactly listOf(event)
    }

    test("shows why there is no page and opens one when it tries again") {
        val page = FakePage()
        val missing = WebFailure(WebFailureReason.EngineMissing)
        val engine = FakeEngine(mutableListOf(Outcome.Failure(missing), Outcome.Success(page)))
        val state = WebViewState(engine = engine, content = first)

        runTest(UnconfinedTestDispatcher()) {
            val kept = launch { state.keep() }
            state.page.failure shouldBe missing
            state.reload()
            state.page.failure.shouldBeNull()
            state.opened shouldBe page
            kept.cancel()
        }

        page.calls shouldContainExactly listOf(loadsFirst, CLOSE)
    }

    test("a page that is gone asks nothing and loads nothing any more") {
        val page = FakePage()
        val state = WebViewState(FakeEngine(page))
        runTest(UnconfinedTestDispatcher()) {
            val kept = launch { state.keep() }
            page.state.value = WebPageState(title = TITLE, isLoading = true, dialog = question)
            state.page.dialog shouldBe question
            kept.cancel()
        }
        state.page shouldBe WebPageState(title = TITLE)
    }

    test("a question of the last page is gone when the next one cannot be opened") {
        val missing = WebFailure(WebFailureReason.EngineMissing)
        val engine = FakeEngine(mutableListOf(Outcome.Success(FakePage()), Outcome.Failure(missing)))
        val state = WebViewState(engine)
        runTest(UnconfinedTestDispatcher()) {
            val first = launch { state.keep() }
            (state.opened as? FakePage).shouldNotBeNull().state.value = WebPageState(dialog = question)
            first.cancel()
            val second = launch { state.keep() }
            state.page shouldBe WebPageState(failure = missing)
            second.cancel()
        }
    }

    test("what shows the page follows it") {
        val page = FakePage()
        val state = WebViewState(FakeEngine(page))
        val titles = mutableListOf<String>()

        runTest(UnconfinedTestDispatcher()) {
            val kept = launch { state.keep() }
            val watching = launch { snapshotFlow { state.page.title }.collect(titles::add) }
            page.state.value = WebPageState(title = TITLE)
            Snapshot.sendApplyNotifications()
            watching.cancel()
            kept.cancel()
        }

        titles shouldContainExactly listOf("", TITLE)
    }
})
