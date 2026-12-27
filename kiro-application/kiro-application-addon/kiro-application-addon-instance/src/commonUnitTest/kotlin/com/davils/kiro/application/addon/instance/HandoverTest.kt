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
import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.failure
import com.davils.kiro.application.addon.instance.fixture.forwardOf
import com.davils.kiro.application.addon.instance.fixture.handed
import com.davils.kiro.application.addon.instance.fixture.virtually
import com.davils.kiro.application.addon.instance.internal.Requests
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val LIMITS: String = "limits:"

private const val SLOW: Int = 4

private const val FILES: Int = 3

private const val MANY: Int = 15

private const val LONG: Int = 2_000

private val SOON: Duration = 100.milliseconds

private suspend fun Plant.burst(scope: CoroutineScope, count: Int, timeout: Duration): List<HostOutcome?> {
    val starts = List(count) { index ->
        val application = application(scope, arguments = listOf("$LINK$index")) { handoffTimeout = timeout }
        scope.async {
            val outcome = application.start().getOrNull()
            val _ = application.stop()
            outcome
        }
    }
    return starts.awaitAll()
}

private fun Recorder.links(): List<String> = activations.flatMap { activation -> activation.links }.sorted()

private fun linksOf(count: Int): List<String> = List(count) { index -> "$LINK$index" }.sorted()

class HandoverTest : FunSpec({
    coroutineTestScope = true

    test("a start hands over as soon as its activation is taken, however long the handlers need") {
        virtually(this) { scope, plant ->
            val leading = Recorder(pace = 2.seconds)
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val outcomes = plant.burst(scope, count = SLOW, timeout = 1.seconds)
            outcomes.forEach { outcome -> outcome.shouldBeInstanceOf<HostOutcome.Concluded>() }
            val _ = leading.awaitActivations(SLOW + 1)
            leading.links() shouldBe linksOf(SLOW)
            first.stop().isClean shouldBe true
        }
    }

    test("a shutdown waits for the activations it took") {
        virtually(this) { scope, plant ->
            val leading = Recorder(pace = 2.seconds)
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val outcomes = plant.burst(scope, count = 2, timeout = 1.seconds)
            outcomes.forEach { outcome -> outcome.shouldBeInstanceOf<HostOutcome.Concluded>() }
            first.stop().isClean shouldBe true
            leading.links() shouldBe linksOf(2)
        }
    }

    test("a start that gives up leaves nothing behind that runs later") {
        virtually(this) { scope, plant ->
            val leading = Recorder(pace = 3.seconds)
            val first = plant.application(scope, leading)
            val starting = scope.async { first.start() }
            delay(SOON)
            val second = plant.application(scope, arguments = listOf(LINK)) { handoffTimeout = 1.seconds }
            val failure = second.start().failureOrNull()
            failure.shouldBeInstanceOf<StartFailure.AddonFailed>().cause shouldBe HandoffException::class
            starting.await().getOrNull() shouldBe HostOutcome.Running
            delay(10.seconds)
            leading.links() shouldBe emptyList()
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }

    test("a handoff that is sent again is taken once") {
        virtually(this) { scope, plant ->
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val forward = forwardOf(links = listOf(LINK))
            plant.raw(scope).handed(forward) shouldBe null
            plant.raw(scope).handed(forward) shouldBe null
            first.stop().isClean shouldBe true
            leading.links() shouldBe listOf(LINK)
        }
    }

    test("remembers a bounded number of requests") {
        val requests = Requests(capacity = 2)
        val ids = List(FILES) { index -> ByteString(byteArrayOf(index.toByte())) }
        ids.forEach { id -> requests.isFirst(id) shouldBe true }
        requests.isFirst(ids.last()) shouldBe false
        requests.isFirst(ids.first()) shouldBe true
        requests.forget(ids.first())
        requests.isFirst(ids.first()) shouldBe true
    }

    test("starts beyond the limit per second wait and hand over within their timeout") {
        virtually(this) { scope, plant ->
            plant.policy(scope, LIMITS, "  forwardsPerSecond: 2")
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val outcomes = plant.burst(scope, count = FILES, timeout = 10.seconds)
            outcomes.forEach { outcome -> outcome.shouldBeInstanceOf<HostOutcome.Concluded>() }
            leading.awaitEvent(InstanceEvent.Rejected(ForwardRejection.RateLimited))
            first.stop().isClean shouldBe true
            leading.links() shouldBe linksOf(FILES)
        }
    }

    test("many starts at once all hand over with the default limit") {
        virtually(this) { scope, plant ->
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val outcomes = plant.burst(scope, count = MANY, timeout = 10.seconds)
            outcomes.forEach { outcome -> outcome.shouldBeInstanceOf<HostOutcome.Concluded>() }
            first.stop().isClean shouldBe true
            leading.links() shouldBe linksOf(MANY)
        }
    }

    test("a message beyond the limit of the policy is refused at once") {
        virtually(this) { scope, plant ->
            plant.policy(scope, LIMITS, "  frameBytes: 1024")
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val long = "$LINK/" + "x".repeat(LONG)
            val second = plant.application(scope, arguments = listOf(long)) { handoffTimeout = 10.seconds }
            second.start().getOrNull() shouldBe null
            plant.failure() shouldBe HandoffFailure.Rejected.name
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }
})
