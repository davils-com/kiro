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

package com.davils.kiro.application.addon.job.config

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.job.JobRefusal
import com.davils.kiro.application.addon.job.JobResult
import com.davils.kiro.application.addon.job.JobStatus
import com.davils.kiro.application.addon.job.JobsEvent
import com.davils.kiro.application.addon.job.fixture.BACKUP
import com.davils.kiro.application.addon.job.fixture.Counter
import com.davils.kiro.application.addon.job.fixture.POLL
import com.davils.kiro.application.addon.job.fixture.Plant
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.WAIT
import com.davils.kiro.application.addon.job.fixture.awaitStatus
import com.davils.kiro.application.addon.job.fixture.board
import com.davils.kiro.application.addon.job.fixture.counting
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.scoped
import com.davils.kiro.application.addon.job.fixture.yaml
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kron.core.JobId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

private const val USER: String = "config://jobs.yaml"

private const val JOBS: String = "jobs:"

private const val POLICY: String = "policy://jobs.yaml"

private const val UNKNOWN: String = "The settings name a job that does not exist yet"

private const val WITHDRAWN: String = "The settings of the jobs were withdrawn, so the last of them still apply"

private val LATER: JobId = JobId("acme.later")

private val HALF_PAST_THREE: LocalTime = LocalTime(hour = 3, minute = 30)

private val FIVE: LocalTime = LocalTime(hour = 5, minute = 0)

private fun settingOf(key: String, line: String): String = yaml(JOBS, "  $key:", "    $line")

private fun disabled(id: JobId): String = settingOf(key = id.value, line = "enabled: false")

private fun JobStatus.isWaitingAt(time: LocalTime): Boolean =
    this is JobStatus.Waiting && next.toLocalDateTime(TimeZone.UTC).time == time

class JobsConfigurationsTest : FunSpec({
    test("a disabled job never fires, not even when asked to, and fires again once it is enabled") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = USER, text = disabled(TICKS))
            val counter = Counter()
            val application = plant.started(scope, config = { jobs() }) {
                zone = TimeZone.UTC
                job(counting(counter))
            }
            val job = application.job(TICKS)
            job.status.value shouldBe JobStatus.Disabled
            job.runNow() shouldBe JobResult.Refused(JobRefusal.Disabled)
            job.resume() shouldBe JobResult.Refused(JobRefusal.Disabled)
            delay(300.milliseconds)
            counter.value shouldBe 0
            plant.write(scope = scope, path = USER, text = "jobs: {}")
            counter.awaitAtLeast(1)
            plant.write(scope = scope, path = USER, text = disabled(TICKS))
            job.awaitStatus { status -> status == JobStatus.Disabled }
            plant.logging.messages shouldContain "The settings disabled a job"
            plant.logging.messages shouldContain "The settings enabled a job again"
            application.stop().isClean shouldBe true
        }
    }

    test("the policy wins over the text of the user") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = USER, text = settingOf(key = TICKS.value, line = "enabled: true"))
            plant.write(scope = scope, path = POLICY, text = disabled(TICKS))
            val application = plant.started(scope, config = { jobs() }) { job(counting(Counter())) }
            application.job(TICKS).status.value shouldBe JobStatus.Disabled
            application.stop().isClean shouldBe true
        }
    }

    test("a cron expression and a timeout of the settings schedule the job anew") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, config = { jobs() }) {
                zone = TimeZone.UTC
                job(counting(Counter(), interval = 1.hours))
                job(counting(counter = Counter(), id = BACKUP, interval = 1.hours, isPersistent = true))
            }
            val job = application.job(TICKS)
            job.pause() shouldBe JobResult.Done
            val changed = yaml(JOBS, "  ${TICKS.value}:", "    cron: '30 3 * * *'", "    timeout: 20s")
            plant.write(scope = scope, path = USER, text = changed)
            job.awaitStatus { status -> status == JobStatus.Paused }
            job.resume() shouldBe JobResult.Done
            job.awaitStatus { status -> status.isWaitingAt(HALF_PAST_THREE) }
            plant.logging.messages shouldContain "The settings changed a job, which was scheduled anew"
            application.stop().isClean shouldBe true
        }
    }

    test("keeps a setting for a job that does not exist yet and logs it once") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = USER, text = disabled(LATER))
            val counter = Counter()
            val application = plant.started(scope, config = { jobs() }) { job(counting(counter)) }
            counter.awaitAtLeast(1)
            plant.logging.messages.count { message -> message == UNKNOWN } shouldBe 1
            application.board.schedule(counting(Counter(), id = LATER)) shouldBe JobResult.Done
            application.job(LATER).status.value shouldBe JobStatus.Disabled
            application.host.health().status shouldBe HealthStatus.Up
            application.stop().isClean shouldBe true
        }
    }

    test("refuses the start for settings that are not valid") {
        scoped { scope ->
            val texts = listOf(
                settingOf(key = TICKS.value, line = "cron: 'not a cron'"),
                settingOf(key = TICKS.value, line = "enable: false"),
                settingOf(key = TICKS.value, line = "timeout: 0s"),
                settingOf(key = TICKS.value, line = "timeout: 2d"),
                settingOf(key = "Not-An-Id", line = "enabled: false"),
                "zone: Mars/Olympus",
                "jobs: [",
            )
            texts.forEach { text ->
                val plant = Plant()
                plant.write(scope = scope, path = USER, text = text)
                val refusal = plant.refused(scope, config = { jobs() }) { job(counting(Counter())) }
                refusal.shouldNotBeNull()
            }
        }
    }

    test("takes the zone of the settings for cron expressions") {
        scoped { scope ->
            val plant = Plant()
            val setting = yaml("zone: UTC", JOBS, "  ${TICKS.value}:", "    cron: '0 5 * * *'")
            plant.write(scope = scope, path = USER, text = setting)
            val application = plant.started(scope, config = { jobs() }) { job(counting(Counter())) }
            application.job(TICKS).awaitStatus { status -> status.isWaitingAt(FIVE) }
            application.stop().isClean shouldBe true
        }
    }

    test("keeps a job paused by its handle paused when the settings enable it again") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope, config = { jobs() }) { job(counting(Counter(), interval = 1.hours)) }
            val job = application.job(TICKS)
            job.pause() shouldBe JobResult.Done
            plant.write(scope = scope, path = USER, text = disabled(TICKS))
            job.awaitStatus { status -> status == JobStatus.Disabled }
            plant.write(scope = scope, path = USER, text = "jobs: {}")
            job.awaitStatus { status -> status == JobStatus.Paused }
            application.stop().isClean shouldBe true
        }
    }

    test("keeps the last settings in force when the addon Config is unloaded") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = USER, text = disabled(TICKS))
            val counter = Counter()
            val application = plant.started(scope, config = { jobs() }) { job(counting(counter)) }
            application.host.unload(Config.id).failureOrNull() shouldBe null
            withTimeout(WAIT) {
                while (WITHDRAWN !in plant.logging.messages) delay(POLL)
            }
            application.job(TICKS).status.value shouldBe JobStatus.Disabled
            counter.value shouldBe 0
            application.stop().isClean shouldBe true
        }
    }

    test("publishes what the settings change") {
        JobsEvent.Enabled(TICKS).toString() shouldBe "Enabled(${TICKS.value})"
        JobsEvent.Rescheduled(TICKS) shouldBe JobsEvent.Rescheduled(TICKS)
        JobsEvent.ExclusivityChanged(isHeld = true).isHeld shouldBe true
    }
})
