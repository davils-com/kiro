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

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.job.fixture.BACKUP
import com.davils.kiro.application.addon.job.fixture.POLL
import com.davils.kiro.application.addon.job.fixture.Plant
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.WAIT
import com.davils.kiro.application.addon.job.fixture.awaitHealth
import com.davils.kiro.application.addon.job.fixture.awaitRun
import com.davils.kiro.application.addon.job.fixture.awaitStatus
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.scoped
import com.davils.kron.core.trigger.every
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.hours

private const val RECORD: String = "state://jobs/plant.backup.yaml"

class RecordTest : FunSpec({
    test("forgets the record of a persistent job that is cancelled") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) {
                job(BACKUP, every(1.hours)) { action {} }
            }
            val job = application.job(BACKUP)
            job.awaitRun()
            withTimeout(WAIT) {
                while (plant.read(scope = scope, path = RECORD) == null) delay(POLL)
            }
            job.cancel() shouldBe JobResult.Done
            withTimeout(WAIT) {
                while (plant.read(scope = scope, path = RECORD) != null) delay(POLL)
            }
            application.stop().isClean shouldBe true
        }
    }

    test("degrades the health when the record of a cancelled job cannot be deleted") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) {
                job(BACKUP, every(1.hours)) { action {} }
            }
            val job = application.job(BACKUP)
            job.awaitRun()
            plant.state.isDeleteBroken = true
            job.cancel() shouldBe JobResult.Done
            application.awaitHealth(HealthStatus.Degraded)
            plant.state.isDeleteBroken = false
            application.stop().isClean shouldBe true
        }
    }

    test("degrades the health once a job failed failureThreshold runs in a row") {
        scoped { scope ->
            val application = Plant().started(scope) {
                failureThreshold = 1
                job(TICKS, every(1.hours)) {
                    isPersistent = false
                    action { error("broken") }
                }
            }
            application.job(TICKS).awaitRun()
            application.awaitHealth(HealthStatus.Degraded)
            application.stop().isClean shouldBe true
        }
    }

    test("hands the action what it sees of its run") {
        scoped { scope ->
            val seen = CompletableDeferred<String>()
            val application = Plant().started(scope) {
                job(TICKS, every(1.hours)) {
                    isPersistent = false
                    action {
                        val facts = "${lastRun == null} ${firedAt >= scheduledAt} ${addons.running.size}"
                        seen.complete("$this $facts")
                    }
                }
            }
            val text = withTimeout(WAIT) { seen.await() }
            text shouldContain TICKS.value
            text shouldContain "true true"
            application.job(TICKS).awaitStatus { status -> status is JobStatus.Waiting }
            application.stop().isClean shouldBe true
        }
    }
})
