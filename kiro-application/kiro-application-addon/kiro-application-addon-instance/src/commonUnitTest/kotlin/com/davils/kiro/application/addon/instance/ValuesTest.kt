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

import com.davils.kiro.application.addon.instance.fixture.forwardOf
import com.davils.kiro.application.addon.instance.internal.Effective
import com.davils.kiro.application.addon.instance.internal.Launch
import com.davils.kiro.application.addon.instance.internal.Policy
import com.davils.kiro.application.core.activation.ActivationResult
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val PROTOCOL: Int = 3

private const val COUNT: Int = 4

private fun stateOf(role: InstanceRole = InstanceRole.Primary): InstanceState = InstanceState(
    role = role,
    mode = InstanceMode.Single,
    handoff = Handoff.Show,
    schemes = setOf("myapp"),
    isForwarding = true,
)

class ValuesTest : FunSpec({
    test("a state compares its values, shows no scheme and knows which links it takes") {
        val state = stateOf()
        state shouldBe stateOf()
        state.hashCode() shouldBe stateOf().hashCode()
        state shouldNotBe stateOf(InstanceRole.Secondary)
        state.toString() shouldBe "InstanceState(role=Primary, mode=Single, handoff=Show, schemes=1, forwarding=true)"
        state.isAllowed("MyApp://servers/3") shouldBe true
        state.isAllowed("other://x") shouldBe false
        state.isAllowed("myapp") shouldBe false
        state.isAllowed(":x") shouldBe false
    }

    test("events compare their values and show only codes and counts") {
        val forwarded = InstanceEvent.Forwarded(count = 2, outcome = ActivationResult.Held)
        forwarded.toString() shouldBe "Forwarded(2, Held)"
        forwarded shouldBe InstanceEvent.Forwarded(count = 2, outcome = ActivationResult.Held)
        forwarded.hashCode() shouldBe InstanceEvent.Forwarded(count = 2, outcome = ActivationResult.Held).hashCode()
        forwarded shouldNotBe InstanceEvent.Ignored(2)
        InstanceEvent.Elected(InstanceRole.Primary).toString() shouldBe "Elected(Primary)"
        InstanceEvent.HandoffFailed(HandoffFailure.Unreachable).failure shouldBe HandoffFailure.Unreachable
        InstanceEvent.HandoffFailed(HandoffFailure.Rejected).toString() shouldBe "HandoffFailed(Rejected)"
        InstanceEvent.ProtocolMismatch(PROTOCOL).toString() shouldBe "ProtocolMismatch($PROTOCOL)"
        InstanceEvent.Rejected(ForwardRejection.TooLarge).toString() shouldBe "Rejected(TooLarge)"
        InstanceEvent.ProtocolMismatch(PROTOCOL).protocol shouldBe PROTOCOL
        InstanceEvent.Rejected(ForwardRejection.Malformed).rejection shouldBe ForwardRejection.Malformed
        InstanceEvent.Ignored(COUNT).count shouldBe COUNT
    }

    test("rejections are found by their stable code") {
        ForwardRejection.entries.forEach { rejection -> ForwardRejection.of(rejection.code) shouldBe rejection }
        ForwardRejection.of(0) shouldBe null
        ForwardRejection.entries
            .map { rejection -> rejection.code }
            .toSet()
            .size shouldBe ForwardRejection.entries.size
    }

    test("a refused handoff names its failure and the rejection") {
        val refused = HandoffException(HandoffFailure.Rejected, ForwardRejection.UnknownArgument)
        refused.message shouldBe "The start could not hand over to the running instance: Rejected UnknownArgument"
        val copy = refused.copyForStackTraceRecovery()
        copy.failure shouldBe HandoffFailure.Rejected
        copy.rejection shouldBe ForwardRejection.UnknownArgument
        HandoffException(HandoffFailure.Unreachable).message shouldBe
            "The start could not hand over to the running instance: Unreachable"
    }

    test("declared arguments compare their names and show only counts") {
        val arguments = InstanceArguments(declaredFlags = listOf("--a"), declaredOptions = listOf("--b"))
        arguments shouldBe InstanceArguments(declaredFlags = listOf("--a"), declaredOptions = listOf("--b"))
        arguments.hashCode() shouldBe
            InstanceArguments(declaredFlags = listOf("--a"), declaredOptions = listOf("--b")).hashCode()
        arguments shouldNotBe InstanceArguments(declaredFlags = listOf("--b"), declaredOptions = listOf("--a"))
        arguments.toString() shouldBe "InstanceArguments(flags=1, options=1)"
    }

    test("the policy shows its decisions and wins over the application") {
        val configuration = InstanceBuilder().build()
        Policy().toString() shouldBe "Policy(mode=none, forwarding=none, schemes=none, bounds=${Policy().bounds})"
        val strict = Policy(mode = InstanceMode.Multiple, isForwarding = true, schemes = setOf("a"))
        strict.toString() shouldBe "Policy(mode=Multiple, forwarding=true, schemes=1, bounds=${strict.bounds})"
        Launch(activation = null, ignored = 0).toString() shouldBe "Launch(none, ignored=0)"
        forwardOf().toString() shouldBe "Forward(arguments=0, files=0, links=0, token=false)"
        val effective = Effective(configuration, Policy(isForwarding = false))
        effective.isForwarding shouldBe false
        effective.toString() shouldBe "Effective(mode=Single, forwarding=false, schemes=0, bounds=${effective.bounds})"
        Effective(configuration, policy = null).isForwarding shouldBe true
    }
})
