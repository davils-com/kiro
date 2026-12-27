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

import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.job.fixture.BACKUP
import com.davils.kiro.application.addon.job.fixture.Counter
import com.davils.kiro.application.addon.job.fixture.POLL
import com.davils.kiro.application.addon.job.fixture.Plant
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.WAIT
import com.davils.kiro.application.addon.job.fixture.awaitHealth
import com.davils.kiro.application.addon.job.fixture.awaitRun
import com.davils.kiro.application.addon.job.fixture.awaitStatus
import com.davils.kiro.application.addon.job.fixture.board
import com.davils.kiro.application.addon.job.fixture.counting
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.scoped
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kron.core.JobId
import com.davils.kron.core.JobOutcome
import com.davils.kron.core.trigger.every
import com.davils.kron.core.trigger.once
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val FAILING: JobId = JobId("plant.failing")

private val SLOW: JobId = JobId("plant.slow")

private val CONTRIBUTED: JobId = JobId("acme.contributed")

private const val BROKEN_TEXT: String = "broken-action-text"

private const val OVERSIZED: Int = 20_000

private const val RECORD: String = "state://jobs/plant.backup.yaml"

private const val UNKEPT: String =
    "The record of a job cannot be kept, so it may not continue its schedule after a restart"

private const val UNKNOWN: String =
    "The record of a job cannot be read, so the times it missed are not known and it starts as a new job"

private fun Plant.lastRefusal(): String {
    val refused = logging.logger.records.filter { record -> record.message == "A job was refused" }
    val field = refused.last().fields["refusal"]
    return field?.toString().orEmpty()
}

private fun JobsBuilder.waiting(id: JobId) {
    job(id, every(1.hours)) {
        isPersistent = false
        action { awaitCancellation() }
    }
}

class JobsTest : FunSpec({
    context("a job of the application") {
        test("runs on its interval, shows its runs and logs the start") {
            scoped { scope ->
                val plant = Plant()
                val counter = Counter()
                val application = plant.started(scope) { job(counting(counter)) }
                val job = application.job(TICKS)
                counter.awaitAtLeast(2)
                job.awaitRun().outcome shouldBe JobOutcome.Succeeded
                job.origin shouldBe Jobs.id
                val jobs = application.board.jobs.value
                jobs.map { handle -> handle.id } shouldBe listOf(TICKS)
                application.host.health().status shouldBe HealthStatus.Up
                plant.logging.messages shouldContain "The jobs were scheduled"
                application.stop().isClean shouldBe true
            }
        }

        test("ends a run that takes too long as timed out") {
            scoped { scope ->
                val application = Plant().started(scope) {
                    defaultTimeout = 1.seconds
                    waiting(SLOW)
                }
                val slow = application.job(SLOW)
                slow.runNow() shouldBe JobResult.Done
                slow.awaitRun().outcome shouldBe JobOutcome.TimedOut
                application.stop().isClean shouldBe true
            }
        }

        test("reports a failed run to the failure handler without its message") {
            scoped { scope ->
                val plant = Plant()
                val application = plant.started(scope) {
                    job(FAILING, every(1.hours)) {
                        isPersistent = false
                        action { error(BROKEN_TEXT) }
                    }
                }
                val failing = application.job(FAILING)
                failing.runNow() shouldBe JobResult.Done
                failing.awaitRun().outcome shouldBe JobOutcome.Failed
                withTimeout(WAIT) { plant.failures.awaitCount(1) }
                plant.logging.messages.forEach { message -> message shouldNotContain BROKEN_TEXT }
                application.stop().isClean shouldBe true
            }
        }

        test("refuses the start for a run without bound and for persistence in its options") {
            scoped { scope ->
                val plant = Plant()
                val unbounded = plant.refused(scope) {
                    job(TICKS, every(1.seconds)) {
                        options { timeout = Duration.INFINITE }
                        action {}
                    }
                }
                unbounded.shouldNotBeNull()
                plant.lastRefusal() shouldContain "UnboundedTimeout"
                val mixed = plant.refused(scope) {
                    job(TICKS, every(1.seconds)) {
                        options { isPersistent = false }
                        action {}
                    }
                }
                mixed.shouldNotBeNull()
                plant.lastRefusal() shouldContain "PersistenceInOptions"
                val failed = plant.refused(scope) {
                    job(TICKS, every(1.seconds)) {
                        options { error("broken options") }
                        action {}
                    }
                }
                failed.shouldNotBeNull()
                plant.lastRefusal() shouldContain "FailedOptions"
                val invalid = plant.refused(scope) {
                    job(TICKS, every(1.seconds)) {
                        options { jitter = (-1).seconds }
                        action {}
                    }
                }
                invalid.shouldNotBeNull()
                plant.lastRefusal() shouldContain "Invalid"
            }
        }

        test("is paused, resumed, run now and cancelled through its handle") {
            scoped { scope ->
                val counter = Counter()
                val application = Plant().started(scope) { job(counting(counter, interval = 1.hours)) }
                val job = application.job(TICKS)
                job.awaitStatus { status -> status is JobStatus.Waiting }
                job.pause() shouldBe JobResult.Done
                job.awaitStatus { status -> status == JobStatus.Paused }
                job.runNow() shouldBe JobResult.Done
                counter.awaitAtLeast(1)
                job.resume() shouldBe JobResult.Done
                job.awaitStatus { status -> status is JobStatus.Waiting }
                job.cancel() shouldBe JobResult.Done
                application.board[TICKS] shouldBe null
                job.cancel() shouldBe JobResult.Refused(JobRefusal.Unknown)
                job.toString() shouldContain TICKS.value
                application.stop().isClean shouldBe true
                job.pause() shouldBe JobResult.Refused(JobRefusal.Closed)
            }
        }

        test("completes a one-time job and refuses to run it again") {
            scoped { scope ->
                val counter = Counter()
                val application = Plant().started(scope) {
                    job(TICKS, once(after = 10.milliseconds)) {
                        isPersistent = false
                        action { counter.increment() }
                    }
                }
                val job = application.job(TICKS)
                job.awaitStatus { status -> status == JobStatus.Completed }
                counter.value shouldBe 1
                job.runNow() shouldBe JobResult.Refused(JobRefusal.Completed)
                application.stop().isClean shouldBe true
            }
        }
    }

    context("the board") {
        test("schedules jobs while the application runs and refuses duplicates and more than maxJobs") {
            scoped { scope ->
                val counter = Counter()
                val application = Plant().started(scope) { maxJobs = 2 }
                val board = application.board
                board.schedule(counting(counter)) shouldBe JobResult.Done
                board.schedule(counting(counter)) shouldBe JobResult.Refused(JobRefusal.Duplicate)
                board.schedule(counting(counter, id = BACKUP)) shouldBe JobResult.Done
                board.schedule(counting(counter, id = FAILING)) shouldBe JobResult.Refused(JobRefusal.Full)
                counter.awaitAtLeast(2)
                board.exclusivity.value shouldBe true
                board.toString() shouldContain "jobs=2"
                application.stop().isClean shouldBe true
                board.schedule(counting(counter, id = SLOW)) shouldBe JobResult.Refused(JobRefusal.Closed)
            }
        }

        test("takes the jobs of other addons and cancels them when their addon is unloaded") {
            scoped { scope ->
                val counter = Counter()
                val contributing = createAddon(id = "com.acme.contributing") {
                    extend(JobDefinitions, counting(counter, id = CONTRIBUTED))
                    start { Unit }
                }
                val clashing = createAddon(id = "com.acme.clashing") {
                    extend(JobDefinitions, counting(counter))
                    start { Unit }
                }
                val application = Plant().started(scope) { job(counting(Counter())) }
                val board = application.board
                application.host.load(contributing).failureOrNull() shouldBe null
                withTimeout(WAIT) { board.jobs.first { jobs -> jobs.size == 2 } }
                application.job(CONTRIBUTED).origin shouldBe contributing.id
                counter.awaitAtLeast(1)
                application.host.load(clashing).failureOrNull() shouldBe null
                application.awaitHealth(HealthStatus.Degraded)
                application.host.unload(clashing.id).failureOrNull() shouldBe null
                application.host.unload(contributing.id).failureOrNull() shouldBe null
                withTimeout(WAIT) { board.jobs.first { jobs -> jobs.size == 1 } }
                application.awaitHealth(HealthStatus.Up)
                application.stop().isClean shouldBe true
            }
        }
    }

    context("the stop") {
        test("waits for a run that runs and cancels one that outlasts the drain") {
            scoped { scope ->
                val ended = CompletableDeferred<Unit>()
                val started = CompletableDeferred<Unit>()
                val application = Plant().started(scope) {
                    drainTimeout = 1.seconds
                    job(SLOW, every(1.hours)) {
                        isPersistent = false
                        action {
                            started.complete(Unit)
                            delay(200.milliseconds)
                            ended.complete(Unit)
                        }
                    }
                    waiting(FAILING)
                }
                application.job(FAILING).runNow() shouldBe JobResult.Done
                application.job(SLOW).runNow() shouldBe JobResult.Done
                withTimeout(WAIT) { started.await() }
                application.stop().isClean shouldBe true
                ended.isCompleted shouldBe true
                application.host.health().status shouldNotBe HealthStatus.Up
            }
        }
    }

    context("a persistent job") {
        test("keeps its record below state://jobs and continues its schedule after a restart") {
            scoped { scope ->
                val plant = Plant()
                val described: JobsBuilder.() -> Unit = {
                    job(BACKUP, every(1.hours, initialDelay = 1.hours)) { action {} }
                }
                val first = plant.started(scope = scope, describe = described)
                val waiting = first.job(BACKUP).awaitStatus { status -> status is JobStatus.Waiting }
                withTimeout(WAIT) {
                    while (plant.read(scope = scope, path = RECORD) == null) delay(POLL)
                }
                first.stop().isClean shouldBe true
                val second = plant.started(scope = scope, describe = described)
                val continued = second.job(BACKUP).awaitStatus { status -> status is JobStatus.Waiting }
                continued shouldBe waiting
                second.stop().isClean shouldBe true
            }
        }

        test("degrades the health while its record cannot be kept and recovers once it can") {
            scoped { scope ->
                val plant = Plant()
                val application = plant.started(scope) {
                    job(BACKUP, every(100.milliseconds)) { action {} }
                }
                plant.state.isMoveBroken = true
                application.awaitHealth(HealthStatus.Degraded)
                plant.logging.messages shouldContain UNKEPT
                plant.state.isMoveBroken = false
                application.awaitHealth(HealthStatus.Up)
                plant.logging.messages shouldContain "The record of a job is kept again"
                application.stop().isClean shouldBe true
            }
        }

        test("treats a record that is too large as absent and writes a new one") {
            scoped { scope ->
                val plant = Plant()
                plant.write(scope = scope, path = RECORD, text = "x".repeat(OVERSIZED))
                val application = plant.started(scope) {
                    job(BACKUP, every(1.hours)) { action {} }
                }
                application.job(BACKUP).awaitStatus { status -> status is JobStatus.Waiting }
                plant.recordsOf(UNKNOWN, BACKUP) shouldBe 1
                application.awaitHealth(HealthStatus.Up)
                plant.read(scope = scope, path = RECORD).orEmpty().length shouldNotBe OVERSIZED
                application.stop().isClean shouldBe true
            }
        }
    }

    test("shows ids and states, never an action, in its values") {
        val refused = JobsEvent.Refused(TICKS, JobRefusal.Full)
        JobResult.Refused(JobRefusal.Disabled).toString() shouldBe "Refused(Disabled)"
        JobsEvent.Disabled(TICKS).toString() shouldBe "Disabled(${TICKS.value})"
        refused shouldBe JobsEvent.Refused(TICKS, JobRefusal.Full)
        refused.hashCode() shouldBe JobsEvent.Refused(TICKS, JobRefusal.Full).hashCode()
        JobStatus.Pending.toString() shouldBe "Pending"
        JobStatus.Standby.shouldBeInstanceOf<JobStatus>()
    }
})
