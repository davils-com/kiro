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
import com.davils.kiro.platform.web.drive.internal.linux.GtkDialect
import com.davils.kiro.platform.web.drive.internal.linux.GtkView
import com.davils.kiro.platform.web.fixture.FakeHost
import com.davils.kiro.platform.web.fixture.FakeLink
import com.davils.kiro.platform.web.fixture.RunningRemote
import com.davils.kiro.platform.web.fixture.command
import com.davils.kiro.platform.web.fixture.startedRemote
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.outcome.Outcome
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val SEARCH: Int = 3
private const val SCRIPT: String = "return 1"
private const val ZOOM: Float = 1.5f
private const val CALLS: Int = 6
private const val MESSAGES: Int = 100
private const val LARGE: Int = 1_048_576
private const val COMMANDS: Int = 5_000
private const val APP: String = "kiro://app"
private const val PAGE: String = "https://good.example.com/"
private const val BAD: String = "https://bad.example.com/"
private const val OTHER: String = "https://good.example.com/other"
private const val LAST: String = "https://good.example.com/last"

private fun RemoteMessage.answer(id: Int, isDone: Boolean, text: String) {
    val _ = number(id).flag(isDone)
    val _ = text(text)
}

private fun driverOf(link: FakeLink?, patience: Duration = 300.milliseconds): RemoteDriver =
    driverOf(patience = patience, starter = { link })

private fun driverOf(
    host: FakeHost = FakeHost(),
    patience: Duration = 5.seconds,
    starter: RemoteStarter,
): RemoteDriver = RemoteDriver(
    host = host,
    setup = RemoteSetup(options = host.options, dialect = GtkDialect) { "" },
    starter = starter,
    patience = patience,
    viewOf = { send -> GtkView(opener = { _, _ -> null }, send = send) },
)

private fun load(address: String): String = command(RemoteCommand.Load) { val _ = text(address) }

private suspend fun restarting(): RunningRemote {
    val gtk = startedRemote(isSlowAgain = true)
    gtk.driver.load(PAGE)
    gtk.link.ends()
    gtk.hears<DriverEvent.Failed>()
    gtk.driver.reload()
    eventually(5.seconds) {
        gtk.links shouldHaveSize 2
        gtk.link.sent.toList() shouldHaveSize 1
    }
    return gtk
}

private fun RunningRemote.moves(event: RemoteEvent, address: String) {
    link.says(event) { val _ = text(address) }
}

private fun search(id: Int, text: String): String = command(RemoteCommand.Find) {
    val _ = number(id).flag(false)
    val _ = text(text)
}

private fun RunningRemote.finds(id: Int, isFound: Boolean) {
    link.says(RemoteEvent.Searched) { val _ = number(id).flag(isFound) }
}

private suspend fun failureWith(link: FakeLink?): WebFailure? = driverOf(link).start()

class RemoteDriverTest : FunSpec({
    test("a system without the engine says what is missing") {
        val missing = WebFailure(WebFailureReason.EngineMissing, "nothing there")
        val ended = FakeLink(problem = missing)
        ended.ends()

        failureWith(null) shouldBe WebFailure(WebFailureReason.EngineMissing)
        failureWith(ended) shouldBe missing
    }

    test("a helper that ends too early is not a missing engine, and one that never starts neither") {
        val ended = FakeLink(problem = WebFailure(WebFailureReason.Crashed, "ended with 1"))
        ended.ends()

        failureWith(ended) shouldBe WebFailure(WebFailureReason.Crashed, "ended with 1")
        driverOf(starter = { error("no process") }).start() shouldBe WebFailure(WebFailureReason.Crashed, "no process")
    }

    test("a helper that ends says how") {
        val link = FakeLink(problem = WebFailure(WebFailureReason.EngineMissing, "signal 9"))
        link.says(RemoteEvent.Ready) { text("2.54") }
        val host = FakeHost()
        driverOf(host = host, starter = { link }).start() shouldBe null
        link.ends()

        eventually(5.seconds) {
            val failed = host.events.filterIsInstance<DriverEvent.Failed>()
            failed.single().failure shouldBe WebFailure(WebFailureReason.Crashed, "signal 9")
        }
    }

    test("a page that crashed in a living helper answers nobody any more") {
        val gtk = startedRemote()
        val searching = async { gtk.driver.find(text = "a", isBackward = false) }
        gtk.sends(search(id = 1, text = "a"))
        gtk.link.says(RemoteEvent.Failed) { val _ = byte(2).text("") }

        searching.await() shouldBe false
        gtk.driver.close()
    }

    test("a helper that is refused or silent is ended") {
        val refused = FakeLink()
        refused.says(RemoteEvent.Failed) { val _ = byte(4).text("in use") }
        val silent = FakeLink()

        failureWith(refused) shouldBe WebFailure(WebFailureReason.Unsupported, "in use")
        failureWith(silent)?.reason shouldBe WebFailureReason.TimedOut
        refused.isClosed shouldBe true
        silent.isClosed shouldBe true
    }

    test("a helper nobody waits for any more is ended") {
        val link = FakeLink()
        val starting = async(start = CoroutineStart.UNDISPATCHED) { driverOf(link, patience = 1.minutes).start() }

        starting.cancelAndJoin()

        link.isClosed shouldBe true
    }

    test("a page that does not keep up loses messages, but not itself") {
        val link = FakeLink(isBlocked = true)
        link.says(RemoteEvent.Ready) { text("2.54") }
        val driver = driverOf(link)
        driver.start() shouldBe null

        repeat(MESSAGES) { driver.send(text = "x".repeat(LARGE), origin = APP) }

        link.isClosed shouldBe false
        driver.close()
        link.isClosed shouldBe true
    }

    test("a page whose commands wait without end is ended") {
        val link = FakeLink(isBlocked = true)
        link.says(RemoteEvent.Ready) { text("2.54") }
        val driver = driverOf(link)
        driver.start() shouldBe null

        repeat(COMMANDS) { driver.stop() }

        eventually(5.seconds) { link.isClosed shouldBe true }
    }

    test("every call reaches the page") {
        val gtk = startedRemote()
        val driver = gtk.driver

        driver.load(PAGE)
        driver.reload()
        driver.stop()
        driver.move(-1)
        driver.move(1)
        driver.zoom(ZOOM)
        driver.print()

        gtk.sends(command(RemoteCommand.Load) { val _ = text(PAGE) })
        gtk.sends(command(RemoteCommand.Reload))
        gtk.sends(command(RemoteCommand.Stop))
        gtk.sends(command(RemoteCommand.Move) { val _ = flag(true) })
        gtk.sends(command(RemoteCommand.Move) { val _ = flag(false) })
        gtk.sends(command(RemoteCommand.Zoom) { val _ = decimal(ZOOM.toDouble()) })
        gtk.sends(command(RemoteCommand.Print))
        driver.close()
    }

    test("a message is sent only to the origin it is for") {
        val gtk = startedRemote()

        gtk.driver.send(text = "hi", origin = APP)

        eventually(5.seconds) { gtk.link.sent shouldHaveSize 2 }
        val sent = gtk.link.sent.last()
        val script = sent.hexToByteArray().decodeToString()
        script shouldContain "__kiroReceive"
        script shouldContain APP
        gtk.driver.close()
    }

    test("scripts and searches get their own answers") {
        val gtk = startedRemote()
        val good = async { gtk.driver.evaluate(SCRIPT) }
        eventually(5.seconds) { gtk.link.sent shouldHaveSize 2 }
        val bad = async { gtk.driver.evaluate("throw 1") }
        eventually(5.seconds) { gtk.link.sent shouldHaveSize SEARCH }
        val found = async { gtk.driver.find(text = "a", isBackward = true) }
        gtk.sends(
            command(RemoteCommand.Find) {
                val _ = number(SEARCH).flag(true)
                val _ = text("a")
            },
        )

        gtk.link.says(RemoteEvent.Evaluated) { answer(id = 2, isDone = false, text = "no") }
        gtk.link.says(RemoteEvent.Evaluated) { answer(id = 1, isDone = true, text = "1") }
        gtk.link.says(RemoteEvent.Searched) { val _ = number(SEARCH).flag(true) }

        good.await() shouldBe Outcome.Success("1")
        bad.await() shouldBe Outcome.Failure(WebFailure(WebFailureReason.ScriptFailed, "no"))
        found.await() shouldBe true
        gtk.driver.close()
    }

    test("a helper that dies takes nothing with it and comes back with the page") {
        val gtk = startedRemote()
        gtk.driver.load(PAGE)
        (gtk.driver.surface as GtkView).resize(width = 20, height = 10, scale = 1.0)
        gtk.driver.zoom(2f)
        val waiting = async { gtk.driver.evaluate(SCRIPT) }
        val searching = async { gtk.driver.find(text = "a", isBackward = false) }
        eventually(5.seconds) { gtk.link.sent shouldHaveSize CALLS }
        gtk.link.ends()

        gtk.hears<DriverEvent.Failed>().failure.reason shouldBe WebFailureReason.Crashed
        waiting.await() shouldBe Outcome.Failure(WebFailure(WebFailureReason.Crashed))
        searching.await() shouldBe false
        gtk.driver.evaluate(SCRIPT) shouldBe Outcome.Failure(WebFailure(WebFailureReason.Crashed))
        gtk.driver.find(text = "a", isBackward = false) shouldBe false
        gtk.driver.reload()
        eventually(5.seconds) { gtk.links shouldHaveSize 2 }
        gtk.sends(command(RemoteCommand.Load) { val _ = text(PAGE) })
        gtk.sends(command(RemoteCommand.Zoom) { val _ = decimal(2.0) })
        gtk.sends(
            command(RemoteCommand.Resize) {
                val _ = number(20).number(10)
                val _ = decimal(1.0)
            },
        )
        gtk.driver.close()
    }

    test("the last page that was asked for wins, however late the helper is ready") {
        val gtk = restarting()
        gtk.driver.load(OTHER)
        gtk.driver.zoom(2f)
        gtk.driver.load(LAST)
        gtk.link.sent.toList() shouldHaveSize 1
        gtk.ready(gtk.link)
        gtk.sends(command(RemoteCommand.Zoom) { val _ = decimal(2.0) })
        gtk.sends(load(LAST))
        gtk.driver.print()
        gtk.sends(command(RemoteCommand.Print))
        val loads = listOf(PAGE, OTHER, LAST).map(::load)
        gtk.link.sent.filter(loads::contains) shouldContainExactly listOf(load(LAST))
        gtk.links shouldHaveSize 2
        gtk.driver.close()
    }

    test("a load that was stopped before the helper is ready never happens") {
        val gtk = restarting()
        gtk.driver.load(LAST)
        gtk.driver.stop()
        gtk.hears<DriverEvent.Progressed> { event -> !event.isLoading }
        gtk.ready(gtk.link)
        gtk.driver.zoom(2f)
        gtk.sends(command(RemoteCommand.Zoom) { val _ = decimal(2.0) })
        gtk.link.sent.toList() shouldNotContain load(LAST)
        gtk.driver.reload()
        gtk.sends(load(LAST))
        gtk.driver.close()
    }

    test("nobody waits for an answer of a helper that is not ready") {
        val gtk = restarting()
        gtk.driver.evaluate(SCRIPT) shouldBe Outcome.Failure(WebFailure(WebFailureReason.Crashed))
        gtk.driver.find(text = "a", isBackward = false) shouldBe false
        gtk.link.sent.toList() shouldHaveSize 1
        gtk.ready(gtk.link)
        gtk.sends(load(PAGE))
        gtk.driver.close()
    }

    test("a helper that cannot be started again says so, and the next try starts one") {
        val gtk = startedRemote()
        gtk.driver.load(PAGE)
        gtk.link.ends()
        gtk.hears<DriverEvent.Failed>()
        gtk.problem = "no process left"
        listOf({ gtk.driver.reload() }, { gtk.driver.load(OTHER) }).forEach { attempt ->
            gtk.host.events.clear()
            attempt()
            val failure = gtk.hears<DriverEvent.Failed>().failure
            failure shouldBe WebFailure(WebFailureReason.Crashed, "no process left")
        }
        gtk.problem = null
        gtk.driver.reload()

        eventually(5.seconds) { gtk.links shouldHaveSize 2 }
        gtk.sends(load(OTHER))
        gtk.driver.close()
    }

    test("a page that comes back is the one that was shown last") {
        val steps = listOf(
            listOf(RemoteEvent.Moved to OTHER) to OTHER,
            listOf(RemoteEvent.Moved to OTHER, RemoteEvent.Renamed to "$OTHER#part") to "$OTHER#part",
            listOf(RemoteEvent.Moved to OTHER, RemoteEvent.Renamed to "https://other.example.com/") to OTHER,
        )
        steps.forEach { [moves, shown] ->
            val gtk = startedRemote()
            gtk.driver.load(PAGE)
            moves.forEach { [event, address] -> gtk.moves(event = event, address = address) }
            gtk.link.ends()
            gtk.hears<DriverEvent.Failed>()
            gtk.driver.reload()

            eventually(5.seconds) { gtk.links shouldHaveSize 2 }
            gtk.sends(load(shown))
            gtk.driver.close()
        }
    }

    test("a page that may not come back says so") {
        val gtk = startedRemote()
        gtk.moves(event = RemoteEvent.Moved, address = BAD)
        gtk.link.ends()
        gtk.hears<DriverEvent.Failed>()
        gtk.driver.reload()
        gtk.sends(load(BAD))

        gtk.link.says(RemoteEvent.Decide) {
            val _ = number(1).byte(0)
            val _ = byte(0).text(BAD)
        }

        val refused = WebFailure(WebFailureReason.NotAllowed)
        gtk.hears<DriverEvent.Failed> { event -> event.failure == refused }.failure shouldBe refused
        gtk.driver.close()
    }

    test("every search gets its own answer, however late the one before is answered") {
        val gtk = startedRemote()
        val first = async { gtk.driver.find(text = "a", isBackward = false) }
        gtk.sends(search(id = 1, text = "a"))
        val second = async { gtk.driver.find(text = "ab", isBackward = false) }
        gtk.driver.print()
        gtk.sends(command(RemoteCommand.Print))
        gtk.link.sent.toList() shouldNotContain search(id = 2, text = "ab")

        gtk.finds(id = 1, isFound = true)
        first.await() shouldBe true
        gtk.sends(search(id = 2, text = "ab"))
        gtk.finds(id = 2, isFound = false)

        second.await() shouldBe false
        gtk.driver.close()
    }

    test("a search nobody waits for any more is answered before the next one starts") {
        val gtk = startedRemote()
        val left = async { gtk.driver.find(text = "a", isBackward = false) }
        gtk.sends(search(id = 1, text = "a"))
        left.cancelAndJoin()
        val next = async { gtk.driver.find(text = "ab", isBackward = false) }
        gtk.driver.print()
        gtk.sends(command(RemoteCommand.Print))
        gtk.link.sent.toList() shouldNotContain search(id = 2, text = "ab")

        gtk.finds(id = 1, isFound = false)
        gtk.sends(search(id = 2, text = "ab"))
        gtk.finds(id = 2, isFound = true)

        next.await() shouldBe true
        gtk.driver.close()
    }

    test("a helper that speaks nonsense is ended") {
        val gtk = startedRemote()

        gtk.link.says(RemoteEvent.Titled) { val _ = number(-1) }

        gtk.hears<DriverEvent.Failed>().failure.reason shouldBe WebFailureReason.Crashed
        gtk.link.isClosed shouldBe true
    }

    test("a closed page stays closed") {
        val gtk = startedRemote()

        gtk.driver.close()
        gtk.driver.close()
        gtk.driver.reload()
        gtk.driver.load(PAGE)

        gtk.links shouldHaveSize 1
        gtk.link.isClosed shouldBe true
        WebOrigin.parse(PAGE.dropLast(1))?.isSecure shouldBe true
    }
})
