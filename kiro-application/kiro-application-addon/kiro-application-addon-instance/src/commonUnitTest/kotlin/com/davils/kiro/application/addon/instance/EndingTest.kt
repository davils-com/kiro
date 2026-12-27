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

package com.davils.kiro.application.addon.instance

import com.davils.kaddon.core.HostOutcome
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.earlierOf
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.laterOf
import com.davils.kiro.application.addon.instance.fixture.virtually
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val STARTS: Int = 3

private val SOON: Duration = 500.milliseconds

class EndingTest : FunSpec({
    coroutineTestScope = true

    test("a start during the shutdown becomes the instance only once the running one ended") {
        virtually(this) { scope, plant ->
            plant.earlier = listOf(earlierOf(stop = 6.seconds))
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val stopping = scope.async { first.stop() }
            delay(SOON)
            first.host.state.value shouldBe HostState.Stopping
            plant.earlier = emptyList()
            val second = plant.application(scope) { handoffTimeout = 10.seconds }
            second.start().getOrNull() shouldBe HostOutcome.Running
            second.instance.role shouldBe InstanceRole.Primary
            first.host.state.value shouldBe HostState.Stopped
            stopping.await().isClean shouldBe true
            second.stop().isClean shouldBe true
        }
    }

    test("a start waits longer than its timeout for an instance that shuts down, but not without an end") {
        virtually(this) { scope, plant ->
            plant.stopTimeout = 29.seconds
            plant.earlier = listOf(earlierOf(stop = 20.seconds))
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val stopping = scope.async { first.stop() }
            delay(SOON)
            plant.earlier = listOf(earlierOf(stop = 28.seconds))
            val second = plant.application(scope) { handoffTimeout = 2.seconds }
            second.start().getOrNull() shouldBe HostOutcome.Running
            plant.logging.messages shouldContain "The running instance shuts down, so this start waits for it to end"
            stopping.await().isClean shouldBe true
            val ending = scope.async { second.stop() }
            delay(SOON)
            plant.earlier = emptyList()
            val third = plant.application(scope) { handoffTimeout = 2.seconds }
            val failure = third.start().failureOrNull()
            failure.shouldBeInstanceOf<StartFailure.AddonFailed>().cause shouldBe HandoffException::class
            second.host.state.value shouldBe HostState.Stopping
            val _ = third.stop()
            ending.await().isClean shouldBe true
        }
    }

    test("an instance that shuts down takes no handoff, so the later start runs and keeps its link") {
        listOf(laterOf(stop = 4.seconds), laterOf(announce = 3.seconds)).forEach { slow ->
            virtually(this) { scope, plant ->
                plant.later = listOf(slow)
                val leading = Recorder()
                val following = Recorder()
                val first = plant.application(scope, leading)
                first.start().getOrNull() shouldBe HostOutcome.Running
                val stopping = scope.async { first.stop() }
                delay(SOON)
                plant.later = emptyList()
                val second = plant.application(scope, following, arguments = listOf(LINK)) {
                    handoffTimeout = 10.seconds
                }
                second.start().getOrNull() shouldBe HostOutcome.Running
                second.instance.role shouldBe InstanceRole.Primary
                following.awaitActivations(1).single().links shouldBe listOf(LINK)
                leading.activations.flatMap { activation -> activation.links } shouldBe emptyList()
                stopping.await().isClean shouldBe true
                second.stop().isClean shouldBe true
            }
        }
    }

    test("a start that fails takes no handoff, so the later start runs and keeps its link") {
        virtually(this) { scope, plant ->
            plant.later = listOf(laterOf(start = 2.seconds, isFailing = true))
            val leading = Recorder()
            val following = Recorder()
            val first = plant.application(scope, leading)
            val starting = scope.async { first.start() }
            delay(SOON)
            plant.later = emptyList()
            val second = plant.application(scope, following, arguments = listOf(LINK)) { handoffTimeout = 10.seconds }
            second.start().getOrNull() shouldBe HostOutcome.Running
            following.awaitActivations(1).single().links shouldBe listOf(LINK)
            leading.activations.flatMap { activation -> activation.links } shouldBe emptyList()
            val failure = starting.await().failureOrNull()
            failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
            val _ = first.stop()
            second.stop().isClean shouldBe true
        }
    }

    test("a start that is under way takes a handoff once it runs") {
        virtually(this) { scope, plant ->
            plant.later = listOf(laterOf(start = 7.seconds))
            val leading = Recorder()
            val first = plant.application(scope, leading)
            val starting = scope.async { first.start() }
            delay(SOON)
            val second = plant.application(scope, arguments = listOf(LINK)) { handoffTimeout = 10.seconds }
            val outcome = second.start().getOrNull()
            outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            first.host.state.value shouldBe HostState.Running
            starting.await().getOrNull() shouldBe HostOutcome.Running
            leading.awaitActivations(2).last().links shouldBe listOf(LINK)
            val _ = second.stop()
            first.stop().isClean shouldBe true
            leading.activations.size shouldBe 2
        }
    }

    test("one of several starts takes the place of the instance that ended and the others hand over to it") {
        virtually(this) { scope, plant ->
            plant.earlier = listOf(earlierOf(stop = 1.seconds))
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val stopping = scope.async { first.stop() }
            delay(SOON)
            plant.earlier = emptyList()
            val following = Recorder()
            val later = List(STARTS) { index ->
                plant.application(scope, following, arguments = listOf("$LINK$index")) { handoffTimeout = 4.seconds }
            }
            val outcomes = later.map { application -> scope.async { application.start().getOrNull() } }.awaitAll()
            outcomes.count { outcome -> outcome == HostOutcome.Running } shouldBe 1
            outcomes.count { outcome -> outcome is HostOutcome.Concluded } shouldBe STARTS - 1
            val links = following.awaitActivations(STARTS).flatMap { activation -> activation.links }
            links.sorted() shouldBe List(STARTS) { index -> "$LINK$index" }
            stopping.await().isClean shouldBe true
            later.forEach { application -> val _ = application.stop() }
        }
    }
})
