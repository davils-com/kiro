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

package com.davils.kiro.ui.window.notification.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kiro.ui.window.notification.NotificationButton
import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kiro.ui.window.notification.linux.fixture.Desk
import com.davils.kiro.ui.window.notification.linux.fixture.FakeBus
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val EXPORT: String = "export"

private const val OPEN: String = "open"

private const val NAME: String = "Studio"

private const val TITLE: String = "Done"

private const val DEFAULT: String = "default"

private const val NOTIFY: String = "Notify"

private const val CLOSE: String = "CloseNotification"

private const val SERVICE: String = "org.freedesktop.Notifications"

private const val SERVICE_PATH: String = "/org/freedesktop/Notifications"

private const val INVOKED: String = "ActionInvoked"

private const val LONG: Int = 2_000

private const val SIZE_OFFSET: Int = 4

private const val PATIENCE: Long = 10

private val Identity: NotificationIdentity = NotificationIdentity(applicationId = "com.acme.studio", name = NAME)

private val Export: NotificationSpec = NotificationSpec(
    id = EXPORT,
    title = TITLE,
    message = "a < b & c > d",
    urgency = NotificationUrgency.Critical,
    isSilent = true,
    buttons = listOf(NotificationButton(id = OPEN, label = "Open")),
)

private fun waitingFor(gate: () -> CompletableFuture<Unit>): DbusMock.(DbusMessage) -> Unit = { call ->
    if (call.member == NOTIFY) gate().get(PATIENCE, TimeUnit.SECONDS)
}

private suspend fun opened(
    capabilities: List<String>? = listOf("actions", "body-markup"),
    greeting: String = "OK 1234",
    timeout: Duration = 5.seconds,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    beforeReply: DbusMock.(DbusMessage) -> Unit = {},
    test: suspend (FakeBus, Outcome<NotificationHost, NotificationObstacle>, List<NotificationSignal>) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val signals = CopyOnWriteArrayList<NotificationSignal>()
    FakeBus(capabilities = capabilities, greeting = greeting, beforeReply = beforeReply).use { bus ->
        bus.start(scope)
        val hosts = FreedesktopNotifications(environment = bus.environment, timeout = timeout)
        val host = hosts.open(identity = Identity, scope = scope, onSignal = signals::add)
        test(bus, host, signals)
    }
    scope.cancel()
}

private suspend fun desk(
    capabilities: List<String> = listOf("actions", "body-markup"),
    test: suspend Desk.() -> Unit,
) {
    opened(capabilities = capabilities) { bus, outcome, signals ->
        val host = checkNotNull(outcome.getOrNull())
        Desk(bus = bus, host = host, signals = signals).test()
    }
}

class FreedesktopNotificationsTest : FunSpec({
    context("the notifications of a Linux desktop") {
        test("are sent with their texts, their urgency and their buttons") {
            desk {
                host.capabilities shouldBe
                    NotificationCapabilities(hasButtons = true, isReplacing = true, isResponsive = true)
                host.permission() shouldBe NotificationPermission.Granted
                host.requestPermission() shouldBe NotificationPermission.Granted
                host.show(Export) shouldBe true

                val call = bus.callsOf(NOTIFY).single()
                call.signature shouldBe "susssasa{sv}i"
                val reader = call.reader()
                reader.string() shouldBe NAME
                reader.int() shouldBe 0
                reader.string() shouldBe ""
                reader.string() shouldBe TITLE
                reader.string() shouldBe "a &lt; b &amp; c &gt; d"
                reader.strings() shouldBe listOf(DEFAULT, "", "0", "Open")
            }
        }

        test("replace the one with the same id and are taken back") {
            desk {
                host.show(Export) shouldBe true
                host.show(Export) shouldBe true
                val replaced = bus.readerOf(NOTIFY)
                replaced.string() shouldBe NAME
                replaced.int() shouldBe 1
                host.withdraw(EXPORT)
                host.withdraw("unknown")
                val closed = bus.callsOf(CLOSE).single()
                closed.reader().int() shouldBe 2
            }
        }

        test("leave the text and the buttons out that the desktop does not know") {
            desk(capabilities = emptyList()) {
                host.capabilities.hasButtons shouldBe false
                host.show(Export) shouldBe true
                val reader = bus.readerOf(NOTIFY)
                repeat(2) { val _ = reader.string() to reader.int() }
            }
        }

        test("tell what a person did, and only when their own service says so") {
            desk {
                host.show(Export) shouldBe true
                bus.signal(member = INVOKED, number = 1, sender = ":1.66") { string(DEFAULT) }
                bus.signal(member = INVOKED, number = 9) { string(DEFAULT) }
                bus.signal(member = INVOKED, number = 1) { string("7") }
                bus.signal(member = "ActivationToken", number = 1) { string("token") }
                bus.signal(member = INVOKED, number = 1) { string(DEFAULT) }
                bus.signal(member = INVOKED, number = 1) { string("0") }
                bus.signal(member = "NotificationClosed", number = 1) { int(2) }
                eventually(5.seconds) {
                    signals shouldBe listOf(
                        NotificationSignal.Activated(EXPORT),
                        NotificationSignal.Pressed(id = EXPORT, button = OPEN),
                        NotificationSignal.Closed(EXPORT),
                    )
                }
                host.close()
                host.show(Export) shouldBe false
            }
        }

        test("hear what a person did before the service answered") {
            opened(beforeReply = { call ->
                if (call.member == NOTIFY) {
                    signal(path = SERVICE_PATH, interfaceName = SERVICE, member = INVOKED) {
                        int(1)
                        string(DEFAULT)
                    }
                }
            }) { _, outcome, signals ->
                val host = checkNotNull(outcome.getOrNull())
                host.show(Export) shouldBe true
                eventually(5.seconds) { signals shouldBe listOf(NotificationSignal.Activated(EXPORT)) }
                host.close()
            }
        }

        test("are taken back when the service answers after the application has given up") {
            val gate = CompletableFuture<Unit>()
            opened(beforeReply = waitingFor { gate }) { bus, outcome, _ ->
                val host = checkNotNull(outcome.getOrNull())
                coroutineScope {
                    val showing = launch { val _ = host.show(Export) }
                    eventually(5.seconds) { bus.callsOf(NOTIFY).size shouldBe 1 }
                    showing.cancelAndJoin()
                }
                val _ = gate.complete(Unit)
                eventually(5.seconds) { bus.callsOf(CLOSE).map { call -> call.reader().int() } shouldBe listOf(1) }
                host.close()
            }
        }

        test("keep the one they replaced when the service answers after the application has given up") {
            val current = AtomicReference(CompletableFuture.completedFuture(Unit))
            opened(beforeReply = waitingFor(current::get)) { bus, outcome, signals ->
                val host = checkNotNull(outcome.getOrNull())
                host.show(Export) shouldBe true
                val late = CompletableFuture<Unit>()
                current.set(late)
                coroutineScope {
                    val showing = launch { val _ = host.show(Export) }
                    eventually(5.seconds) { bus.callsOf(NOTIFY).size shouldBe 2 }
                    showing.cancelAndJoin()
                }
                val _ = late.complete(Unit)
                bus.signal(member = INVOKED, number = 2) { string(DEFAULT) }
                eventually(5.seconds) { signals shouldBe listOf(NotificationSignal.Activated(EXPORT)) }
                bus.callsOf(CLOSE) shouldBe emptyList()
                host.close()
            }
        }

        test("go on after a signal without its values") {
            desk {
                host.show(Export) shouldBe true
                bus.signal(member = "ActivationToken", number = 1) {}
                bus.signal(member = INVOKED, number = 1) {}
                bus.signal(member = INVOKED, number = 1) { string(DEFAULT) }
                eventually(5.seconds) { signals shouldBe listOf(NotificationSignal.Activated(EXPORT)) }
            }
        }

        test("leave out null characters, for which the bus would end the connection") {
            desk {
                host.show(Export.copy(title = "Exp\u0000ort", message = "a\u0000")) shouldBe true
                val reader = bus.readerOf(NOTIFY)
                repeat(2) { val _ = reader.string() to reader.int() }
            }
        }

        test("open the service again after the bus ended the connection") {
            desk {
                host.show(Export) shouldBe true
                val huge = ByteBuffer.allocate(DbusMessage.PREFIX).order(ByteOrder.LITTLE_ENDIAN)
                huge.put('l'.code.toByte())
                huge.putInt(SIZE_OFFSET, Int.MAX_VALUE)
                bus.send(huge.array())
                eventually(5.seconds) { signals shouldBe listOf(NotificationSignal.Closed(EXPORT)) }

                host.show(Export) shouldBe true
                bus.callsOf("Hello").size shouldBe 2
                val again = bus.readerOf(NOTIFY)
                again.string() shouldBe NAME
                again.int() shouldBe 0
            }
        }
    }

    context("a desktop without notifications") {
        test("is said to have no service") {
            val missing = FreedesktopNotifications(environment = { null })
            val scope = CoroutineScope(SupervisorJob())
            missing.open(identity = Identity, scope = scope, onSignal = {}).failureOrNull() shouldBe
                NotificationObstacle.NoService
            scope.cancel()
            "$missing" shouldBe "FreedesktopNotifications"
        }

        test("is one whose bus refuses the application or whose service does not answer") {
            opened(greeting = "REJECTED EXTERNAL") { _, outcome, _ ->
                outcome.failureOrNull() shouldBe NotificationObstacle.NoService
            }
            opened(greeting = "O".repeat(LONG)) { _, outcome, _ ->
                outcome.failureOrNull() shouldBe NotificationObstacle.NoService
            }
            opened(capabilities = null, timeout = 200.milliseconds) { _, outcome, _ ->
                outcome.failureOrNull() shouldBe NotificationObstacle.NoService
            }
        }
    }
})
