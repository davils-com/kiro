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
import com.davils.kiro.application.addon.job.fixture.Counter
import com.davils.kiro.application.addon.job.fixture.Plant
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.WAIT
import com.davils.kiro.application.addon.job.fixture.awaitHealth
import com.davils.kiro.application.addon.job.fixture.awaitStatus
import com.davils.kiro.application.addon.job.fixture.board
import com.davils.kiro.application.addon.job.fixture.counting
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.scoped
import com.davils.kiro.application.addon.job.fixture.virtually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

private const val LOCK: String = "state://jobs/jobs.lock"

private fun JobsBuilder.both(persistent: Counter, volatile: Counter) {
    standbyPoll = 1.seconds
    job(counting(persistent, id = BACKUP, isPersistent = true))
    job(counting(volatile, id = TICKS))
}

private fun isScheduled(status: JobStatus): Boolean = status is JobStatus.Waiting || status == JobStatus.Running

class ExclusivityTest : FunSpec({
    test("runs the persistent jobs in one instance, keeps the other in standby and lets it take over") {
        scoped { scope ->
            val plant = Plant()
            val leading = Counter()
            val following = Counter()
            val first = plant.started(scope) { both(persistent = leading, volatile = Counter()) }
            val volatile = Counter()
            val second = plant.started(scope) { both(persistent = following, volatile = volatile) }
            first.board.exclusivity.value shouldBe true
            second.board.exclusivity.value shouldBe false
            leading.awaitAtLeast(2)
            volatile.awaitAtLeast(2)
            val waiting = second.job(BACKUP)
            waiting.status.value shouldBe JobStatus.Standby
            waiting.runNow() shouldBe JobResult.Refused(JobRefusal.Standby)
            waiting.pause() shouldBe JobResult.Done
            waiting.resume() shouldBe JobResult.Done
            following.value shouldBe 0
            second.host.health().status shouldBe HealthStatus.Up
            plant.logging.messages shouldContain "Another instance runs the persistent jobs, this one waits in standby"
            first.stop().isClean shouldBe true
            withTimeout(WAIT) { second.board.exclusivity.first { isHeld -> isHeld } }
            waiting.awaitStatus(::isScheduled)
            following.awaitAtLeast(1)
            second.stop().isClean shouldBe true
        }
    }

    test("stops the persistent jobs at once when the lock is lost and takes it again") {
        scoped { scope ->
            val plant = Plant()
            val persistent = Counter()
            val application = plant.started(scope) { both(persistent = persistent, volatile = Counter()) }
            val job = application.job(BACKUP)
            persistent.awaitAtLeast(1)
            plant.state.revokeLocks()
            withTimeout(WAIT) { application.board.exclusivity.first { isHeld -> !isHeld } }
            plant.logging.messages shouldContain "The lock of the persistent jobs was lost, so they stopped here"
            withTimeout(WAIT) { application.board.exclusivity.first { isHeld -> isHeld } }
            job.awaitStatus(::isScheduled)
            application.stop().isClean shouldBe true
        }
    }

    test("gives the lock up when its file is deleted or replaced and takes it again") {
        listOf(false, true).forEach { isReplaced ->
            virtually { plant, scope ->
                val application = plant.started(scope) {
                    both(persistent = Counter(), volatile = Counter())
                }
                val changes = mutableListOf<Boolean>()
                val _ = scope.launch { application.board.exclusivity.collect { isHeld -> changes += isHeld } }
                advanceTimeBy(3.seconds)
                changes shouldBe listOf(true)
                plant.delete(scope = scope, path = LOCK)
                if (isReplaced) plant.write(scope = scope, path = LOCK, text = "")
                advanceTimeBy(3.seconds)
                changes shouldBe listOf(true, false, true)
                application.stop().isClean shouldBe true
            }
        }
    }

    test("gives the lock back when the start is cancelled as it gets it") {
        virtually { plant, scope ->
            val application = plant.application(scope) { both(persistent = Counter(), volatile = Counter()) }
            val starting = scope.launch { val _ = application.start() }
            plant.state.onLock = { starting.cancel() }
            starting.join()
            starting.isCancelled shouldBe true
            runCurrent()
            plant.state.isLocked shouldBe false
            val _ = application.stop()
        }
    }

    test("degrades the health while the lock cannot be taken and keeps the persistent jobs from running") {
        scoped { scope ->
            val plant = Plant()
            plant.state.isLockRefused = true
            val persistent = Counter()
            val application = plant.started(scope) { both(persistent = persistent, volatile = Counter()) }
            application.board.exclusivity.value shouldBe false
            application.job(BACKUP).status.value shouldBe JobStatus.Standby
            application.host.health().status shouldBe HealthStatus.Degraded
            plant.logging.messages shouldContain
                "The lock of the persistent jobs cannot be taken, so they do not run here"
            plant.state.isLockRefused = false
            withTimeout(WAIT) { application.board.exclusivity.first { isHeld -> isHeld } }
            persistent.awaitAtLeast(1)
            application.awaitHealth(HealthStatus.Up)
            application.stop().isClean shouldBe true
        }
    }

    test("degrades the health when the directory of the jobs cannot be made") {
        scoped { scope ->
            val plant = Plant()
            plant.state.isBroken = true
            val application = plant.started(scope) { both(persistent = Counter(), volatile = Counter()) }
            application.host.health().status shouldBe HealthStatus.Degraded
            plant.state.isBroken = false
            application.stop().isClean shouldBe true
        }
    }
})
