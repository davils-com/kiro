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
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.failure
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.scoped
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val ONE: String = "one"

private const val TWO: String = "two"

class MachineTest : FunSpec({
    test("two machines that share the state run one instance each") {
        scoped { scope ->
            val here = Plant()
            val there = Plant(state = here.state)
            here.machine = { ONE }
            there.machine = { TWO }
            val leading = Recorder()
            val first = here.application(scope)
            val second = there.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            second.start().getOrNull() shouldBe HostOutcome.Running
            second.instance.role shouldBe InstanceRole.Primary
            val later = there.application(scope, arguments = listOf(LINK))
            val outcome = later.start().getOrNull()
            outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            leading.awaitActivations(2).last().links shouldBe listOf(LINK)
            val _ = later.stop()
            second.stop().isClean shouldBe true
            first.stop().isClean shouldBe true
        }
    }

    test("fails closed when the machine cannot be told") {
        scoped { scope ->
            val plant = Plant()
            plant.machine = { error("The place cannot be read") }
            val application = plant.application(scope)
            application.start().getOrNull() shouldBe null
            plant.failure() shouldBe HandoffFailure.Unelectable.name
            val _ = application.stop()
        }
    }
})
