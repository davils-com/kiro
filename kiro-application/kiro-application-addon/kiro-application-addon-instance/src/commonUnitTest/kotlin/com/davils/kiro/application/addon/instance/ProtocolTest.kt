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

package com.davils.kiro.application.addon.instance

import com.davils.kaddon.core.HostOutcome
import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.MINIMIZED
import com.davils.kiro.application.addon.instance.fixture.PROFILE
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.REQUEST
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.WAIT
import com.davils.kiro.application.addon.instance.fixture.absolute
import com.davils.kiro.application.addon.instance.fixture.failure
import com.davils.kiro.application.addon.instance.fixture.forwardOf
import com.davils.kiro.application.addon.instance.fixture.frameOf
import com.davils.kiro.application.addon.instance.fixture.greeted
import com.davils.kiro.application.addon.instance.fixture.handed
import com.davils.kiro.application.addon.instance.fixture.scoped
import com.davils.kiro.application.addon.instance.fixture.valueOf
import com.davils.kiro.application.addon.instance.fixture.verdictOf
import com.davils.kiro.application.addon.instance.internal.Arrival
import com.davils.kiro.application.addon.instance.internal.Bounds
import com.davils.kiro.application.addon.instance.internal.Election
import com.davils.kiro.application.addon.instance.internal.Hello
import com.davils.kiro.application.addon.instance.internal.Identity
import com.davils.kiro.application.addon.instance.internal.Link
import com.davils.kiro.application.addon.instance.internal.Received
import com.davils.kiro.application.addon.instance.internal.Seat
import com.davils.kiro.application.addon.instance.internal.Verdict
import com.davils.kiro.application.addon.instance.internal.Welcome
import com.davils.kiro.application.addon.instance.internal.Wire
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import com.davils.kiro.application.core.activation.Limits as ActivationLimits

private const val ID: String = "0123456789abcdef0123456789abcdef"

private const val IDENTITY: String = "state://instance/instance.id"

private const val FORWARD: Byte = 3

private val LATER: Duration = 200.milliseconds

private val PACE: Duration = 110.milliseconds

private suspend fun Plant.answering(scope: CoroutineScope, answer: suspend (Link) -> Unit) {
    election = { _ -> Election { Seat.Taken } }
    write(scope = scope, path = IDENTITY, text = ID)
    val listener = checkNotNull(courier.listen(Identity.nameOf(host = Plant.NAME, id = ID), Limits.MAX_FRAME_BYTES))
    val _ = scope.launch {
        val arrival = listener.accept()
        val link = (arrival as Arrival.Connected).link
        val _ = link.receive()
        answer(link)
    }
}

private suspend fun Plant.refusedWith(scope: CoroutineScope): String? {
    val application = application(scope, arguments = listOf(MINIMIZED))
    val refusal = application.start().failureOrNull()
    val failure = refusal.shouldBeInstanceOf<StartFailure.AddonFailed>()
    failure.cause shouldBe HandoffException::class
    val _ = application.stop()
    return failure()
}

class ProtocolTest : FunSpec({
    test("answers another version of the protocol with its own and closes") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val link = plant.raw(scope)
            link.greeted(protocol = 2)?.protocol shouldBe Limits.PROTOCOL
            link.receive() shouldBe Received.Closed
            leading.awaitEvent(InstanceEvent.ProtocolMismatch(2))
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.ProtocolMismatch))
            first.stop().isClean shouldBe true
        }
    }

    test("refuses what is malformed, too large or not allowed") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val oversized = ByteString(ByteArray(Limits.MAX_FRAME_BYTES + 1))
            val greeted = plant.raw(scope)
            greeted.greeted()
            greeted.verdictOf(oversized) shouldBe null
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.TooLarge))
            plant.raw(scope).handed(forwardOf(arguments = List(Limits.MAX_ARGUMENTS + 1) { _ -> MINIMIZED })) shouldBe
                ForwardRejection.TooLarge
            plant.raw(scope).handed(forwardOf(links = List(Limits.MAX_LINKS + 1) { _ -> LINK })) shouldBe
                ForwardRejection.TooLarge
            plant.raw(scope).handed(forwardOf(arguments = listOf("--nope"))) shouldBe ForwardRejection.UnknownArgument
            plant.raw(scope).handed(forwardOf(arguments = listOf(PROFILE))) shouldBe ForwardRejection.UnknownArgument
            plant.raw(scope).handed(forwardOf(links = listOf("evil://x"))) shouldBe ForwardRejection.DisallowedScheme
            plant.raw(scope).handed(forwardOf(links = listOf("myapp://me@host/x"))) shouldBe
                ForwardRejection.InvalidLink
            plant.raw(scope).handed(forwardOf(files = listOf("relative/a.txt"))) shouldBe ForwardRejection.InvalidFile
            first.stop().isClean shouldBe true
        }
    }

    test("refuses a garbled hello and a garbled handoff") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val garbled = plant.raw(scope)
            val _ = garbled.send(ByteString(byteArrayOf(9, 9, 9)))
            garbled.receive() shouldBe Received.Closed
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.Malformed))
            val link = plant.raw(scope)
            link.greeted()
            link.verdictOf(ByteString(byteArrayOf(FORWARD, 1)))?.rejection shouldBe ForwardRejection.Malformed
            first.stop().isClean shouldBe true
        }
    }

    test("takes a valid handoff over the connection and limits how often") {
        scoped { scope ->
            val plant = Plant()
            plant.policy(scope, "limits:", "  forwardsPerSecond: 1")
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val forward = forwardOf(arguments = listOf("$PROFILE=work"), files = listOf(absolute("a.txt")))
            plant.raw(scope).handed(forward) shouldBe null
            plant.raw(scope).handed(forward) shouldBe ForwardRejection.RateLimited
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.RateLimited))
            first.stop().isClean shouldBe true
        }
    }

    test("fails closed when the running instance speaks another protocol") {
        scoped { scope ->
            val plant = Plant()
            plant.answering(scope) { link -> val _ = link.send(Wire.encode(Welcome(protocol = 2))) }
            plant.refusedWith(scope) shouldBe HandoffFailure.ProtocolMismatch.name
        }
    }

    test("fails closed when the running instance answers nonsense or for another request") {
        scoped { scope ->
            val plant = Plant()
            plant.answering(scope) { link -> val _ = link.send(ByteString(byteArrayOf(7))) }
            plant.refusedWith(scope) shouldBe HandoffFailure.Unreachable.name
            val other = Plant()
            other.answering(scope) { link ->
                val _ = link.send(Wire.encode(Welcome(Limits.PROTOCOL)))
                val _ = link.receive()
                val _ = link.send(Wire.encode(Verdict(requestId = REQUEST, rejection = null)))
            }
            other.refusedWith(scope) shouldBe HandoffFailure.Unreachable.name
            val garbled = Plant()
            garbled.answering(scope) { link ->
                val _ = link.send(Wire.encode(Welcome(Limits.PROTOCOL)))
                val _ = link.receive()
                val _ = link.send(ByteString(byteArrayOf(4)))
            }
            garbled.refusedWith(scope) shouldBe HandoffFailure.Unreachable.name
        }
    }

    test("fails closed when the connection is lost while handing over") {
        scoped { scope ->
            val plant = Plant()
            plant.answering(scope) { link -> link.close() }
            plant.refusedWith(scope) shouldBe HandoffFailure.Unreachable.name
            val other = Plant()
            other.answering(scope) { link ->
                val _ = link.send(Wire.encode(Welcome(Limits.PROTOCOL)))
                link.close()
            }
            other.refusedWith(scope) shouldBe HandoffFailure.Unreachable.name
        }
    }

    test("waits for the identity of the running instance before it connects") {
        scoped { scope ->
            val plant = Plant()
            plant.election = { _ -> Election { Seat.Taken } }
            val name = Identity.nameOf(host = Plant.NAME, id = ID)
            val listener = checkNotNull(plant.courier.listen(name, Limits.MAX_FRAME_BYTES))
            val _ = scope.launch {
                delay(LATER)
                plant.write(scope = scope, path = IDENTITY, text = ID)
                val link = (listener.accept() as Arrival.Connected).link
                val _ = link.receive()
                val _ = link.send(Wire.encode(Welcome(Limits.PROTOCOL)))
                val forward = frameOf(link.receive())?.let { bytes -> valueOf(Wire.forward(bytes, Bounds())) }
                val verdict = Verdict(requestId = checkNotNull(forward).requestId, rejection = null)
                val _ = link.send(Wire.encode(verdict))
            }
            val application = plant.application(scope)
            val outcome = application.start().getOrNull()
            outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            val _ = application.stop()
        }
    }

    test("refuses handoffs beyond what the application holds while nothing takes them") {
        scoped { scope ->
            val plant = Plant()
            plant.hasHandler = false
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val answers = List(ActivationLimits.MAX_PENDING) { _ ->
                delay(PACE)
                plant.raw(scope).handed(forwardOf(links = listOf(LINK)))
            }
            answers.first() shouldBe null
            answers.last() shouldBe ForwardRejection.Refused
            first.stop().isClean shouldBe true
        }
    }

    test("names itself in the hello with the version of the application") {
        scoped { scope ->
            val plant = Plant()
            val hello = CompletableDeferred<Hello?>()
            plant.election = { _ -> Election { Seat.Taken } }
            plant.write(scope = scope, path = IDENTITY, text = ID)
            val name = Identity.nameOf(host = Plant.NAME, id = ID)
            val listener = checkNotNull(plant.courier.listen(name, Limits.MAX_FRAME_BYTES))
            val served = scope.launch {
                val link = (listener.accept() as Arrival.Connected).link
                val _ = hello.complete(frameOf(link.receive())?.let { bytes -> valueOf(Wire.hello(bytes)) })
                val _ = link.send(Wire.encode(Welcome(Limits.PROTOCOL)))
                val forward = frameOf(link.receive())?.let { bytes -> valueOf(Wire.forward(bytes, Bounds())) }
                val verdict = Verdict(requestId = checkNotNull(forward).requestId, rejection = null)
                val _ = link.send(Wire.encode(verdict))
            }
            val application = plant.application(scope, arguments = listOf(LINK))
            val outcome = application.start().getOrNull()
            outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            withTimeout(WAIT) { served.join() }
            val greeted = hello.await()
            greeted?.version shouldBe "1.0.0"
            greeted?.protocol shouldBe Limits.PROTOCOL
            val _ = application.stop()
        }
    }
})
