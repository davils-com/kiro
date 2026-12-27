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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.bridge.webBridge
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.fixture.Opened
import com.davils.kiro.platform.web.fixture.openedWith
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kiro.platform.web.resource.WebResource
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.io.bytestring.encodeToByteString

private const val A: String = "https://a.com"
private const val A_FILE: String = "https://a.com/x"
private const val B: String = "https://b.com"
private const val B_START: String = "https://b.com/"
private const val EVIL: String = "https://evil.com/"
private const val FOUND: String = "found"
private const val SAVED: String = "saved"
private const val CALLS: Int = 33
private const val LOAD_A: String = "load https://a.com/x"
private const val RELOAD: String = "reload"
private const val KNOWN_FILE: String = "known.html"
private const val KNOWN: String = "kiro://app/known.html"
private const val A_PART: String = "https://a.com/x#part"
private const val ENDLESS: String = "\nendless\n"
private const val DOUBLE: String = "1\ndouble\nab"
private const val PAGES: Int = 2
private const val MANY_PAGES: Int = 8
private const val LONGEST_TEXT: Int = 16 * 1_048_576
private const val HUGE: Float = 100f
private const val SCRIPT: String = "return 1"
private const val LARGEST: Float = 5f

private val tooLong: WebContent = WebContent.Text("a".repeat(LONGEST_TEXT + 1))
private val trusted = WebOrigin.parse(A).shouldNotBeNull()

private val options = WebOptions(
    policy = webPolicy {
        pages {
            allow(A)
            allow(B)
        }
        bridge { allow(A) }
        downloads { allow(A) }
        permit(WebPermission.Camera) { allow(A) }
    },
    resources = { path ->
        check(path != "broken.html") { "broken" }
        WebResource.of(path = path, bytes = "file $path".encodeToByteString()).takeIf { path.startsWith("known") }
    },
    bridge = webBridge {
        on("double") { message -> message.text + message.text }
        on("broken") { error("a secret") }
        on("endless") { awaitCancellation() }
        on("large") { "a".repeat(BridgeCall.LONGEST + 1) }
    },
)

private val dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

private val Opened.state: WebPageState get() = page.state.value

private fun Opened.ask() {
    host.onEvent(
        DriverEvent.Asked(kind = WebDialogKind.Question, origin = trusted, text = "Sure?", onAnswer = { }),
    )
}

private suspend fun Opened.refusal(script: String): WebFailureReason? {
    val failure = page.evaluate(script, trusted).failureOrNull()
    return failure?.reason
}

private fun page(address: String): WebContent = WebContent.of(address).shouldNotBeNull()

class DrivenPageTest : FunSpec({
    test("a page opens when the policy names it") {
        val opened = openedWith(options)

        opened.page.load(page(A_FILE))

        opened.driver.calls shouldContainExactly listOf(LOAD_A)
        opened.state.isLoading shouldBe true
        opened.host.allows(NavigationRequest(A_FILE)) shouldBe true
    }

    test("a page the policy does not name never reaches the engine") {
        val opened = openedWith(options)

        opened.page.load(page(EVIL))

        opened.driver.calls.shouldBeEmpty()
        opened.state.failure?.reason shouldBe WebFailureReason.NotAllowed
    }

    test("a file and a text of the application open under their own addresses") {
        val opened = openedWith(options)

        opened.page.load(WebContent.Resource("known/ü.html"))
        opened.page.load(WebContent.Text("<p>1</p>"))

        val [file, text] = opened.driver.calls.map { call -> call.removePrefix("load ") }
        file shouldBe "kiro://app/known/%c3%bc.html"
        text shouldStartWith "kiro://text/"
        val served = mutableListOf<ServedFile>()
        opened.host.serve(file, served::add)
        opened.host.serve(text, served::add)
        served.map { found -> found.bytes } shouldContainExactly
            listOf("file known/ü.html", "<p>1</p>").map(String::encodeToByteString)
    }

    test("a text has an end") {
        val opened = openedWith(options)

        opened.page.load(tooLong)

        opened.state.failure?.reason shouldBe WebFailureReason.TooLarge
    }

    test("what the page does shows in the state") {
        val opened = openedWith(options)
        val events = listOf(
            DriverEvent.Moved(A_FILE),
            DriverEvent.Titled("A\u0000B"),
            DriverEvent.Remembered(hasPrevious = true, hasNext = false),
            DriverEvent.Progressed(isLoading = true, progress = 7f),
            DriverEvent.Progressed(isLoading = true, progress = Float.NaN),
        )

        events.forEach(opened.host::onEvent)

        val state = opened.state
        state.address shouldBe WebAddress.parse(A_FILE)
        state.title shouldBe "AB"
        state.hasPrevious shouldBe true
        state.progress shouldBe 1f
        opened.host.onEvent(DriverEvent.Loaded(A_FILE))
        opened.state.isLoading shouldBe false
        opened.host.onEvent(DriverEvent.Failed(WebFailure(WebFailureReason.Crashed)))
        opened.state.failure?.reason shouldBe WebFailureReason.Crashed
        opened.page.reload()
        opened.state.failure.shouldBeNull()
    }

    test("the engine gets every command") {
        val opened = openedWith(options)

        with(opened.page) {
            back()
            forward()
            stop()
            zoom(HUGE)
            zoom(Float.NaN)
            print()
            reload()
        }

        opened.driver.calls shouldContainExactly listOf("move -1", "move 1", "stop", "zoom 5.0", "print", RELOAD)
        opened.state.zoom shouldBe LARGEST
        opened.page.find(FOUND) shouldBe true
        opened.page.find(text = FOUND, isBackward = true) shouldBe false
    }

    test("the application hears what the policy stopped") {
        runTest {
            val opened = openedWith(options)
            val events = mutableListOf<WebEvent>()
            val hearing = launch(dispatcher) { opened.page.events.collect(events::add) }
            val requests = listOf(
                NavigationRequest(address = "mailto:x@y.z", isPersonal = true),
                NavigationRequest(address = B_START, isPersonal = true, isNewWindow = true),
                NavigationRequest(address = B_START, isPersonal = false, isNewWindow = true),
            )

            requests.map(opened.host::allows) shouldContainExactly listOf(false, false, false)
            opened.host.onEvent(DriverEvent.Offered(address = "https://a.com/f", name = "../../x.pdf"))
            opened.host.onEvent(DriverEvent.Offered(address = "https://b.com/f", name = "x.pdf"))
            opened.host.onEvent(DriverEvent.Offered(address = "blob:x", name = "x.pdf"))
            hearing.cancel()

            events.map(WebEvent::toString) shouldContainExactly listOf(
                "Blocked(address=mailto:x@y.z, isPersonal=true, origin=none)",
                "WindowRequested(address=https://b.com/)",
                "DownloadRequested(address=https://a.com/f, name=x.pdf)",
            )
        }
    }

    test("a call of a page is answered where it came from") {
        val opened = openedWith(options)

        opened.host.onEvent(DriverEvent.Called(origin = trusted, text = DOUBLE))
        opened.host.onEvent(DriverEvent.Called(origin = trusted, text = "2\nbroken\n"))
        opened.host.onEvent(DriverEvent.Called(origin = trusted, text = "3\nnothing\n"))
        opened.host.onEvent(DriverEvent.Called(origin = trusted, text = "4\nlarge\n"))
        opened.host.onEvent(DriverEvent.Called(origin = trusted, text = "\ndouble\nab"))
        opened.host.onEvent(DriverEvent.Called(origin = trusted, text = "nonsense"))

        opened.driver.sent shouldContainExactly listOf(
            "https://a.com|a\n1\nabab",
            "https://a.com|f\n2\nfailed",
            "https://a.com|f\n3\nunknown",
            "https://a.com|f\n4\nfailed",
        )
    }

    test("nobody else is heard") {
        val opened = openedWith(options)
        val others = listOf(null, WebOrigin.Text, WebOrigin.parse(B))

        others.forEach { origin -> opened.host.onEvent(DriverEvent.Called(origin = origin, text = "1\ndouble\na")) }

        opened.driver.sent.shouldBeEmpty()
    }

    test("a frame that went on by itself is a page without a name, which hears nothing of the application") {
        val opened = openedWith(options)

        opened.page.load(WebContent.Resource(KNOWN_FILE))
        opened.host.onEvent(DriverEvent.Moved(KNOWN))
        opened.page.tell(name = SAVED, text = "1")
        opened.host.onEvent(DriverEvent.Strayed)
        opened.page.tell(name = SAVED, text = "2")

        opened.state.address.shouldBeNull()
        opened.state.isLoading shouldBe false
        opened.driver.sent shouldContainExactly listOf("kiro://app|t\nsaved\n1")
    }

    test("a page can change its address, but not into the one of another page") {
        val opened = openedWith(options)

        opened.host.onEvent(DriverEvent.Moved(B_START))
        opened.host.onEvent(DriverEvent.Titled("B"))
        opened.host.onEvent(DriverEvent.Renamed("https://b.com/2"))
        opened.host.onEvent(DriverEvent.Renamed(A_FILE))
        opened.host.onEvent(DriverEvent.Renamed("nonsense"))
        opened.page.tell(name = SAVED, text = "1")

        opened.state.address shouldBe WebAddress.parse("https://b.com/2")
        opened.state.title shouldBe "B"
        opened.driver.sent.shouldBeEmpty()
    }

    test("an address the application opened counts once, and no server can ask for it") {
        val opened = openedWith(options)
        val start = KNOWN

        opened.page.load(WebContent.Resource(KNOWN_FILE))

        opened.host.allows(NavigationRequest(address = start, isRedirected = true)) shouldBe false
        opened.host.allows(NavigationRequest(address = start, isMainFrame = false)) shouldBe false
        opened.host.allows(NavigationRequest(start)) shouldBe true
        opened.host.allows(NavigationRequest(start)) shouldBe false
    }

    test("a server that sends the application elsewhere is refused, and the application hears why") {
        val opened = openedWith(options)
        val elsewhere = NavigationRequest(address = EVIL, isRedirected = true)

        opened.host.allows(elsewhere) shouldBe false
        opened.state.failure.shouldBeNull()
        opened.page.load(page(A_FILE))
        opened.host.allows(elsewhere) shouldBe false
        opened.state.failure?.reason shouldBe WebFailureReason.NotAllowed
        opened.page.load(page(A_FILE))
        opened.host.onEvent(DriverEvent.Moved(A_FILE))
        opened.host.allows(elsewhere) shouldBe false

        opened.state.failure.shouldBeNull()
    }

    test("a frame that is refused says so") {
        val opened = openedWith(options)

        opened.page.load(page(A_FILE))
        opened.host.onEvent(DriverEvent.Refused(EVIL))

        opened.state.isLoading shouldBe false
        opened.state.failure?.reason shouldBe WebFailureReason.NotAllowed
    }

    test("a question shows in the state and goes with the page") {
        val opened = openedWith(options)
        val answers = mutableListOf<String?>()

        fun ask() {
            val question = DriverEvent.Asked(
                kind = WebDialogKind.Question,
                origin = trusted,
                text = "Sure?",
                onAnswer = answers::add,
            )
            opened.host.onEvent(question)
        }

        ask()
        opened.state.dialog?.origin shouldBe trusted
        opened.host.onEvent(DriverEvent.Moved(B_START))
        opened.state.dialog.shouldBeNull()
        ask()
        opened.page.close()

        opened.state.dialog.shouldBeNull()
        answers shouldContainExactly listOf(null, null)
    }

    test("a page that loads itself again is still the one that asked") {
        val opened = openedWith(options)
        val asked = listOf(A_FILE, "https://a.com/y", A_FILE).map { address ->
            opened.host.onEvent(DriverEvent.Moved(address))
            opened.ask()
            opened.state.dialog?.isRepeated
        }
        asked shouldContainExactly listOf(false, true, true)
        opened.state.dialog?.silence()
        opened.host.onEvent(DriverEvent.Moved(A_FILE))
        opened.ask()
        opened.state.dialog.shouldBeNull()
        opened.page.load(page(A_FILE))
        opened.host.onEvent(DriverEvent.Moved(A_FILE))
        opened.ask()
        opened.state.dialog?.isRepeated shouldBe false
    }

    test("a text is another page than the text before") {
        val opened = openedWith(options)
        val asked = listOf("kiro://text/1", "kiro://text/1#part", "kiro://text/2").map { address ->
            opened.host.onEvent(DriverEvent.Moved(address))
            opened.ask()
            opened.state.dialog?.isRepeated
        }
        asked shouldContainExactly listOf(false, true, false)
    }

    test("a page that stays after a load may ask again") {
        val ends = listOf(
            A_PART to listOf(DriverEvent.Renamed(A_PART)),
            "$A/file.zip" to listOf(DriverEvent.Offered(address = "$A/file.zip", name = "file.zip")),
            "$A/nothing" to listOf(true, false).map { isLoading ->
                DriverEvent.Progressed(isLoading = isLoading, progress = 1f)
            },
        )
        ends.forEach { [address, events] ->
            val opened = openedWith(options)
            opened.host.onEvent(DriverEvent.Moved(A_FILE))
            opened.page.load(page(address))
            events.forEach(opened.host::onEvent)
            opened.ask()
            opened.state.dialog.shouldNotBeNull()
            opened.host.allows(NavigationRequest(address = EVIL, isRedirected = true)) shouldBe false
            opened.state.failure.shouldBeNull()
        }
    }

    test("a page that is left asks nothing while the next one is on its way") {
        val opened = openedWith(options)
        opened.host.onEvent(DriverEvent.Moved(A_FILE))
        opened.page.load(page(B_START))
        opened.host.onEvent(DriverEvent.Renamed("$A_FILE#other"))
        opened.host.onEvent(DriverEvent.Progressed(isLoading = false, progress = 1f))
        opened.host.onEvent(DriverEvent.Progressed(isLoading = true, progress = 0f))
        opened.ask()
        opened.state.dialog.shouldBeNull()
    }

    test("trying again loads the page that failed") {
        val opened = openedWith(options)
        val failure = DriverEvent.Failed(WebFailure(WebFailureReason.NotLoaded))
        opened.page.load(page(A_FILE))
        opened.host.onEvent(DriverEvent.Progressed(isLoading = false, progress = 0f))
        opened.host.onEvent(failure)
        opened.page.reload()
        opened.state.isLoading shouldBe true
        opened.state.failure.shouldBeNull()
        opened.host.onEvent(failure)
        opened.state.failure?.reason shouldBe WebFailureReason.NotLoaded
        opened.page.reload()
        opened.host.onEvent(DriverEvent.Moved(A_FILE))
        opened.page.reload()
        opened.host.allows(NavigationRequest(address = B_START, isPersonal = true)) shouldBe true
        opened.host.onEvent(failure)
        opened.page.reload()
        opened.driver.calls shouldContainExactly
            listOf(LOAD_A, LOAD_A, LOAD_A, RELOAD, "load $B_START")
    }

    test("trying again after a refusal or a text that is too long never leaves an empty page behind") {
        val opened = openedWith(options)
        opened.page.load(page(EVIL))
        opened.page.reload()
        opened.state.failure?.reason shouldBe WebFailureReason.NotAllowed
        opened.page.load(tooLong)
        opened.page.reload()
        opened.state.failure?.reason shouldBe WebFailureReason.TooLarge
        opened.driver.calls.shouldBeEmpty()
    }

    test("a page that crashed on its way is loaded, one that was there is loaded again") {
        val opened = openedWith(options)
        val crash = DriverEvent.Failed(WebFailure(WebFailureReason.Crashed))
        opened.page.load(page(A_FILE))
        opened.host.onEvent(crash)
        opened.page.reload()
        opened.host.onEvent(DriverEvent.Moved(A_FILE))
        opened.host.onEvent(crash)
        opened.state.isLoading shouldBe false
        opened.page.reload()
        opened.state.isLoading shouldBe true
        opened.driver.calls shouldContainExactly listOf(LOAD_A, LOAD_A, RELOAD)
    }

    test("an address the engine writes in another way is refused aloud") {
        val opened = openedWith(options)
        opened.page.load(page("kiro://app/a/../known.html"))
        opened.host.allows(NavigationRequest(KNOWN)) shouldBe false
        opened.state.failure?.reason shouldBe WebFailureReason.NotAllowed
    }

    test("a page may jump inside of itself") {
        val opened = openedWith(options)
        val start = KNOWN
        val jump = NavigationRequest(address = "$start#part", source = trusted)
        opened.host.allows(jump) shouldBe false
        opened.host.onEvent(DriverEvent.Moved(start))
        opened.host.allows(jump) shouldBe true
        val others = listOf(
            NavigationRequest(address = start, source = trusted),
            NavigationRequest(address = "kiro://app/other.html#part", source = trusted),
            NavigationRequest(address = jump.address, source = trusted, isRedirected = true),
            NavigationRequest(address = jump.address, source = trusted, isFromFrame = true),
        )
        others.map(opened.host::allows).distinct() shouldBe listOf(false)
    }

    test("a page that asks without end is told to wait") {
        val opened = openedWith(options)

        repeat(CALLS) { number ->
            opened.host.onEvent(DriverEvent.Called(origin = WebOrigin.Application, text = "$number\nendless\n"))
        }

        opened.driver.sent shouldContainExactly listOf("kiro://app|f\n32\nbusy")
    }

    test("the next page is answered, whatever the last one still waits for") {
        val opened = openedWith(options)
        repeat(PAGES) {
            opened.host.onEvent(DriverEvent.Moved(KNOWN))
            repeat(CALLS - 1) { opened.host.onEvent(DriverEvent.Called(WebOrigin.Application, ENDLESS)) }
        }
        opened.host.onEvent(DriverEvent.Called(origin = WebOrigin.Application, text = DOUBLE))
        opened.host.onEvent(DriverEvent.Moved(KNOWN))
        opened.host.onEvent(DriverEvent.Called(origin = WebOrigin.Application, text = "2\ndouble\nab"))
        opened.driver.sent shouldContainExactly listOf("kiro://app|f\n1\nbusy", "kiro://app|a\n2\nabab")
    }

    test("all pages together have an end of what they wait for") {
        val opened = openedWith(options)
        repeat(MANY_PAGES) {
            opened.host.onEvent(DriverEvent.Moved(KNOWN))
            repeat(CALLS - 1) { opened.host.onEvent(DriverEvent.Called(WebOrigin.Application, ENDLESS)) }
        }
        opened.host.onEvent(DriverEvent.Moved(KNOWN))
        opened.host.onEvent(DriverEvent.Called(origin = WebOrigin.Application, text = DOUBLE))
        opened.driver.sent shouldContainExactly listOf("kiro://app|f\n1\nbusy")
    }

    test("a message goes only to a page that may hear it") {
        val opened = openedWith(options)

        opened.page.tell(name = SAVED, text = "1")
        opened.host.onEvent(DriverEvent.Moved(B_START))
        opened.page.tell(name = SAVED, text = "2")
        opened.host.onEvent(DriverEvent.Moved("https://a.com/"))
        opened.page.tell(name = SAVED, text = "3")
        opened.page.tell(name = "sa\nved", text = "4")

        opened.driver.sent shouldContainExactly listOf("https://a.com|t\nsaved\n3")
    }

    test("a script checks where it runs") {
        val opened = openedWith(options)

        opened.refusal(SCRIPT) shouldBe WebFailureReason.ScriptFailed
        opened.host.onEvent(DriverEvent.Moved(A_FILE))
        val script = opened.page.evaluate(script = SCRIPT, origin = trusted).getOrNull()

        script.shouldNotBeNull() shouldContain """if (globalThis.__kiroPlace !== "https://a.com") throw """
        script shouldContain SCRIPT
    }

    test("a script for a text looks at its address, for a text has no origin") {
        val opened = openedWith(options)
        opened.host.onEvent(DriverEvent.Moved("kiro://text/1"))

        val script = opened.page.evaluate(script = SCRIPT, origin = WebOrigin.Text).getOrNull()

        script.shouldNotBeNull() shouldContain """location.host !== "kiro://text") throw """
    }

    test("a script that cannot run says why") {
        runTest {
            val quiet = openedWith(WebOptions(webPolicy { isScriptAllowed = false }))
            val slow = openedWith(options = options, answer = { awaitCancellation() })
            val long = "a".repeat(BridgeCall.LONGEST + 1)
            slow.host.onEvent(DriverEvent.Moved(A_FILE))

            quiet.refusal("1") shouldBe WebFailureReason.NotAllowed
            slow.refusal("1") shouldBe WebFailureReason.TimedOut
            slow.refusal(long) shouldBe WebFailureReason.TooLarge
            slow.page.close()
            slow.refusal("1") shouldBe WebFailureReason.Closed
        }
    }

    test("a permission follows the policy") {
        val opened = openedWith(options)

        opened.host.grants(permission = WebPermission.Camera, origin = trusted) shouldBe true
        opened.host.grants(permission = WebPermission.Location, origin = trusted) shouldBe false
        opened.host.grants(permission = WebPermission.Camera, origin = null) shouldBe false
    }

    test("a closed page does nothing") {
        val opened = openedWith(options)

        opened.page.close()
        opened.page.close()
        opened.page.load(page("https://a.com/"))
        opened.page.back()
        opened.page.zoom(2f)
        opened.page.find(FOUND) shouldBe false

        opened.driver.calls shouldContainExactly listOf("close")
    }
})
