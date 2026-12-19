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

package com.davils.kiro.application.addon.config.crash

import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.kiro.application.addon.config.ViolationCodes
import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.core.Application
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.ShutdownReason
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val SECRET: String = "customer-4711"

private const val CRASHES: String = "state://crashes"

private const val KEEP: Int = 2

private suspend fun Application.reports(): List<Path> {
    val files = checkNotNull(host.addons.find(FileSystem))
    val entries = files.list(Path.parse(CRASHES)).getOrNull()
    return entries.orEmpty().map { entry -> entry.path }
}

private suspend fun Application.fail(origin: String) {
    val _ = failures.report(IllegalStateException(SECRET), FailureOrigin.Job(origin))
}

class CrashReportsTest : FunSpec({
    test("a failure leaves a report without its message, and the oldest ones go") {
        scoped { scope ->
            val disk = Disk()
            val application = disk.started(scope) { crashReports { keep = KEEP } }
            application.fail("first")
            eventually(5.seconds) { application.reports() shouldHaveSize 1 }
            val path = application.reports().single()
            val text = disk.read(scope, path.toString()).orEmpty()
            text shouldContain "IllegalStateException"
            text shouldNotContain SECRET
            repeat(KEEP + 1) { index -> application.fail("job-$index") }
            eventually(5.seconds) { application.reports() shouldHaveSize KEEP }
            val _ = application.stop()
        }
    }

    test("the report of a failure before the start and of the one that ends the application are kept") {
        scoped { scope ->
            val disk = Disk()
            val application = disk.application(scope) { crashReports() }
            application.fail("early")
            application.start().failureOrNull() shouldBe null
            eventually(5.seconds) { application.reports() shouldHaveSize 1 }
            val _ = application.stop(ShutdownReason.Requested())
            disk.names(scope, CRASHES) shouldHaveSize 1
            val fatal = disk.application(scope, fatal = true) { crashReports() }
            fatal.start().failureOrNull() shouldBe null
            fatal.failures.submit(IllegalStateException(SECRET), FailureOrigin.Job("fatal"))
            val ended = fatal.shutdown.awaitTermination()
            ended.reason.shouldBeInstanceOf<ShutdownReason.FatalError>()
            disk.names(scope, CRASHES) shouldHaveSize 2
        }
    }

    test("the limits are possible ones") {
        val builder = CrashReportsBuilder()
        builder.keep = 0
        builder.maxAge = Duration.ZERO
        val refusal = shouldThrow<ValidationException> { builder.build() }
        refusal.report.violations.map { found -> "${found.path}" to found.code } shouldBe
            listOf("keep" to ViolationCodes.INVALID_RETENTION, "maxAge" to ViolationCodes.INVALID_RETENTION)
        "${CrashReportsBuilder().build()}" shouldBe "CrashReportsConfiguration(keep=20, maxAge=30d)"
    }
})
