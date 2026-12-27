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
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.MINIMIZED
import com.davils.kiro.application.addon.instance.fixture.MemoryListener
import com.davils.kiro.application.addon.instance.fixture.PROFILE
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.absolute
import com.davils.kiro.application.addon.instance.fixture.failure
import com.davils.kiro.application.addon.instance.fixture.forwardOf
import com.davils.kiro.application.addon.instance.fixture.handed
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.scoped
import com.davils.kiro.application.addon.instance.internal.Arrival
import com.davils.kiro.application.addon.instance.internal.Election
import com.davils.kiro.application.addon.instance.internal.Seat
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.kiro.application.core.activation.ActivationSource
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

private const val HANDOFF: String = "instance.handoff"

private const val FAILED: String = "This start could not hand over to the running instance, so it fails closed"

private const val LONG_ARGUMENTS: Int = 16

private const val IGNORED: Int = 4

private const val STARTUP: String = "startup-77"

private suspend fun Application.running(): Application {
    start().getOrNull() shouldBe HostOutcome.Running
    return this
}

private suspend fun Application.concluded(): HostOutcome.Concluded {
    val outcome = start().getOrNull()
    return outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
}

private suspend fun Application.refused() {
    val refusal = start().failureOrNull()
    val failure = refusal.shouldBeInstanceOf<StartFailure.AddonFailed>()
    failure.cause shouldBe HandoffException::class
    val _ = stop()
}

class InstanceTest : FunSpec({
    test("hands a later start over to the running instance, which takes its arguments, files and links") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading, arguments = listOf(MINIMIZED)).running()
            first.instance.role shouldBe InstanceRole.Primary
            first.instance.isForwarding shouldBe true
            plant.activation = STARTUP
            val file = absolute("report.txt")
            val second = plant.application(scope, arguments = listOf(PROFILE, "work", file, LINK))
            second.concluded().reason shouldBe HANDOFF
            val activations = leading.awaitActivations(2)
            activations[0].source shouldBe ActivationSource.Launch
            activations[0].arguments shouldBe listOf(MINIMIZED)
            val forwarded = activations[1]
            forwarded.source shouldBe ActivationSource.Forwarded
            forwarded.arguments shouldBe listOf(PROFILE, "work")
            forwarded.files shouldBe listOf(FilePath.parse(file))
            forwarded.links shouldBe listOf(LINK)
            forwarded.token shouldBe STARTUP
            plant.foregrounds shouldBe listOf(MemoryListener.SERVER)
            leading.awaitEvent(InstanceEvent.Forwarded(count = 4, outcome = ActivationResult.Delivered))
            leading.events shouldContain InstanceEvent.Elected(InstanceRole.Primary)
            plant.logging.messages shouldContain "This start handed over to the running instance and ends"
            second.stop().isClean shouldBe true
            first.stop().isClean shouldBe true
            first.host.health().status shouldBe HealthStatus.Down
        }
    }

    test("runs without the settings of Config") {
        scoped { scope ->
            val plant = Plant()
            plant.isConnected = false
            val first = plant.application(scope).running()
            first.instance.isForwarding shouldBe true
            first.stop().isClean shouldBe true
        }
    }

    test("ends at once, for nothing waits for the lock that is given back last") {
        scoped { scope ->
            val plant = Plant()
            val first = plant.application(scope).running()
            val spent = measureTime { first.stop().isClean shouldBe true }
            spent shouldBeLessThan 5.seconds
        }
    }

    test("takes over once the running instance stopped") {
        scoped { scope ->
            val plant = Plant()
            val first = plant.application(scope).running()
            first.stop().isClean shouldBe true
            val second = plant.application(scope).running()
            second.instance.role shouldBe InstanceRole.Primary
            second.stop().isClean shouldBe true
        }
    }

    test("becomes the instance when the running one ends instead of answering") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope).running()
            plant.courier.isDeaf = true
            val second = plant.application(scope, leading, arguments = listOf(LINK)) { handoffTimeout = 10.seconds }
            val starting = scope.async { second.running() }
            leading.awaitEvent(InstanceEvent.Elected(InstanceRole.Secondary))
            first.stop().isClean shouldBe true
            starting.await().instance.role shouldBe InstanceRole.Primary
            leading.awaitActivations(1).single().links shouldBe listOf(LINK)
            second.stop().isClean shouldBe true
        }
    }

    test("fails closed when the running instance does not answer") {
        scoped { scope ->
            val plant = Plant()
            val first = plant.application(scope).running()
            plant.courier.isDeaf = true
            plant.application(scope) { handoffTimeout = 1.seconds }.refused()
            plant.logging.messages shouldContain FAILED
            plant.failure() shouldBe HandoffFailure.Unreachable.name
            first.stop().isClean shouldBe true
        }
    }

    test("refuses the handoff of an argument the application does not declare") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading).running()
            plant.application(scope, arguments = listOf("--unknown")).refused()
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.UnknownArgument))
            plant.failure() shouldBe HandoffFailure.Rejected.name
            first.stop().isClean shouldBe true
        }
    }

    test("refuses the handoff of a link of another scheme") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading).running()
            plant.application(scope, arguments = listOf("other://servers/3")).refused()
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.DisallowedScheme))
            first.stop().isClean shouldBe true
        }
    }

    test("refuses a handoff that is larger than a message may be before it sends it") {
        scoped { scope ->
            val plant = Plant()
            val first = plant.application(scope).running()
            val long = "--profile=" + "x".repeat(8_000)
            plant.application(scope, arguments = List(LONG_ARGUMENTS) { _ -> long }).refused()
            plant.failure() shouldBe HandoffFailure.Rejected.name
            first.stop().isClean shouldBe true
        }
    }

    test("fails closed when the lock cannot be taken or prepared") {
        scoped { scope ->
            val plant = Plant()
            plant.state.isLockRefused = true
            plant.application(scope).refused()
            plant.failure() shouldBe HandoffFailure.Unelectable.name
            plant.state.isLockRefused = false
            plant.state.isBroken = true
            plant.application(scope).refused()
        }
    }

    test("keeps running without forwarding and degrades its health when its server cannot be opened") {
        scoped { scope ->
            val plant = Plant()
            plant.courier.isBindRefused = true
            val first = plant.application(scope).running()
            first.instance.isForwarding shouldBe false
            first.host.health().status shouldBe HealthStatus.Degraded
            plant.logging.messages shouldContain
                "The local server of this instance cannot be opened, so later starts cannot hand over to it"
            first.stop().isClean shouldBe true
        }
    }

    test("keeps running without forwarding when its identity cannot be written") {
        scoped { scope ->
            val plant = Plant()
            plant.election = { _ -> Election { Seat.Held {} } }
            plant.state.isBroken = true
            val first = plant.application(scope).running()
            first.instance.isForwarding shouldBe false
            first.host.health().status shouldBe HealthStatus.Degraded
            first.stop().isClean shouldBe true
        }
    }

    test("starts as Autostart and leaves out what the application does not take") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val arguments = listOf(Limits.AUTOSTART_ARGUMENT, "--nope", "relative", "other://x", LINK, PROFILE)
            val first = plant.application(scope, leading, arguments = arguments).running()
            val launch = leading.awaitActivations(1).first()
            launch.source shouldBe ActivationSource.Autostart
            launch.links shouldBe listOf(LINK)
            launch.arguments shouldBe emptyList()
            leading.awaitEvent(InstanceEvent.Ignored(IGNORED))
            first.stop().isClean shouldBe true
        }
    }

    test("tells an autostart that hands over from a start of the user") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading).running()
            val marker = Limits.AUTOSTART_ARGUMENT
            val second = plant.application(scope, arguments = listOf(MINIMIZED, marker, LINK))
            second.concluded().reason shouldBe HANDOFF
            val forwarded = leading.awaitActivations(2).last()
            forwarded.source shouldBe ActivationSource.Autostart
            forwarded.arguments shouldBe listOf(MINIMIZED)
            forwarded.links shouldBe listOf(LINK)
            leading.awaitEvent(InstanceEvent.Forwarded(count = 2, outcome = ActivationResult.Delivered))
            plant.raw(scope).handed(forwardOf(arguments = listOf(MINIMIZED, marker))) shouldBe
                ForwardRejection.UnknownArgument
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }

    test("turns away foreign peers and keeps accepting after a failed accept") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading).running()
            val server = plant.courier.awaitServer()
            server.inject(Arrival.Foreign)
            server.inject(Arrival.Failed)
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.ForeignPeer))
            plant.application(scope, arguments = listOf(LINK)).concluded().reason shouldBe HANDOFF
            leading.awaitActivations(2)
            first.stop().isClean shouldBe true
        }
    }

    test("stays a secondary in the browser instead of ending or failing") {
        scoped { scope ->
            val plant = Plant()
            val first = plant.application(scope).running()
            plant.isConcluding = false
            val follower = plant.application(scope, arguments = listOf(LINK)).running()
            follower.instance.role shouldBe InstanceRole.Secondary
            follower.stop().isClean shouldBe true
            plant.courier.isDeaf = true
            val unreachable = plant.application(scope) { handoffTimeout = 1.seconds }.running()
            unreachable.instance.role shouldBe InstanceRole.Secondary
            plant.logging.messages shouldContain "This start handed over to the leading instance"
            unreachable.stop().isClean shouldBe true
            first.stop().isClean shouldBe true
        }
    }
})
