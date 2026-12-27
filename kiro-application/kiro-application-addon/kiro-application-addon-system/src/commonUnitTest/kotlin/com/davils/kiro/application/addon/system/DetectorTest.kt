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

package com.davils.kiro.application.addon.system

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.system.fixture.FakePlatform
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.eventually
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.internal.Signal
import com.davils.kiro.application.addon.system.internal.SignalSink
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

private const val FLOOD: Int = 20_000

private const val DRIFTS: Int = 10

private const val UNREPORTED: String = "The detector noticed a change the system claims to tell but did not"

private fun Duration.isNear(other: Duration): Boolean = (this - other).absoluteValue < 1.seconds

private val QUIET: SystemBuilder.() -> Unit = { detectorInterval = 1.minutes }

class DetectorTest : FunSpec({
    test("reports a jump of the clock the system did not tell and degrades the health when it claims to") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope)
            plant.clock.jump(10.seconds)
            val jumped = plant.awaitEvent { event -> event is SystemEvent.ClockJumped }
            jumped.source shouldBe EventSource.Detector
            jumped.shouldBeInstanceOf<SystemEvent.ClockJumped>().delta.isNear(10.seconds) shouldBe true
            eventually { UNREPORTED in plant.logging.messages }
            application.host.health().status shouldBe HealthStatus.Degraded
            application.stop()
        }
    }

    test("reports a large step forward as a sleep and keeps the health where the system does not claim it") {
        scoped { scope ->
            val plant = Plant(FakePlatform(capabilities = emptySet()))
            val application = plant.started(scope)
            plant.clock.jump(2.hours)
            val resumed = plant.awaitEvent { event -> event is SystemEvent.Resumed }
            resumed.source shouldBe EventSource.Detector
            resumed.shouldBeInstanceOf<SystemEvent.Resumed>().asleepFor?.isNear(2.hours) shouldBe true
            delay(600.milliseconds)
            application.host.health().status shouldBe HealthStatus.Up
            application.stop()
        }
    }

    test("hands out a jump once when the system tells it after the detector") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope)
            plant.clock.jump(-10.minutes)
            plant.awaitEvent { event -> event is SystemEvent.ClockJumped }
            plant.platform.sink().clockChanged()
            delay(600.milliseconds)
            plant.events.count { event -> event is SystemEvent.ClockJumped } shouldBe 1
            application.host.health().status shouldBe HealthStatus.Up
            application.stop()
        }
    }

    test("hands out a jump the system tells with its size and nothing for a small one") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            plant.clock.jump(1.seconds)
            sink.clockChanged()
            delay(200.milliseconds)
            plant.clock.jump(3.minutes)
            sink.clockChanged()
            val jumped = plant.awaitEvent { event -> event is SystemEvent.ClockJumped }
            jumped.source shouldBe EventSource.Os
            jumped.shouldBeInstanceOf<SystemEvent.ClockJumped>().delta.isNear(3.minutes) shouldBe true
            plant.events.size shouldBe 1
            application.stop()
        }
    }

    test("tells how long the system slept from the announcement and hands out a repeated wake once") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            val released = MutableStateFlow(false)
            sink.suspending(null) { released.value = true }
            plant.awaitEvent { event -> event is SystemEvent.Suspending }
            eventually { released.value }
            plant.clock.jump(1.hours)
            sink.resumed()
            sink.resumed()
            val resumed = plant.awaitEvent { event -> event is SystemEvent.Resumed }
            resumed.shouldBeInstanceOf<SystemEvent.Resumed>().asleepFor?.isNear(1.hours) shouldBe true
            delay(100.milliseconds)
            plant.events.count { event -> event is SystemEvent.Resumed } shouldBe 1
            application.stop()
        }
    }

    test("tells a wake without an announcement by the step of the clock or not at all") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            sink.resumed()
            val first = plant.awaitEvent { event -> event is SystemEvent.Resumed }
            first.shouldBeInstanceOf<SystemEvent.Resumed>().asleepFor shouldBe null
            delay(400.milliseconds)
            plant.clock.jump(20.minutes)
            sink.resumed()
            eventually { plant.events.count { event -> event is SystemEvent.Resumed } == 2 }
            val second = plant.events.last().shouldBeInstanceOf<SystemEvent.Resumed>()
            second.asleepFor?.isNear(20.minutes) shouldBe true
            application.stop()
        }
    }

    test("tells two sleeps with a short time awake between them") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            listOf(1.hours, 2.hours).forEachIndexed { index, sleep ->
                sink.suspending(null) {}
                eventually { plant.events.count { event -> event is SystemEvent.Suspending } == index + 1 }
                plant.clock.jump(sleep)
                sink.resumed()
                eventually { plant.events.count { event -> event is SystemEvent.Resumed } == index + 1 }
            }
            val slept = plant.events.filterIsInstance<SystemEvent.Resumed>().map(SystemEvent.Resumed::asleepFor)
            slept[0]?.isNear(1.hours) shouldBe true
            slept[1]?.isNear(2.hours) shouldBe true
            application.stop()
        }
    }

    test("tells a step of the clock that follows one the detector found") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink().shouldBeInstanceOf<SignalSink>()
            plant.clock.jump(10.seconds)
            sink.send(Signal.Tick)
            plant.awaitEvent { event -> event is SystemEvent.ClockJumped }
            plant.clock.jump(5.minutes)
            sink.clockChanged()
            val second = plant.awaitEvent { event ->
                event is SystemEvent.ClockJumped && event.source == EventSource.Os
            }
            second.shouldBeInstanceOf<SystemEvent.ClockJumped>().delta.isNear(5.minutes) shouldBe true
            application.stop()
        }
    }

    test("takes no slow drift of the clock for a jump and still tells one") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink().shouldBeInstanceOf<SignalSink>()
            repeat(DRIFTS) { index ->
                plant.clock.jump(1.seconds)
                sink.send(Signal.Tick)
                sink.locked(index % 2 == 0)
                eventually { plant.events.size == index + 1 }
            }
            plant.events.none { event -> event is SystemEvent.ClockJumped } shouldBe true
            plant.clock.jump(10.seconds)
            sink.send(Signal.Tick)
            val jumped = plant.awaitEvent { event -> event is SystemEvent.ClockJumped }
            jumped.shouldBeInstanceOf<SystemEvent.ClockJumped>().delta.isNear(10.seconds) shouldBe true
            application.stop()
        }
    }

    test("keeps the health when nobody wants the kind of event the system left out") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) {
                detectorInterval = 1.minutes
                ignore(SystemEventKind.Clock)
            }
            val sink = plant.platform.sink().shouldBeInstanceOf<SignalSink>()
            sink.send(Signal.Check(TimeSource.Monotonic.markNow(), isResume = false))
            sink.locked(true)
            plant.awaitEvent { event -> event is SystemEvent.ScreenLocked }
            application.host.health().status shouldBe HealthStatus.Up
            sink.send(Signal.Check(TimeSource.Monotonic.markNow(), isResume = true))
            eventually { UNREPORTED in plant.logging.messages }
            application.host.health().status shouldBe HealthStatus.Degraded
            application.stop()
        }
    }

    test("suppresses the wake of the system that follows the detector") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope)
            plant.clock.jump(3.hours)
            plant.awaitEvent { event -> event is SystemEvent.Resumed }
            plant.platform.sink().resumed()
            delay(600.milliseconds)
            plant.events.count { event -> event is SystemEvent.Resumed } shouldBe 1
            plant.logging.messages.contains(UNREPORTED) shouldBe false
            application.stop()
        }
    }

    test("logs what the system sent beyond what the addon could take") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, describe = QUIET)
            val sink = plant.platform.sink()
            repeat(FLOOD) { index -> sink.locked(index % 2 == 0) }
            sink.connectivity(Connectivity.Online, isMetered = null)
            val dropped = "The system sent more than the addon could take, so signals were left out"
            eventually { dropped in plant.logging.messages }
            plant.logging.messages shouldContain "The system changed"
            application.stop()
        }
    }
})
