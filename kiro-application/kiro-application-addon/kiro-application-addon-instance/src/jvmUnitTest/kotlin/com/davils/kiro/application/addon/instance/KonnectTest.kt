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

package com.davils.kiro.application.addon.instance

import com.davils.kaddon.core.HostOutcome
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.WAIT
import com.davils.kiro.application.addon.instance.fixture.failure
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.scoped
import com.davils.kiro.application.addon.instance.internal.Arrival
import com.davils.kiro.application.addon.instance.internal.KonnectCourier
import com.davils.kiro.application.addon.instance.internal.Received
import com.davils.kiro.application.addon.instance.internal.platformOf
import com.davils.kiro.application.addon.instance.internal.systemPlatform
import com.davils.kiro.application.addon.instance.internal.tokenOf
import com.davils.kiro.application.addon.instance.internal.windowsOf
import com.davils.kiro.application.core.activation.ActivationSource
import com.davils.kiro.platform.foreign.windows.FakeWindowsSystem
import com.davils.knot.environment.environment
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withTimeout
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration.Companion.seconds

private const val TOKEN: String = "XDG_ACTIVATION_TOKEN"

private const val STARTUP: String = "DESKTOP_STARTUP_ID"

private val SYSTEM: OperatingSystem? = OperatingSystem.resolve(System.getProperty("os.name"))

private const val PROCESS: Int = 17

private const val SMALL: Int = 16

private const val LARGE: Int = 2_048

private const val FRAME: Int = 1_024

private fun courierOf(dispatcher: CoroutineDispatcher = Dispatchers.IO): KonnectCourier = KonnectCourier(dispatcher)

private fun nameOf(label: String): String = "kiro-test-$label-${ProcessHandle.current().pid()}"

class KonnectTest : FunSpec({
    test("hands a later start over a real local connection of the same user") {
        scoped { scope ->
            val plant = Plant()
            plant.custom = platformOf(
                system = SYSTEM,
                environment = environment { layer(mapOf(TOKEN to "real-token")) },
                windows = { FakeWindowsSystem() },
            )
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            first.instance.isForwarding shouldBe true
            val second = plant.application(scope, arguments = listOf(LINK))
            val outcome = second.start().getOrNull()
            outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            val forwarded = leading.awaitActivations(2).last()
            forwarded.source shouldBe ActivationSource.Forwarded
            forwarded.links shouldBe listOf(LINK)
            forwarded.token shouldBe "real-token"
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }

    test("hands over through the platform of the system when the application names none") {
        scoped { scope ->
            val plant = Plant()
            plant.isDescribed = false
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val second = plant.application(scope, arguments = listOf(LINK))
            val outcome = second.start().getOrNull()
            outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }

    test("refuses a handoff beyond the limit of the policy at once over a real local connection") {
        scoped { scope ->
            val plant = Plant()
            plant.isDescribed = false
            plant.policy(scope, "limits:", "  frameBytes: $FRAME")
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val second = plant.application(scope, arguments = listOf("$LINK/" + "x".repeat(LARGE)))
            second.start().getOrNull() shouldBe null
            plant.failure() shouldBe HandoffFailure.Rejected.name
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }

    test("reads only frames within their bound and notices a closed connection") {
        scoped { scope ->
            val courier = courierOf()
            val name = nameOf("frames")
            val listener = courier.listen(name, frameBytes = FRAME).shouldNotBeNull()
            val accepted = scope.async { listener.accept() }
            val client = courier.connect(name, timeout = 5.seconds).shouldNotBeNull()
            val server = withTimeout(WAIT) { accepted.await() }.shouldBeInstanceOf<Arrival.Connected>().link
            client.send(ByteString(ByteArray(SMALL))) shouldBe true
            val frame = server.receive().shouldBeInstanceOf<Received.Frame>()
            frame.bytes.size shouldBe SMALL
            client.send(ByteString(ByteArray(LARGE))) shouldBe true
            server.receive() shouldBe Received.TooLarge
            client.toString() shouldBe "KonnectLink(open=true)"
            client.close()
            server.receive() shouldBe Received.Closed
            server.close()
            listener.close()
            withTimeout(WAIT) { listener.accept() } shouldBe Arrival.Closed
            listener.toString() shouldBe "KonnectListener(IpcServer(user:$name, Closed))"
            courier.toString() shouldBe "KonnectCourier"
        }
    }

    test("connects to nothing that does not listen or has no valid name") {
        val courier = courierOf()
        courier.connect(nameOf("absent"), timeout = 1.seconds) shouldBe null
        courier.connect("Not A Name", timeout = 1.seconds) shouldBe null
        courier.listen("Not A Name", frameBytes = FRAME) shouldBe null
    }

    test("reads the activation token of the desktop only when it is printable and bounded") {
        tokenOf(environment { layer(mapOf(TOKEN to "a", STARTUP to "b")) }) shouldBe "a"
        tokenOf(environment { layer(mapOf(STARTUP to "b")) }) shouldBe "b"
        tokenOf(environment { layer(mapOf(TOKEN to "a\u0001")) }) shouldBe null
        tokenOf(environment { layer(mapOf(TOKEN to "x".repeat(Limits.MAX_TOKEN_LENGTH + 1))) }) shouldBe null
        tokenOf(environment { layer(emptyMap()) }) shouldBe null
    }

    test("lets the running instance take the foreground on Windows only") {
        val windows = FakeWindowsSystem()
        val platform = platformOf(OperatingSystem.Windows, environment { layer(emptyMap()) }, windows = { windows })
        platform.foreground(PROCESS.toLong())
        platform.foreground(-1)
        platform.foreground(Long.MAX_VALUE)
        windows.foregrounds shouldBe listOf(PROCESS)
        val other = FakeWindowsSystem()
        platformOf(OperatingSystem.Linux, environment { layer(emptyMap()) }, windows = { other }).foreground(
            PROCESS.toLong(),
        )
        other.foregrounds shouldBe emptyList()
    }

    test("the platform of the system ends a later start and names this process") {
        val platform = systemPlatform()
        platform.isConcluding shouldBe true
        platform.processId shouldBe ProcessHandle.current().pid()
        platform.toString() shouldBe "InstancePlatform(concluding=true)"
        windowsOf().toString() shouldStartWith "Win32System"
    }
})
