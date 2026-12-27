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
import com.davils.kiro.application.addon.instance.fixture.LateElection
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.virtually
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val TOO_LONG: Duration = 31.seconds

class CancellationTest : FunSpec({
    coroutineTestScope = true

    test("a start whose time runs out while it takes the place gives the place back") {
        virtually(this) { scope, plant ->
            val election = LateElection(pace = TOO_LONG)
            plant.election = { _ -> election }
            val application = plant.application(scope)
            val failure = application.start().failureOrNull()
            failure.shouldBeInstanceOf<StartFailure.TimedOut>()
            val _ = application.stop()
            election.taken shouldBe 1
            election.released shouldBe 1
        }
    }

    test("a start whose time runs out while it opens its server closes the server and gives the place back") {
        virtually(this) { scope, plant ->
            val election = LateElection(pace = Duration.ZERO)
            plant.election = { _ -> election }
            plant.courier.onListen = { delay(TOO_LONG) }
            val application = plant.application(scope)
            val failure = application.start().failureOrNull()
            failure.shouldBeInstanceOf<StartFailure.TimedOut>()
            val _ = application.stop()
            plant.courier.listening shouldBe 0
            election.released shouldBe 1
        }
    }

    test("a start that gets the place as its handoff runs out of time becomes the instance") {
        virtually(this) { scope, plant ->
            val election = LateElection(pace = 3.seconds, refusals = 1)
            plant.election = { _ -> election }
            val application = plant.application(scope) { handoffTimeout = 2.seconds }
            application.start().getOrNull() shouldBe HostOutcome.Running
            application.instance.role shouldBe InstanceRole.Primary
            application.stop().isClean shouldBe true
            election.taken shouldBe 1
            election.released shouldBe 1
        }
    }
})
