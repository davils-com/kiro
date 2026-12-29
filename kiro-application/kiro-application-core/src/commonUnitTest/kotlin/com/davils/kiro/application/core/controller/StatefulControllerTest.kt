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
package com.davils.kiro.application.core.controller

import com.davils.kiro.application.core.fixture.Counter
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

private const val WORKERS: Int = 8

private const val ROUNDS: Int = 500

private const val LIMIT: Int = 100

private suspend fun atOnce(dispatcher: CoroutineDispatcher = Dispatchers.Default, work: () -> Unit) {
    coroutineScope {
        repeat(WORKERS) { launch(dispatcher) { repeat(ROUNDS) { work() } } }
    }
}

@OptIn(DavilsInternal::class)
class StatefulControllerTest : FunSpec({
    context("the state") {
        test("starts with the first one, shows every change and goes back") {
            val counter = Counter()
            counter.state.value.count shouldBe 1
            counter.count()
            counter.state.value.count shouldBe 2
            counter.clear()
            counter.state.value.count shouldBe 1
        }

        test("is offered for reading only") {
            val state: Any = Counter().state
            (state is MutableStateFlow<*>) shouldBe false
        }

        test("loses no change that comes at the same time as another") {
            val counter = Counter()
            atOnce { counter.count() }
            counter.state.value.count shouldBe WORKERS * ROUNDS + 1
        }

        test("changes under a condition only while it holds") {
            val counter = Counter()
            atOnce { val _ = counter.countBelow(LIMIT) }
            counter.state.value.count shouldBe LIMIT
            counter.countBelow(LIMIT) shouldBe false
            counter.countBelow(LIMIT + 1) shouldBe true
        }
    }

    context("an observed value") {
        test("is part of the state as soon as the controller started, and until it stopped") {
            runTest {
                val counts = MutableStateFlow(LIMIT)
                val counter = Counter(counts)
                val lifetime = ControllerLifetime(controller = counter, scope = backgroundScope, onFailure = { })
                lifetime.start()
                counter.state.value.count shouldBe LIMIT
                counts.value = 2
                testScheduler.runCurrent()
                counter.state.value.count shouldBe 2
                lifetime.stop()
                counts.value = LIMIT
                testScheduler.runCurrent()
                counter.state.value.count shouldBe 2
            }
        }
    }
})
