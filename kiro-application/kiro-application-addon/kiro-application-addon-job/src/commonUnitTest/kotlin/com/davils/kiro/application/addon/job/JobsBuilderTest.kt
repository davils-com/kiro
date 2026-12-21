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

import com.davils.kiro.application.addon.job.fixture.Counter
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.counting
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.validation.violation.ViolationCode
import com.davils.kron.core.JobId
import com.davils.kron.core.trigger.every
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private fun codesOf(block: JobsBuilder.() -> Unit): List<ViolationCode> {
    val builder = JobsBuilder()
    builder.block()
    return builder.validate().errors.map { violation -> violation.code }
}

class JobsBuilderTest : FunSpec({
    test("takes the defaults and keeps what it was given") {
        val counter = Counter()
        val builder = JobsBuilder()
        builder.parallelism = 1
        builder.job(counting(counter))
        val configuration = builder.build()
        configuration.parallelism shouldBe 1
        configuration.maxJobs shouldBe Limits.DEFAULT_MAX_JOBS
        configuration.failureThreshold shouldBe Limits.DEFAULT_FAILURE_THRESHOLD
        configuration.defaultTimeout shouldBe Limits.DEFAULT_TIMEOUT
        configuration.drainTimeout shouldBe Limits.DEFAULT_DRAIN
        configuration.standbyPoll shouldBe Limits.DEFAULT_STANDBY_POLL
        configuration.zone shouldBe null
        configuration.definitions.map { definition -> definition.id } shouldBe listOf(TICKS)
        configuration.toString() shouldContain "jobs=1"
        shouldThrow<IllegalStateException> { builder.parallelism = 1 }
        shouldThrow<IllegalStateException> { builder.job(counting(counter)) }
    }

    test("refuses bounds outside of the limits") {
        codesOf { parallelism = 0 } shouldBe listOf(ViolationCodes.INVALID_PARALLELISM)
        codesOf { parallelism = Limits.MAX_PARALLELISM + 1 } shouldBe listOf(ViolationCodes.INVALID_PARALLELISM)
        codesOf { maxJobs = 0 } shouldBe listOf(ViolationCodes.INVALID_MAX_JOBS)
        codesOf { maxJobs = Limits.MAX_JOBS + 1 } shouldBe listOf(ViolationCodes.INVALID_MAX_JOBS)
        codesOf { failureThreshold = 0 } shouldBe listOf(ViolationCodes.INVALID_FAILURE_THRESHOLD)
        codesOf { defaultTimeout = Duration.INFINITE } shouldBe listOf(ViolationCodes.INVALID_TIMEOUT)
        codesOf { defaultTimeout = 2.days } shouldBe listOf(ViolationCodes.INVALID_TIMEOUT)
        codesOf { defaultTimeout = 500.milliseconds } shouldBe listOf(ViolationCodes.INVALID_TIMEOUT)
        codesOf { drainTimeout = 10.minutes } shouldBe listOf(ViolationCodes.INVALID_DRAIN)
        codesOf { drainTimeout = Duration.ZERO } shouldBe listOf(ViolationCodes.INVALID_DRAIN)
        codesOf { standbyPoll = 1.hours } shouldBe listOf(ViolationCodes.INVALID_STANDBY_POLL)
        codesOf { standbyPoll = 100.milliseconds } shouldBe listOf(ViolationCodes.INVALID_STANDBY_POLL)
        codesOf { standbyPoll = 1.seconds }.shouldBeEmpty()
    }

    test("refuses two jobs with one id and more jobs than maxJobs") {
        val counter = Counter()
        codesOf {
            job(counting(counter))
            job(counting(counter))
        } shouldContain ViolationCodes.DUPLICATE_JOB
        codesOf {
            maxJobs = 1
            job(counting(counter))
            job(counting(counter, id = JobId("plant.other")))
        } shouldBe listOf(ViolationCodes.TOO_MANY_JOBS)
    }

    test("refuses a job without an action or with a trigger that is not valid") {
        codesOf { job(TICKS, every(1.seconds)) {} } shouldBe listOf(ViolationCodes.MISSING_ACTION)
        codesOf { job(TICKS, every(Duration.ZERO)) { action {} } }.size shouldBe 1
        val refusal = shouldThrow<ValidationException> { jobDefinition(TICKS, every(1.seconds)) {} }
        refusal.report.errors.map { violation -> violation.code } shouldBe listOf(ViolationCodes.MISSING_ACTION)
    }

    test("describes a job without showing its options or its action") {
        val definition = jobDefinition(TICKS, every(1.seconds)) {
            isPersistent = false
            options { timeout = 5.seconds }
            action { error("secret-action") }
        }
        definition.isPersistent shouldBe false
        definition.toString() shouldContain TICKS.value
        definition.toString() shouldNotContain "secret-action"
        val builder = JobDefinitionBuilder(TICKS, every(1.seconds))
        builder.action {}
        val _ = builder.build()
        shouldThrow<IllegalStateException> { builder.isPersistent = false }
        shouldThrow<IllegalStateException> { builder.options {} }
        shouldThrow<IllegalStateException> { builder.action {} }
    }
})
