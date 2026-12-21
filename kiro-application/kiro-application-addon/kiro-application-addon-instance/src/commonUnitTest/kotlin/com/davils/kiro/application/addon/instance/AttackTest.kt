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
import com.davils.kiro.application.addon.instance.fixture.PROFILE
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.SCHEME
import com.davils.kiro.application.addon.instance.fixture.absolute
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.scoped
import com.davils.kiro.application.core.activation.ActivationResult
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.testing.HostileFragments
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val MARKER: String = "hostile-marker-77"

private const val SHORTEST: Int = 3

private const val FRAGMENTS: Int = 8

class AttackTest : FunSpec({
    test("shows no argument, file, link or token in a record, an event or a value") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading, arguments = listOf("--$MARKER", "$PROFILE=$MARKER"))
            first.start().getOrNull() shouldBe HostOutcome.Running
            plant.activation = MARKER
            val arguments = listOf("$PROFILE=$MARKER", absolute(MARKER), "$SCHEME://$MARKER")
            val second = plant.application(scope, arguments = arguments)
            val outcome = second.start()
            outcome.toString() shouldNotContain MARKER
            leading.awaitEvent(InstanceEvent.Forwarded(count = 3, outcome = ActivationResult.Delivered))
            val refused = plant.application(scope, arguments = listOf("--$MARKER"))
            refused.start().toString() shouldNotContain MARKER
            val _ = refused.stop()
            leading.activations.forEach { activation -> activation.toString() shouldNotContain MARKER }
            leading.events.forEach { event -> event.toString() shouldNotContain MARKER }
            first.instance.toString() shouldNotContain MARKER
            plant.logging.logger.records.forEach { record ->
                record.message shouldNotContain MARKER
                record.fields.toString() shouldNotContain MARKER
            }
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }

    test("survives hostile text in every place of a handoff") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val fragments = HostileFragments.all.filter { fragment -> fragment.length > SHORTEST }
            fragments.take(FRAGMENTS).forEach { fragment ->
                val arguments = listOf("$PROFILE=$fragment", "$SCHEME://$fragment", fragment)
                val application = plant.application(scope, arguments = arguments)
                application.start().toString() shouldNotContain fragment
                val _ = application.stop()
            }
            first.stop().isClean shouldBe true
        }
    }
})
