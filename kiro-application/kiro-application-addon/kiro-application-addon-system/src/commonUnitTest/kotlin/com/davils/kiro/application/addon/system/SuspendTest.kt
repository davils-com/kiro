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
import com.davils.kiro.application.addon.system.fixture.Plant
import com.davils.kiro.application.addon.system.fixture.eventually
import com.davils.kiro.application.addon.system.fixture.scoped
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val ENDED: String = "The tasks before a sleep ended and the sleep was let go"

private const val OVERRAN: String = "overran"

private const val FLUSH: String = "flush"

private const val CLOSE: String = "close"

private val QUIET: SystemBuilder.() -> Unit = { detectorInterval = 1.minutes }

private fun tasks(vararg tasks: SuspendTask) = createAddon(id = "com.acme.tasks") {
    tasks.forEach { task -> extend(SuspendTasks, task) }
    start { Unit }
}

class SuspendTest : FunSpec({
    test("runs the tasks before the sleep and lets the sleep go once they ended") {
        scoped { scope ->
            val plant = Plant()
            val ran = MutableStateFlow(emptyList<String>())
            val addon = tasks(
                SuspendTask(name = FLUSH, budget = 5.seconds) { ran.update { current -> current + FLUSH } },
                SuspendTask(name = CLOSE, budget = 5.seconds) { ran.update { current -> current + CLOSE } },
            )
            val application = plant.started(scope, more = { install(addon) }, describe = QUIET)
            val released = MutableStateFlow(0)
            plant.platform.sink().suspending(10.seconds) { released.update { count -> count + 1 } }
            val suspending = plant.awaitEvent { event -> event is SystemEvent.Suspending }
            suspending.shouldBeInstanceOf<SystemEvent.Suspending>().deadline shouldBe suspending.observedAt + 10.seconds
            eventually { released.value == 1 }
            ran.value.toSet() shouldBe setOf(FLUSH, CLOSE)
            val ended = plant.logging.fieldsOf(ENDED).single()
            ended["total"] shouldBe "2"
            ended[OVERRAN] shouldBe "0"
            plant.audits.none { audit -> audit is SystemAudit.SuspendTasksOverran } shouldBe true
            application.stop()
        }
    }

    test("cancels a task that overruns the deadline, lets the sleep go and audits it") {
        scoped { scope ->
            val plant = Plant()
            val addon = tasks(
                SuspendTask(name = "slow", budget = 10.seconds) { awaitCancellation() },
                SuspendTask(name = "broken", budget = 1.seconds) { error("broken-task-text") },
            )
            val application = plant.started(scope, more = { install(addon) }, describe = QUIET)
            val released = MutableStateFlow(false)
            plant.platform.sink().suspending(200.milliseconds) { released.value = true }
            eventually { released.value }
            val overran = plant.awaitAudit { audit -> audit is SystemAudit.SuspendTasksOverran }
            "$overran" shouldBe "SuspendTasksOverran(1, 2)"
            val ended = plant.logging.fieldsOf(ENDED).single()
            ended["failed"] shouldBe "1"
            plant.logging.messages.none { message -> "broken-task-text" in message } shouldBe true
            application.stop()
        }
    }

    test("gives each task its budget when the system sets no deadline") {
        scoped { scope ->
            val plant = Plant()
            val addon = tasks(SuspendTask(name = "slow", budget = 200.milliseconds) { awaitCancellation() })
            val application = plant.started(scope, more = { install(addon) }, describe = QUIET)
            val released = MutableStateFlow(false)
            plant.platform.sink().suspending(null) { released.value = true }
            eventually { released.value }
            plant.logging.fieldsOf(ENDED).single()[OVERRAN] shouldBe "1"
            application.stop()
        }
    }

    test("lets the sleep go without a task that does not end, and does not begin it twice at once") {
        scoped { scope ->
            val plant = Plant()
            val gate = CompletableDeferred<Unit>()
            val begun = MutableStateFlow(0)
            val addon = tasks(
                SuspendTask(name = "stubborn", budget = 200.milliseconds) {
                    begun.update { count -> count + 1 }
                    withContext(NonCancellable) { gate.await() }
                },
            )
            val application = plant.started(scope, more = { install(addon) }, describe = QUIET)
            val released = MutableStateFlow(0)
            val sink = plant.platform.sink()
            repeat(2) { index ->
                sink.suspending(null) { released.update { count -> count + 1 } }
                eventually { released.value == index + 1 }
            }
            begun.value shouldBe 1
            plant.logging.fieldsOf(ENDED).map { fields -> fields[OVERRAN] } shouldBe listOf("1", "1")
            gate.complete(Unit)
            eventually {
                sink.suspending(null) {}
                begun.value > 1
            }
            application.stop()
        }
    }

    test("lets the sleep go when the addon stops while the tasks run") {
        scoped { scope ->
            val plant = Plant()
            val addon = tasks(SuspendTask(name = "slow", budget = 20.seconds) { awaitCancellation() })
            val application = plant.started(scope, more = { install(addon) }, describe = QUIET)
            val released = MutableStateFlow(false)
            plant.platform.sink().suspending(Duration.INFINITE) { released.value = true }
            plant.awaitEvent { event -> event is SystemEvent.Suspending }
            application.stop()
            eventually { released.value }
        }
    }
})
