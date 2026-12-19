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

package com.davils.kiro.application.addon.filesystem

import com.davils.kaddon.testing.RecordingLogger
import com.davils.katalog.core.fileSystem
import com.davils.kiro.application.addon.filesystem.fixture.Missing
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.internal.FileSystemLog
import com.davils.kiro.application.addon.filesystem.internal.Polling
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class PollingTest : FunSpec({
    test("looks for a shared directory until there is none to look for") {
        scoped { scope ->
            val files = fileSystem(scope) {}
            val logger = RecordingLogger()
            val storage = Missing(isPolicyChangeable = false)
            val polling = Polling(
                files = files,
                storage = storage,
                log = FileSystemLog(logger),
                interval = 1.milliseconds,
            )
            val job = scope.launch { polling.run() }
            eventually(5.seconds) { job.isCompleted shouldBe true }
            logger.records.size shouldBe 0
            files.close()
        }
    }

    test("warns once of a policy the user can change and does not take it up") {
        scoped { scope ->
            val files = fileSystem(scope) {}
            val logger = RecordingLogger()
            val storage = Missing(isPolicyChangeable = true)
            val log = FileSystemLog(logger)
            val polling = Polling(files = files, storage = storage, log = log, interval = 1.milliseconds)
            polling.run()
            logger.records.map { record -> record.message } shouldBe
                listOf("The user of the application can change the directory of the policy")
            files.close()
        }
    }
})
