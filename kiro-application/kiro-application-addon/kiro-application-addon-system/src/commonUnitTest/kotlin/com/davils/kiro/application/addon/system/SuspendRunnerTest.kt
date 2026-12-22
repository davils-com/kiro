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

package com.davils.kiro.application.addon.system

import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.internal.SuspendRunner
import com.davils.kiro.application.addon.system.internal.SystemTelemetry
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job

private val Tasks: ExtensionPoint<SuspendTask> = extensionPoint("com.acme.probe.tasks") {}

class SuspendRunnerTest : FunSpec({
    test("lets the sleep go when the addon ends before the tasks begin") {
        scoped { scope ->
            val released = MutableStateFlow(false)
            val probe = createAddon(id = "com.acme.probe") {
                val tasks = declare(Tasks)
                start {
                    val ended = CoroutineScope(this.scope.coroutineContext + Job(this.scope.coroutineContext.job))
                    ended.cancel()
                    val runner = SuspendRunner(ended, tasks, SystemTelemetry(this))
                    runner.run(deadline = null) { released.value = true }.join()
                }
            }
            val application = Plant().started(scope, more = { install(probe) })
            released.value shouldBe true
            application.stop()
        }
    }
})
