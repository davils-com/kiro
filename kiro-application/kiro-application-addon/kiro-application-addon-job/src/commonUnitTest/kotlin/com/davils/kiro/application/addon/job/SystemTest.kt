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

package com.davils.kiro.application.addon.job

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.job.fixture.FakeSystem
import com.davils.kiro.application.addon.job.fixture.Plant
import com.davils.kiro.application.addon.job.fixture.WAIT
import com.davils.kiro.application.addon.job.fixture.awaitRun
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.scoped
import com.davils.kiro.application.addon.job.internal.disruptionOf
import com.davils.kiro.application.addon.system.EventSource
import com.davils.kiro.application.addon.system.InhibitRefusal
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemEvent
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kron.core.ClockDisruption
import com.davils.kron.core.JobId
import com.davils.kron.core.JobOutcome
import com.davils.kron.core.trigger.every
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.TimeZone
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private const val RECONCILED: String = "The clock of the system changed, so the jobs were reconciled"

private const val AWAKE: String = "A job runs without keeping the system awake"

private val AT: Instant = Instant.fromEpochSeconds(1_000)

private val AWAKE_JOB: JobId = JobId("plant.awake")

private fun Plant.disruptions(): List<String> = logging.logger.records
    .filter { record -> record.message == RECONCILED }
    .map { record -> "${record.fields["disruption"]}".removeSurrounding("\"") }

private fun Plant.refusals(): List<String> = logging.logger.records
    .filter { record -> record.message == AWAKE }
    .map { record -> "${record.fields["refusal"]}".removeSurrounding("\"") }

private fun JobsBuilder.awake() {
    job(AWAKE_JOB, every(1.hours)) {
        isPersistent = false
        keepsAwake = true
        action { delay(10.milliseconds) }
    }
}

private suspend fun waitFor(check: () -> Boolean) {
    withTimeout(WAIT) { while (!check()) delay(10.milliseconds) }
}

class SystemTest : FunSpec({
    test("reconciles the schedulers after a sleep, a jump of the clock and a new zone of the system") {
        scoped { scope ->
            val plant = Plant()
            val system = FakeSystem()
            val application = plant.started(scope, more = { install(system.addon()) })
            system.emit(SystemEvent.Resumed(EventSource.Os, AT, 1.hours))
            system.emit(SystemEvent.ClockJumped(EventSource.Detector, AT, 5.minutes))
            system.emit(SystemEvent.ScreenLocked(EventSource.Os, AT))
            system.emit(SystemEvent.TimeZoneChanged(EventSource.Os, AT, TimeZone.UTC))
            val expected = listOf("Resumed", "Jumped", "ZoneChanged")
            waitFor { plant.disruptions().size == expected.size }
            plant.disruptions() shouldBe expected
            application.stop().isClean shouldBe true
        }
    }

    test("hears a system that was started anew") {
        scoped { scope ->
            val plant = Plant()
            val [first, second] = List(2) { FakeSystem() }
            val application = plant.started(scope, more = { install(first.addon()) })
            application.host.unload(AddonId("com.davils.kiro.system")).failureOrNull() shouldBe null
            application.host.load(second.addon()).failureOrNull() shouldBe null
            second.emit(SystemEvent.Resumed(EventSource.Os, AT, 1.hours))
            waitFor { plant.disruptions().isNotEmpty() }
            plant.disruptions() shouldBe listOf("Resumed")
            application.stop()
        }
    }

    test("keeps a zone the application names when the zone of the system changes") {
        scoped { scope ->
            val plant = Plant()
            val system = FakeSystem()
            val application = plant.started(scope, more = { install(system.addon()) }) { zone = TimeZone.UTC }
            system.emit(SystemEvent.TimeZoneChanged(EventSource.Os, AT, TimeZone.UTC))
            system.emit(SystemEvent.ClockJumped(EventSource.Os, AT, 5.seconds))
            waitFor { plant.disruptions().isNotEmpty() }
            plant.disruptions() shouldBe listOf("Jumped")
            application.stop()
        }
    }

    test("turns only sleeps, jumps and followed zones into disruptions") {
        disruptionOf(SystemEvent.Resumed(EventSource.Os, AT, null), isZoneFollowed = false) shouldBe
            ClockDisruption.Resumed(null)
        disruptionOf(SystemEvent.Resumed(EventSource.Os, AT, -1.hours), isZoneFollowed = false) shouldBe
            ClockDisruption.Resumed(null)
        disruptionOf(SystemEvent.ClockJumped(EventSource.Os, AT, -1.hours), isZoneFollowed = false) shouldBe
            ClockDisruption.Jumped(-1.hours)
        disruptionOf(SystemEvent.TimeZoneChanged(EventSource.Os, AT, TimeZone.UTC), isZoneFollowed = true) shouldBe
            ClockDisruption.ZoneChanged(TimeZone.UTC)
        disruptionOf(SystemEvent.TimeZoneChanged(EventSource.Os, AT, TimeZone.UTC), isZoneFollowed = false) shouldBe
            null
        disruptionOf(SystemEvent.ShutdownPending(EventSource.Os, AT), isZoneFollowed = true) shouldBe null
    }

    test("keeps the system awake while a job that asks for it runs") {
        scoped { scope ->
            val plant = Plant()
            val system = FakeSystem()
            val application = plant.started(scope, more = { install(system.addon()) }) { awake() }
            val job = application.job(AWAKE_JOB)
            job.runNow() shouldBe JobResult.Done
            job.awaitRun().outcome shouldBe JobOutcome.Succeeded
            val hold = system.holds.single()
            hold.kind shouldBe Inhibition.Sleep
            hold.reason.code shouldBe "kiro.jobs.run"
            hold.holder shouldBe Jobs.id
            hold.timeout shouldBe Limits.DEFAULT_TIMEOUT
            hold.isHeld shouldBe false
            plant.refusals() shouldBe emptyList()
            application.stop()
        }
    }

    test("runs a job that asks to keep the system awake when that is refused or there is no system addon") {
        scoped { scope ->
            val plant = Plant()
            val refusing = FakeSystem(refusal = InhibitRefusal.Policy)
            val application = plant.started(scope, more = { install(refusing.addon()) }) { awake() }
            application.job(AWAKE_JOB).runNow() shouldBe JobResult.Done
            application.job(AWAKE_JOB).awaitRun().outcome shouldBe JobOutcome.Succeeded
            plant.refusals() shouldBe listOf("Policy")
            application.stop()
            val alone = Plant()
            val single = alone.started(scope) { awake() }
            single.job(AWAKE_JOB).runNow() shouldBe JobResult.Done
            single.job(AWAKE_JOB).awaitRun().outcome shouldBe JobOutcome.Succeeded
            alone.refusals() shouldBe listOf("Unsupported")
            single.stop()
        }
    }
})
