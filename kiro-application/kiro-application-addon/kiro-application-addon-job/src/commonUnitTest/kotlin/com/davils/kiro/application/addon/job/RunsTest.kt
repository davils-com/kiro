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

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.job.fixture.JobsSettings
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.Work
import com.davils.kiro.application.addon.job.fixture.board
import com.davils.kiro.application.addon.job.fixture.expression
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.virtually
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kron.core.JobId
import com.davils.kron.core.JobOutcome
import com.davils.kron.core.job.Overlap
import com.davils.kron.core.trigger.EveryMode
import com.davils.kron.core.trigger.cron
import com.davils.kron.core.trigger.every
import com.davils.kron.core.trigger.once
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private val LATER: JobId = JobId("plant.later")

private val PACE: Duration = 10.minutes

private val LONG: Duration = 1.hours

private val LONGER: Duration = 2.hours

private val TIMEOUT: Duration = 5.seconds

private const val SKIPPED: String = "A run that waited was skipped"

private const val OVERRAN: String =
    "A run goes on after its timeout, so its action does not heed that it was cancelled"

private val Overlaps: List<Overlap> = listOf(Overlap.Skip, Overlap.Queue)

private fun definitionOf(work: Work, overlap: Overlap = Overlap.Skip, id: JobId = TICKS): JobDefinition =
    jobDefinition(id = id, trigger = every(PACE)) {
        isPersistent = false
        options {
            this.overlap = overlap
            timeout = LONG
        }
        action { work.run() }
    }

private fun contributing(definition: JobDefinition): Addon<*, *, Unit> = createAddon(id = "com.acme.contributing") {
    extend(JobDefinitions, definition)
    start {}
}

private suspend fun statusesOf(job: JobHandle, seen: MutableList<JobStatus>) {
    job.status.collect { status -> seen += status }
}

class RunsTest : FunSpec({
    test("a changed setting starts no run beside the one that still runs") {
        val every = expression("*/5 * * * *")
        val changes = listOf<JobsSettings.() -> Unit>(
            { change(TICKS, timeout = LONGER) },
            { change(TICKS, cron = every) },
        )
        Overlaps.forEach { overlap ->
            changes.forEach { change ->
                virtually { plant, scope ->
                    val work = Work()
                    val settings = JobsSettings()
                    val application = plant.started(scope = scope, more = { install(settings.addon()) }) {
                        job(definitionOf(work, overlap))
                    }
                    runCurrent()
                    settings.change()
                    advanceTimeBy(PACE * 2)
                    work.mostAtOnce shouldBe 1
                    work.started shouldBe 1
                    application.job(TICKS).status.value shouldBe JobStatus.Running
                    work.finish()
                    advanceTimeBy(PACE)
                    work.mostAtOnce shouldBe 1
                    (work.started > 1) shouldBe true
                    val status = application.job(TICKS).status.value
                    status.shouldBeInstanceOf<JobStatus.Waiting>()
                    application.stop().isClean shouldBe true
                }
            }
        }
    }

    test("a job that is cancelled and scheduled again waits for the run it left") {
        Overlaps.forEach { overlap ->
            virtually { plant, scope ->
                val work = Work()
                val application = plant.started(scope)
                val definition = definitionOf(work, overlap)
                application.board.schedule(definition) shouldBe JobResult.Done
                runCurrent()
                application.job(TICKS).cancel() shouldBe JobResult.Done
                application.board.schedule(definition) shouldBe JobResult.Done
                advanceTimeBy(PACE * 2)
                work.mostAtOnce shouldBe 1
                application.job(TICKS).status.value shouldBe JobStatus.Running
                application.job(TICKS).runNow() shouldBe JobResult.Done
                work.finish()
                runCurrent()
                (work.started > 1) shouldBe true
                work.mostAtOnce shouldBe 1
                application.stop().isClean shouldBe true
            }
        }
    }

    test("runs of a job may overlap across a change when its options say so") {
        virtually { plant, scope ->
            val work = Work()
            val application = plant.started(scope)
            val definition = definitionOf(work, Overlap.Concurrent)
            application.board.schedule(definition) shouldBe JobResult.Done
            runCurrent()
            application.job(TICKS).cancel() shouldBe JobResult.Done
            application.board.schedule(definition) shouldBe JobResult.Done
            runCurrent()
            work.mostAtOnce shouldBe 2
            work.finish()
            application.stop().isClean shouldBe true
        }
    }

    test("a contributed job ends with its addon, so loading it again starts one run") {
        virtually { plant, scope ->
            val work = Work()
            val application = plant.started(scope)
            val addon = contributing(definitionOf(work))
            application.host.load(addon).failureOrNull() shouldBe null
            runCurrent()
            application.host.unload(addon.id).failureOrNull() shouldBe null
            runCurrent()
            plant.recordsOf("A run was cut off before it ended", TICKS) shouldBe 1
            application.host.load(addon).failureOrNull() shouldBe null
            runCurrent()
            work.started shouldBe 2
            work.mostAtOnce shouldBe 1
            work.finish()
            application.stop().isClean shouldBe true
        }
    }

    test("a one-time job that is done does not run again after a change of its timeout") {
        virtually { plant, scope ->
            val work = Work()
            val settings = JobsSettings()
            val application = plant.started(scope = scope, more = { install(settings.addon()) }) {
                job(TICKS, once(after = PACE)) {
                    isPersistent = false
                    action { work.run() }
                }
            }
            work.finish()
            advanceTimeBy(PACE * 2)
            settings.change(TICKS, timeout = LONGER)
            advanceTimeBy(PACE * 2)
            work.started shouldBe 1
            application.job(TICKS).status.value shouldBe JobStatus.Completed
            application.stop().isClean shouldBe true
        }
    }

    test("a run that waits for its turn never starts once its job is disabled, paused or cancelled") {
        val changes = listOf<suspend JobHandle.(JobsSettings) -> Unit>(
            { settings -> settings.change(TICKS, isEnabled = false) },
            { pause() shouldBe JobResult.Done },
            { cancel() shouldBe JobResult.Done },
        )
        changes.forEach { change ->
            virtually { plant, scope ->
                val blocking = Work()
                val work = Work()
                val settings = JobsSettings()
                val application = plant.started(scope = scope, more = { install(settings.addon()) }) {
                    parallelism = 1
                    job(definitionOf(blocking, id = LATER))
                    job(definitionOf(work, Overlap.Queue))
                }
                advanceTimeBy(PACE * 2)
                work.started shouldBe 0
                application.job(TICKS).change(settings)
                runCurrent()
                blocking.finish()
                runCurrent()
                work.started shouldBe 0
                (plant.recordsOf(SKIPPED, TICKS) > 0) shouldBe true
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a run that runs while its job is disabled ends as it would") {
        virtually { plant, scope ->
            val work = Work()
            val settings = JobsSettings()
            val application = plant.started(scope = scope, more = { install(settings.addon()) }) {
                job(definitionOf(work))
            }
            runCurrent()
            settings.change(TICKS, isEnabled = false)
            runCurrent()
            application.job(TICKS).status.value shouldBe JobStatus.Disabled
            work.finish()
            runCurrent()
            val lastRun = application.job(TICKS).lastRun.value
            lastRun?.outcome shouldBe JobOutcome.Succeeded
            advanceTimeBy(PACE * 2)
            work.started shouldBe 1
            application.job(TICKS).status.value shouldBe JobStatus.Disabled
            application.stop().isClean shouldBe true
        }
    }

    test("a setting that is not valid is told and leaves the job out until it is repaired") {
        virtually { plant, scope ->
            val work = Work()
            val settings = JobsSettings()
            work.finish()
            val application = plant.started(scope = scope, more = { install(settings.addon()) }) {
                job(definitionOf(work))
            }
            runCurrent()
            settings.change(TICKS, timeout = Duration.ZERO)
            advanceTimeBy(PACE * 2)
            work.started shouldBe 1
            application.job(TICKS).status.value shouldBe JobStatus.Pending
            application.host.health().status shouldBe HealthStatus.Degraded
            settings.change(TICKS, timeout = LONGER)
            advanceTimeBy(PACE)
            (work.started > 1) shouldBe true
            application.host.health().status shouldBe HealthStatus.Up
            application.stop().isClean shouldBe true
        }
    }

    test("a paused job runs when it is asked to and its status says so") {
        virtually { plant, scope ->
            val work = Work()
            val application = plant.started(scope) {
                job(TICKS, every(PACE, initialDelay = PACE)) {
                    isPersistent = false
                    action { work.run() }
                }
            }
            application.job(TICKS).pause() shouldBe JobResult.Done
            advanceTimeBy(PACE * 2)
            work.started shouldBe 0
            application.job(TICKS).runNow() shouldBe JobResult.Done
            runCurrent()
            application.job(TICKS).status.value shouldBe JobStatus.Running
            work.started shouldBe 1
            work.finish()
            runCurrent()
            application.job(TICKS).status.value shouldBe JobStatus.Paused
            application.stop().isClean shouldBe true
        }
    }

    test("the status is Running while a run runs and its next state afterwards") {
        val modes = EveryMode.entries.map { mode -> every(PACE, initialDelay = PACE, mode = mode) }
        modes.forEach { trigger ->
            listOf(true, false).forEach { isKept ->
                virtually { plant, scope ->
                    val seen = mutableListOf<JobStatus>()
                    val application = plant.started(scope) {
                        job(TICKS, trigger) {
                            isPersistent = isKept
                            action { delay(TIMEOUT) }
                        }
                    }
                    val _ = scope.launch { statusesOf(application.job(TICKS), seen) }
                    advanceTimeBy(PACE + 1.seconds)
                    application.job(TICKS).status.value shouldBe JobStatus.Running
                    advanceTimeBy(TIMEOUT)
                    seen.count { status -> status == JobStatus.Running } shouldBe 1
                    val next = seen.last().shouldBeInstanceOf<JobStatus.Waiting>().next
                    (next > checkNotNull(plant.time).now()) shouldBe true
                    application.stop().isClean shouldBe true
                }
            }
        }
    }

    test("a one-time job is Running and then Completed, and refuses another run while its last one runs") {
        virtually { plant, scope ->
            val work = Work()
            val application = plant.started(scope) {
                job(TICKS, once(after = PACE)) {
                    isPersistent = false
                    action { work.run() }
                }
            }
            val job = application.job(TICKS)
            advanceTimeBy(PACE + 1.seconds)
            job.status.value shouldBe JobStatus.Running
            job.runNow() shouldBe JobResult.Refused(JobRefusal.Completed)
            work.finish()
            runCurrent()
            job.status.value shouldBe JobStatus.Completed
            work.started shouldBe 1
            application.stop().isClean shouldBe true
        }
    }

    test("a run that goes on after its timeout is told, degrades the health and ends as timed out") {
        virtually { plant, scope ->
            val work = Work()
            val application = plant.started(scope) {
                job(TICKS, every(LONG)) {
                    isPersistent = false
                    options { timeout = TIMEOUT }
                    action { withContext(NonCancellable) { work.run() } }
                }
            }
            advanceTimeBy(TIMEOUT * 2)
            application.host.health().status shouldBe HealthStatus.Degraded
            plant.recordsOf(OVERRAN, TICKS) shouldBe 1
            work.finish()
            runCurrent()
            val lastRun = application.job(TICKS).lastRun.value
            lastRun?.outcome shouldBe JobOutcome.TimedOut
            application.host.health().status shouldBe HealthStatus.Up
            application.stop().isClean shouldBe true
            plant.failures.reports.size shouldBe 1
        }
    }
})
