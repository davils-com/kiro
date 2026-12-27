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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.NavigationRequest
import com.davils.kiro.platform.web.drive.internal.windows.ChromiumDialect
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.fixture.FakeHost
import com.davils.kiro.platform.web.fixture.RunningRemote
import com.davils.kiro.platform.web.fixture.command
import com.davils.kiro.platform.web.fixture.startedRemote
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kiro.platform.web.resource.WebResource
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.awaitCancellation
import kotlinx.io.bytestring.encodeToByteString
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.time.Duration.Companion.seconds

private const val PLACE: String = "https://good.example.com"
private const val PAGE: String = "$PLACE/a"
private const val FILE: String = "$PLACE/c.zip"
private const val START: String = "kiro://app/a.html"
private const val SECRET: String = "5ec4e7"
private const val OWN: String = "kiro://app/good.html"
private const val STYLE: String = "kiro://app/a.css"
private const val ASKING: String = "$PAGE?b"
private const val HALF: Double = 0.5
private const val WANTED: Int = 4_097

private fun answered(text: String?): String = command(RemoteCommand.Answered) {
    val _ = number(8).flag(text != null)
    val _ = text(text.orEmpty())
}

private fun served(id: Int, type: String, bytes: ByteArray?, security: String = FakeHost.SECURITY): String =
    command(RemoteCommand.Served) {
        val _ = number(id).flag(bytes != null)
        val headers = listOf(
            "Content-Type: $type",
            "Content-Security-Policy: $security",
            "X-Content-Type-Options: nosniff",
            "Cache-Control: no-store",
        )
        val _ = text(headers.joinToString("\r\n")).bytes(bytes ?: ByteArray(0))
    }

private fun refused(): String = served(id = 1, type = "text/plain", bytes = null, security = "default-src 'none'")

private suspend fun RunningRemote.decides(id: Int, stage: Int, flags: Int, address: String): NavigationRequest {
    link.says(RemoteEvent.Decide) {
        val _ = number(id).byte(stage)
        val _ = byte(flags).text(address)
    }
    val isGood = "good" in address
    sends(command(RemoteCommand.Decided) { val _ = number(id).flag(isGood) })
    return host.requests.last()
}

private fun RemoteMessage.wish(id: Int, wish: Int, source: String = "") {
    val _ = number(id).byte(wish)
    val _ = text(source)
}

private fun RunningRemote.offers(address: String, name: String, isPage: Boolean) {
    link.says(RemoteEvent.Offered) {
        val _ = text(address).text(name)
        val _ = flag(isPage)
    }
}

private fun RunningRemote.calls(source: String, text: String) {
    link.says(RemoteEvent.Called) { val _ = text(source).text(text) }
}

class RemoteListenerTest : FunSpec({
    test("the page tells where it is and how far") {
        val gtk = startedRemote()

        gtk.link.says(RemoteEvent.Moved) { val _ = text(PAGE) }
        gtk.link.says(RemoteEvent.Renamed) { val _ = text(ASKING) }
        gtk.link.says(RemoteEvent.Loaded) { val _ = text(PAGE) }
        gtk.link.says(RemoteEvent.Titled) { val _ = text("Title") }
        gtk.link.says(RemoteEvent.Progressed) { val _ = flag(true).decimal(HALF) }
        gtk.link.says(RemoteEvent.Remembered) { val _ = flag(false).flag(true) }
        gtk.link.says(RemoteEvent.Failed) { val _ = byte(1).text("") }
        gtk.link.says(RemoteEvent.Failed) { val _ = byte(5).text("Filtered") }

        gtk.hears<DriverEvent.Moved>().address shouldBe PAGE
        gtk.hears<DriverEvent.Renamed>().address shouldBe ASKING
        gtk.hears<DriverEvent.Loaded>().address shouldBe PAGE
        gtk.hears<DriverEvent.Titled>().title shouldBe "Title"
        gtk.hears<DriverEvent.Progressed>().progress shouldBe HALF.toFloat()
        gtk.hears<DriverEvent.Remembered>().hasNext shouldBe true
        val failed = gtk.hears<DriverEvent.Failed> { event -> event.failure.detail == null }
        failed.failure.reason shouldBe WebFailureReason.NotTrusted
        gtk.hears<DriverEvent.Failed> { event -> event.failure.detail != null }.failure shouldBe
            WebFailure(reason = WebFailureReason.NotAllowed, detail = "Filtered")
        gtk.driver.close()
    }

    test("a number without an end ends the page and never reaches the state") {
        listOf(Double.NaN, Double.POSITIVE_INFINITY).forEach { progress ->
            val gtk = startedRemote()

            gtk.link.says(RemoteEvent.Progressed) { val _ = flag(true).decimal(progress) }

            gtk.hears<DriverEvent.Failed>().failure.reason shouldBe WebFailureReason.Crashed
            val told = gtk.host.events.filterIsInstance<DriverEvent.Progressed>()
            told.shouldBeEmpty()
        }
    }

    test("a message counts for the page the engine names, never for the one it claims") {
        val gtk = startedRemote()

        gtk.link.says(RemoteEvent.Moved) { val _ = text(START) }
        gtk.calls(source = PLACE, text = "kiro://app\nfirst")
        gtk.calls(source = "null", text = "second")
        gtk.calls(source = "", text = "second")
        gtk.calls(source = START, text = "third")

        gtk.hears<DriverEvent.Called>().text shouldBe "third"
        gtk.hears<DriverEvent.Called>().origin shouldBe WebOrigin.Application
        gtk.driver.close()
    }

    test("a message of Windows arrives with every letter, and what is no text is dropped") {
        val chromium = startedRemote(dialect = ChromiumDialect(SECRET))

        chromium.link.says(RemoteEvent.Moved) { val _ = text(START) }
        chromium.calls(source = PLACE, text = """"${SECRET}1\nforged"""")
        chromium.calls(source = START, text = """"1\nforged"""")
        chromium.calls(source = START, text = "[1]")
        chromium.calls(source = START, text = """"${SECRET}1\nheard\na\u0000b"""")

        chromium.hears<DriverEvent.Called>().text shouldBe "1\nheard\na\u0000b"
        chromium.driver.close()
    }

    test("a file without a name is called by its address") {
        val gtk = startedRemote()

        gtk.offers(address = ASKING, name = "c.zip", isPage = false)
        gtk.offers(address = ASKING, name = "", isPage = false)

        gtk.hears<DriverEvent.Offered> { event -> event.name == PAGE }.address shouldBe ASKING
        gtk.hears<DriverEvent.Offered>().name shouldBe "c.zip"
        gtk.driver.close()
    }

    test("a page that turned out to be a download leaves the one that offered it alone") {
        val gtk = startedRemote()
        gtk.link.says(RemoteEvent.Moved) { val _ = text(START) }
        gtk.decides(id = 1, stage = 0, flags = 1, address = FILE)
        gtk.decides(id = 2, stage = 0, flags = 1, address = OWN).source shouldBe null
        gtk.offers(address = FILE, name = "", isPage = true)

        gtk.decides(id = 3, stage = 0, flags = 1, address = OWN).source shouldBe WebOrigin.Application
        gtk.offers(address = FILE, name = "", isPage = true)
        gtk.decides(id = 4, stage = 0, flags = 1, address = PAGE)
        gtk.offers(address = FILE, name = "", isPage = false)
        gtk.decides(id = 5, stage = 0, flags = 1, address = OWN).source shouldBe null
        gtk.driver.close()
    }

    test("a question waits for its answer and names who asks") {
        val gtk = startedRemote()
        gtk.link.says(RemoteEvent.Moved) { val _ = text(START) }
        gtk.link.says(RemoteEvent.Asked) {
            val _ = number(8).byte(2)
            val _ = text("").text("Name?")
            val _ = text("me")
        }

        val asked = gtk.hears<DriverEvent.Asked>()
        asked.kind shouldBe WebDialogKind.Input
        asked.origin shouldBe WebOrigin.Application
        asked.text shouldBe "Name?"
        asked.suggestion shouldBe "me"
        asked.onAnswer("Ada")
        asked.onAnswer(null)
        gtk.sends(answered("Ada"))
        gtk.sends(answered(null))
        gtk.driver.close()
    }

    test("a frame asks with its own name, and one without an origin with none") {
        val gtk = startedRemote()
        gtk.link.says(RemoteEvent.Moved) { val _ = text(START) }
        listOf("https://frame.example.com/x", "data:text/html,x").forEach { source ->
            gtk.link.says(RemoteEvent.Asked) {
                val _ = number(8).byte(9)
                val _ = text(source).text(source)
                val _ = text("")
            }
        }

        val nameless = gtk.hears<DriverEvent.Asked> { event -> event.text.startsWith("data") }
        val frame = gtk.hears<DriverEvent.Asked>()

        nameless.origin shouldBe null
        frame.origin shouldBe WebOrigin.parse("https://frame.example.com")
        frame.kind shouldBe WebDialogKind.Message
        gtk.driver.close()
    }

    test("the host decides where a page goes") {
        val gtk = startedRemote()
        gtk.link.says(RemoteEvent.Moved) { val _ = text(PAGE) }
        gtk.driver.load(PAGE)

        val own = gtk.decides(id = 1, stage = 0, flags = 0, address = PAGE)
        own.isMainFrame shouldBe true
        own.isPersonal shouldBe false
        own.source shouldBe WebOrigin.parse(PLACE)
        val link = gtk.decides(id = 2, stage = 0, flags = 1, address = "https://bad.example.com/")
        link.isMainFrame shouldBe false
        link.isPersonal shouldBe true
        gtk.decides(id = 3, stage = 0, flags = 2, address = "https://good.example.com/b").isReturning shouldBe true
        val window = gtk.decides(id = 4, stage = 1, flags = 0, address = "https://good.example.com/c")
        window.isNewWindow shouldBe true
        window.isPersonal shouldBe false
        gtk.decides(id = 5, stage = 2, flags = 4, address = "data:good").isRedirected shouldBe true
        gtk.driver.close()
    }

    test("a page that comes back after a crash counts as one that returns") {
        val gtk = startedRemote()
        gtk.driver.load(PAGE)
        gtk.link.ends()
        gtk.hears<DriverEvent.Failed>()
        gtk.driver.reload()
        eventually(5.seconds) { gtk.links shouldHaveSize 2 }
        gtk.sends(command(RemoteCommand.Load) { val _ = text(PAGE) })

        gtk.decides(id = 1, stage = 0, flags = 0, address = PAGE).isReturning shouldBe true
        gtk.decides(id = 2, stage = 0, flags = 0, address = PAGE).isReturning shouldBe false
        gtk.driver.close()
    }

    test("a device is only granted when every part of the wish is") {
        val gtk = startedRemote()
        gtk.link.says(RemoteEvent.Moved) { val _ = text(START) }
        gtk.link.says(RemoteEvent.Wished) { wish(id = 1, wish = 6, source = PAGE) }
        gtk.link.says(RemoteEvent.Wished) { wish(id = 2, wish = 3) }
        gtk.link.says(RemoteEvent.Wished) { wish(id = 3, wish = 0) }

        gtk.sends(command(RemoteCommand.Granted) { val _ = number(1).flag(true) })
        gtk.sends(command(RemoteCommand.Granted) { val _ = number(2).flag(false) })
        gtk.sends(command(RemoteCommand.Granted) { val _ = number(3).flag(false) })
        gtk.host.wishes.shouldContainExactly(
            WebPermission.Microphone to WebOrigin.parse(PLACE),
            WebPermission.Location to WebOrigin.parse(PLACE),
            WebPermission.Camera to WebOrigin.Application,
        )
        gtk.driver.close()
    }

    test("a file of the application is served with its rules, and a missing one is named as such") {
        val file = WebResource.of(path = "a.css", bytes = "p {}".encodeToByteString())
        val gtk = startedRemote(FakeHost(WebOptions(resources = { path -> file.takeIf { path == "a.css" } })))
        gtk.link.says(RemoteEvent.Moved) { val _ = text(START) }
        gtk.link.says(RemoteEvent.Wanted) { val _ = number(1).text(STYLE) }
        gtk.link.says(RemoteEvent.Wanted) { val _ = number(2).text("kiro://app/b.css") }

        gtk.sends(served(id = 1, type = file.mediaType, bytes = "p {}".encodeToByteArray()))
        gtk.sends(served(id = 2, type = "text/plain", bytes = null))
        gtk.driver.close()
    }

    test("a foreign page gets no file of the application, and the store is not asked") {
        val asked = ConcurrentLinkedQueue<String>()
        val gtk = startedRemote(FakeHost(WebOptions(resources = { path -> null.also { asked += path } })))
        gtk.link.says(RemoteEvent.Moved) { val _ = text(PAGE) }
        gtk.link.says(RemoteEvent.Wanted) { val _ = number(1).text(STYLE) }

        gtk.sends(refused())
        asked.shouldBeEmpty()
        gtk.driver.close()
    }

    test("a page that wants files without end is ended") {
        val gtk = startedRemote(FakeHost(WebOptions(resources = { awaitCancellation() })))
        gtk.link.says(RemoteEvent.Moved) { val _ = text(START) }

        repeat(WANTED) { number ->
            gtk.link.says(RemoteEvent.Wanted) { val _ = number(number).text(STYLE) }
        }

        gtk.hears<DriverEvent.Failed>().failure.reason shouldBe WebFailureReason.Crashed
        gtk.link.isClosed shouldBe true
    }
})
