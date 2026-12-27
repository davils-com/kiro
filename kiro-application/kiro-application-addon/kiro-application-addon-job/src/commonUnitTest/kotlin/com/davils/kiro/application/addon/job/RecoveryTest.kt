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

package com.davils.kiro.application.addon.job

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.job.fixture.BACKUP
import com.davils.kiro.application.addon.job.fixture.Plant
import com.davils.kiro.application.addon.job.fixture.VirtualTime
import com.davils.kiro.application.addon.job.fixture.Work
import com.davils.kiro.application.addon.job.fixture.expression
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.virtually
import com.davils.kron.core.job.Misfire
import com.davils.kron.core.trigger.EveryMode
import com.davils.kron.core.trigger.Trigger
import com.davils.kron.core.trigger.cron
import com.davils.kron.core.trigger.every
import com.davils.kron.core.trigger.once
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private val PACE: Duration = 1.hours

private val AHEAD: Duration = 400.days

private const val CUT_OFF: String = "The last run of a persistent job was cut off"

private const val IN_FUTURE: String =
    "The last run of a job lies in the future, so the clock was wrong and the job may wait until then"

private val FIVE: LocalTime = LocalTime(hour = 5, minute = 0)

private val East: TimeZone = UtcOffset(hours = 2).asTimeZone()

private val Triggers: List<Trigger> = listOf(
    once(at = VirtualTime.START + 1.minutes),
    once(after = 1.minutes),
    every(PACE, initialDelay = 1.minutes),
    every(PACE, initialDelay = 1.minutes, mode = EveryMode.FixedDelay),
    cron(expression("1 * * * *")),
)

private fun JobsBuilder.persistent(trigger: Trigger, work: Work, misfire: Misfire = Misfire.RunOnce) {
    zone = TimeZone.UTC
    job(BACKUP, trigger) {
        options { this.misfire = misfire }
        action { work.run() }
    }
}

private fun childOf(scope: CoroutineScope): CoroutineScope =
    CoroutineScope(scope.coroutineContext + SupervisorJob(scope.coroutineContext[Job]))

private suspend fun killed(time: TestScope, plant: Plant, scope: CoroutineScope, describe: JobsBuilder.() -> Unit) {
    val process = childOf(scope)
    val _ = plant.started(scope = process, describe = describe)
    time.advanceTimeBy(2.minutes)
    process.cancel()
    time.runCurrent()
    plant.state.releaseLocks()
}

class RecoveryTest : FunSpec({
    test("a persistent job keeps its pace once a clock that was ahead is set right") {
        virtually { plant, scope ->
            val time = checkNotNull(plant.time)
            val work = Work()
            work.finish()
            time.offset = AHEAD
            val first = plant.started(scope) { persistent(every(PACE), work) }
            runCurrent()
            first.stop().isClean shouldBe true
            time.offset = Duration.ZERO
            work.started shouldBe 1
            val second = plant.started(scope) { persistent(every(PACE), work) }
            runCurrent()
            second.host.health().status shouldBe HealthStatus.Degraded
            plant.recordsOf(IN_FUTURE, BACKUP) shouldBe 1
            advanceTimeBy(PACE + 1.minutes)
            work.started shouldBe 2
            second.host.health().status shouldBe HealthStatus.Up
            second.stop().isClean shouldBe true
        }
    }

    test("a changed zone applies from the first time after the start") {
        virtually { plant, scope ->
            val trigger = cron(expression("0 5 * * *"))
            val first = plant.started(scope) { persistent(trigger, Work()) }
            runCurrent()
            first.stop().isClean shouldBe true
            val second = plant.started(scope) {
                persistent(trigger, Work())
                zone = East
            }
            runCurrent()
            val status = second.job(BACKUP).status.value
            val waiting = status.shouldBeInstanceOf<JobStatus.Waiting>()
            waiting.next.toLocalDateTime(East).time shouldBe FIVE
            second.stop().isClean shouldBe true
        }
    }

    test("a run that was cut off runs once more, whatever its trigger is") {
        Triggers.forEach { trigger ->
            virtually { plant, scope ->
                killed(time = this, plant = plant, scope = scope) { persistent(trigger, Work()) }
                val work = Work()
                val application = plant.started(scope) { persistent(trigger, work) }
                runCurrent()
                application.job(BACKUP).status.value shouldBe JobStatus.Running
                work.finish()
                advanceTimeBy(PACE / 2)
                work.started shouldBe 1
                plant.recordsOf(CUT_OFF, BACKUP) shouldBe 1
                application.stop().isClean shouldBe true
                val third = plant.started(scope) { persistent(trigger, work) }
                runCurrent()
                work.started shouldBe 1
                plant.recordsOf(CUT_OFF, BACKUP) shouldBe 1
                third.stop().isClean shouldBe true
            }
        }
    }

    test("a run that was cut off is left out when the misfire policy says so") {
        Triggers.forEach { trigger ->
            virtually { plant, scope ->
                killed(time = this, plant = plant, scope = scope) { persistent(trigger, Work(), Misfire.Skip) }
                val work = Work()
                val application = plant.started(scope) { persistent(trigger, work, Misfire.Skip) }
                advanceTimeBy(PACE / 2)
                work.started shouldBe 0
                plant.recordsOf(CUT_OFF, BACKUP) shouldBe 1
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a run that is cut off twice is not tried a third time") {
        Triggers.forEach { trigger ->
            virtually { plant, scope ->
                repeat(2) { killed(time = this, plant = plant, scope = scope) { persistent(trigger, Work()) } }
                val work = Work()
                val application = plant.started(scope) { persistent(trigger, work) }
                advanceTimeBy(PACE / 2)
                work.started shouldBe 0
                plant.recordsOf(CUT_OFF, BACKUP) shouldBe 2
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a job runs although its record and its mark cannot be written, which the health tells") {
        virtually { plant, scope ->
            val work = Work()
            work.finish()
            val application = plant.started(scope) { persistent(every(PACE, initialDelay = PACE), work) }
            plant.state.isBroken = true
            advanceTimeBy(PACE + 1.minutes)
            work.started shouldBe 1
            application.host.health().status shouldBe HealthStatus.Degraded
            plant.state.isBroken = false
            advanceTimeBy(PACE)
            work.started shouldBe 2
            application.host.health().status shouldBe HealthStatus.Up
            application.stop().isClean shouldBe true
        }
    }

    test("a run that outlasts the shutdown is told and runs once more after the next start") {
        virtually { plant, scope ->
            val first = plant.started(scope) {
                drainTimeout = 2.seconds
                persistent(once(after = 1.minutes), Work())
            }
            advanceTimeBy(2.minutes)
            first.stop().isClean shouldBe true
            plant.recordsOf("A run was cut off before it ended", BACKUP) shouldBe 1
            val work = Work()
            val second = plant.started(scope) { persistent(once(after = 1.minutes), work) }
            runCurrent()
            work.started shouldBe 1
            work.finish()
            second.stop().isClean shouldBe true
        }
    }

    test("a run that ends with the lock runs once more in the instance that takes it") {
        virtually { plant, scope ->
            val work = Work()
            val application = plant.started(scope) {
                standbyPoll = 1.seconds
                persistent(once(after = 1.minutes), work)
            }
            advanceTimeBy(2.minutes)
            plant.state.revokeLocks()
            advanceTimeBy(1.seconds)
            runCurrent()
            plant.recordsOf("A run was cut off before it ended", BACKUP) shouldBe 1
            advanceTimeBy(5.seconds)
            work.started shouldBe 2
            work.mostAtOnce shouldBe 1
            work.finish()
            runCurrent()
            application.job(BACKUP).status.value shouldBe JobStatus.Completed
            application.stop().isClean shouldBe true
        }
    }
})
