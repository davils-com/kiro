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
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.eventually
import com.davils.kiro.application.addon.system.fixture.scoped
import com.davils.kiro.application.addon.system.internal.SignalSink
import com.davils.kiro.application.addon.system.internal.SuspendRunner
import com.davils.kiro.application.addon.system.internal.SystemTelemetry
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job
import kotlin.time.Duration.Companion.milliseconds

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

    test("forgets a gap after a while and at once when the system tells the kind again") {
        scoped { scope ->
            val states = MutableStateFlow(emptyList<HealthStatus>())
            val probe = createAddon(id = "com.acme.gaps") {
                start {
                    val lasting = SystemTelemetry(this)
                    lasting.unreported(SystemEventKind.Clock)
                    val before = lasting.health()
                    lasting.reported(SystemEventKind.Power)
                    val between = lasting.health()
                    lasting.reported(SystemEventKind.Clock)
                    states.value = listOf(before, between, lasting.health())
                    val brief = SystemTelemetry(this, memory = 50.milliseconds)
                    brief.unreported(SystemEventKind.Clock)
                    eventually { brief.health() == HealthStatus.Up }
                }
            }
            val application = Plant().started(scope, more = { install(probe) })
            states.value shouldBe listOf(HealthStatus.Degraded, HealthStatus.Degraded, HealthStatus.Up)
            application.stop()
        }
    }

    test("lets every sleep and shutdown go that nobody reads anymore") {
        val released = MutableStateFlow(0)
        val count = { released.value += 1 }
        val sink = SignalSink()
        sink.suspending(deadline = null, release = count)
        sink.shutdownPending(count)
        sink.close()
        released.value shouldBe 2
        released.value = 0
        sink.suspending(deadline = null, release = count)
        released.value shouldBe 1
    }
})
