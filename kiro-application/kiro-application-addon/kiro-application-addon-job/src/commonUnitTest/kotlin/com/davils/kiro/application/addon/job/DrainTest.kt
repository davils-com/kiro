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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.application.addon.job

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.job.fixture.Counter
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.counting
import com.davils.kiro.application.addon.job.fixture.virtually
import com.davils.kron.core.trigger.every
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private val PACE: Duration = 1.seconds

private const val STOPPED: String = "the service stopped"

private const val ENDED: String = "the run ended"

private fun servingAddon(steps: MutableList<String>): Addon<*, *, Unit> = createAddon(id = "com.acme.service") {
    val _ = requires(Jobs)
    start {}
    stop { steps += STOPPED }
}

class DrainTest : FunSpec({
    test("a run ends before the first addon stops") {
        virtually { plant, scope ->
            val steps = mutableListOf<String>()
            val application = plant.started(scope = scope, more = { install(servingAddon(steps)) }) {
                job(TICKS, every(1.hours)) {
                    isPersistent = false
                    action {
                        delay(2.seconds)
                        steps += ENDED
                    }
                }
            }
            runCurrent()
            application.stop().isClean shouldBe true
            steps shouldBe listOf(ENDED, STOPPED)
        }
    }

    test("a run of a contributed job ends before the addon that brought it") {
        virtually { plant, scope ->
            val steps = mutableListOf<String>()
            val definition = jobDefinition(id = TICKS, trigger = every(1.hours)) {
                isPersistent = false
                action {
                    delay(2.seconds)
                    steps += ENDED
                }
            }
            val addon = createAddon<Unit>(id = "com.acme.contributing") {
                val _ = requires(Jobs)
                extend(JobDefinitions, definition)
                start {}
                stop { steps += "the addon stopped" }
            }
            val application = plant.started(scope = scope, more = { install(addon) })
            runCurrent()
            application.stop().isClean shouldBe true
            steps shouldBe listOf(ENDED, "the addon stopped")
        }
    }

    test("no run starts once the shutdown began") {
        virtually { plant, scope ->
            val counter = Counter()
            val slow = createAddon<Unit>(id = "com.acme.slow") {
                start {}
                shutdown { _ -> announce { task("com.acme.slow.announce") { action { delay(PACE * 2) } } } }
            }
            val application = plant.started(scope = scope, more = { install(slow) }) {
                job(counting(counter, interval = PACE))
            }
            advanceTimeBy(PACE / 2)
            val before = counter.value
            application.stop().isClean shouldBe true
            counter.value shouldBe before
        }
    }

    test("a run may use the time of the shutdown up to drainTimeout, never all of it") {
        virtually { plant, scope ->
            val steps = mutableListOf<String>()
            val application = plant.started(scope = scope, more = { install(servingAddon(steps)) }) {
                drainTimeout = 5.minutes
                job(TICKS, every(1.hours)) {
                    isPersistent = false
                    action { awaitCancellation() }
                }
            }
            runCurrent()
            application.stop().isClean shouldBe true
            steps shouldBe listOf(STOPPED)
        }
    }
})
