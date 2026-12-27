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

import com.davils.kiro.application.addon.job.config.internal.JobSettings
import com.davils.kiro.application.addon.job.config.internal.JobsSettings
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.internal.JobOverride
import com.davils.kiro.application.addon.job.internal.Overrides
import com.davils.kore.core.validation.validate
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.datetime.TimeZone
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private const val CRON: String = "0 3 * * *"

class ValuesTest : FunSpec({
    test("names every status and refusal") {
        val statuses = listOf(
            JobStatus.Pending,
            JobStatus.Running,
            JobStatus.Paused,
            JobStatus.Disabled,
            JobStatus.Standby,
            JobStatus.Completed,
        )
        statuses.map { status -> status.toString() } shouldBe
            listOf("Pending", "Running", "Paused", "Disabled", "Standby", "Completed")
        val refusals = listOf(
            JobRefusal.Unknown,
            JobRefusal.Duplicate,
            JobRefusal.Full,
            JobRefusal.Closed,
            JobRefusal.Disabled,
            JobRefusal.Standby,
            JobRefusal.Completed,
            JobRefusal.UnboundedTimeout,
            JobRefusal.PersistenceInOptions,
            JobRefusal.FailedOptions,
        )
        refusals.map { refusal -> refusal.toString() }.toSet().size shouldBe refusals.size
        JobResult.Done.toString() shouldBe "Done"
    }

    test("compares waiting times and results by their values") {
        val instant = Instant.fromEpochSeconds(0)
        val waiting = JobStatus.Waiting(instant)
        waiting shouldBe JobStatus.Waiting(instant)
        waiting.hashCode() shouldBe JobStatus.Waiting(instant).hashCode()
        waiting.toString() shouldContain "next="
        waiting shouldNotBe JobStatus.Running
        val refused = JobResult.Refused(JobRefusal.Full)
        refused.hashCode() shouldBe JobResult.Refused(JobRefusal.Full).hashCode()
        refused shouldNotBe JobResult.Done
        JobsEvent.ExclusivityChanged(isHeld = false).toString() shouldBe "ExclusivityChanged(false)"
        JobsEvent.Disabled(TICKS) shouldNotBe JobsEvent.Enabled(TICKS)
        JobsEvent.CutOff(TICKS, isRepeated = true).toString() shouldBe "CutOff(${TICKS.value}, true)"
        JobsEvent.CutOff(TICKS, isRepeated = true) shouldNotBe JobsEvent.CutOff(TICKS, isRepeated = false)
    }

    test("refuses settings that name more jobs than the limit and invalid texts") {
        val many = (0..Limits.MAX_OVERRIDES).associate { index -> "job.$index" to JobSettings() }
        val report = JobsSettings(jobs = many).validate("jobs")
        val codes = report.errors.map { violation -> violation.code }
        codes shouldBe listOf(ViolationCodes.TOO_MANY_JOBS)
        val broken = JobsSettings(zone = "Mars/Olympus", jobs = mapOf("Bad Id" to JobSettings(cron = "nonsense")))
        val brokenReport = broken.validate("jobs")
        val brokenCodes = brokenReport.errors.map { violation -> violation.code }
        brokenCodes shouldBe listOf(ViolationCodes.UNKNOWN_ZONE, ViolationCodes.INVALID_ID, ViolationCodes.INVALID_CRON)
    }

    test("takes the zone of the builder") {
        val builder = JobsBuilder()
        builder.zone = TimeZone.UTC
        builder.build().zone shouldBe TimeZone.UTC
    }

    test("shows settings and overrides without their texts") {
        val job = JobSettings(isEnabled = false, cron = CRON, timeout = 5.minutes)
        job shouldBe JobSettings(isEnabled = false, cron = CRON, timeout = 5.minutes)
        job.hashCode() shouldBe JobSettings(isEnabled = false, cron = CRON, timeout = 5.minutes).hashCode()
        job.toString() shouldNotContain CRON
        JobSettings().toString() shouldContain "timeout=none"
        val settings = JobsSettings(zone = "UTC", jobs = mapOf(TICKS.value to job))
        settings shouldBe JobsSettings(zone = "UTC", jobs = mapOf(TICKS.value to job))
        settings.hashCode() shouldBe JobsSettings(zone = "UTC", jobs = mapOf(TICKS.value to job)).hashCode()
        settings.toString() shouldBe "JobsSettings(zone=UTC, jobs=1)"
        JobsSettings().toString() shouldBe "JobsSettings(zone=none, jobs=0)"
        val overrides = settings.toOverrides()
        overrides.zone shouldBe TimeZone.UTC
        overrides.of(TICKS).isEnabled shouldBe false
        overrides shouldBe settings.toOverrides()
        overrides.hashCode() shouldBe settings.toOverrides().hashCode()
        overrides.toString() shouldBe "Overrides(zone=UTC, jobs=1)"
        Overrides.None.toString() shouldBe "Overrides(zone=none, jobs=0)"
        val override = overrides.of(TICKS)
        override.toString() shouldNotContain CRON
        override.hashCode() shouldBe overrides.of(TICKS).hashCode()
        JobOverride.None.toString() shouldContain "timeout=none"
        override shouldNotBe JobOverride.None
    }
})
