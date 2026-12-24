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
import com.davils.kiro.platform.web.fixture.command
import com.davils.kiro.platform.web.fixture.startedRemote
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.outcome.Outcome
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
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

private fun RemoteMessage.answer(id: Int, isDone: Boolean, text: String) {
    val _ = number(id).flag(isDone)
    val _ = text(text)
}

private fun driverOf(link: FakeLink?, patience: Duration = 300.milliseconds): RemoteDriver {
    val host = FakeHost()
    return RemoteDriver(
        host = host,
        setup = RemoteSetup(options = host.options, dialect = GtkDialect) { "" },
        starter = { link },
        patience = patience,
        viewOf = { send -> GtkView(opener = { _, _ -> null }, send = send) },
    )
}

private suspend fun failureWith(link: FakeLink?): WebFailure? = driverOf(link).start()

class RemoteDriverTest : FunSpec({
    test("a system without the engine says what is missing") {
        val ended = FakeLink(problem = "nothing there")
        ended.ends()

        failureWith(null) shouldBe WebFailure(WebFailureReason.EngineMissing)
        failureWith(ended) shouldBe WebFailure(WebFailureReason.EngineMissing, "nothing there")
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
