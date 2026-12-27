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

package com.davils.kiro.application.core.internal

import com.davils.kiro.application.core.fixture.RecordingLogging
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val DROPPED: Int = 3

private const val SECRET: String = "a text of the application"

class ApplicationLogTest : FunSpec({
    test("tells how many records were dropped, and names the kind of a failure without its text") {
        val logging = RecordingLogging()
        val log = ApplicationLog(logging.logger)

        log.dropped(DROPPED)
        log.handlingFailed(IllegalStateException(SECRET))

        logging.logger.records.map { record -> record.message } shouldContainExactly listOf(
            "Records were dropped before the logging opened",
            "Writing the report of a failure failed",
        )
        val [dropped, failed] = logging.logger.records
        "${dropped.fields["records"]}" shouldBe "$DROPPED"
        "${failed.fields["cause"]}" shouldBe "\"IllegalStateException\""
        "$failed" shouldNotContain SECRET
    }
})
