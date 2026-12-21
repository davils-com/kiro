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

package com.davils.kiro.application.addon.instance.config

import com.davils.kaddon.core.HostOutcome
import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.InstanceMode
import com.davils.kiro.application.addon.instance.InstanceRole
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.addon.instance.config.internal.ForwardingSetting
import com.davils.kiro.application.addon.instance.config.internal.InstanceSettings
import com.davils.kiro.application.addon.instance.config.internal.LimitSettings
import com.davils.kiro.application.addon.instance.config.internal.ModeSetting
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.SCHEME
import com.davils.kiro.application.addon.instance.fixture.forwardOf
import com.davils.kiro.application.addon.instance.fixture.handed
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.scoped
import com.davils.kiro.application.addon.instance.fixture.yaml
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val LIMITS: String = "limits:"

private const val LONG_PATH: Int = 2_000

class InstanceConfigurationsTest : FunSpec({
    test("the policy mode multiple elects nothing and lets every start run") {
        scoped { scope ->
            val plant = Plant()
            plant.policy(scope, "mode: multiple")
            val leading = Recorder()
            val first = plant.application(scope, leading, arguments = listOf(LINK))
            first.start().getOrNull() shouldBe HostOutcome.Running
            val second = plant.application(scope)
            second.start().getOrNull() shouldBe HostOutcome.Running
            first.instance.mode shouldBe InstanceMode.Multiple
            second.instance.role shouldBe InstanceRole.Primary
            second.instance.isForwarding shouldBe false
            leading.awaitActivations(1).first().links shouldBe listOf(LINK)
            plant.logging.messages shouldContain "The application may run more than once, so no instance is elected"
            second.stop().isClean shouldBe true
            first.stop().isClean shouldBe true
        }
    }

    test("the policy mode single wins over an application that may run more than once") {
        scoped { scope ->
            val plant = Plant()
            plant.policy(scope, "mode: single")
            val first = plant.application(scope) { mode = InstanceMode.Multiple }
            first.start().getOrNull() shouldBe HostOutcome.Running
            first.instance.mode shouldBe InstanceMode.Single
            first.instance.isForwarding shouldBe true
            first.stop().isClean shouldBe true
        }
    }

    test("the policy keeps only the schemes it names") {
        scoped { scope ->
            val plant = Plant()
            plant.policy(scope, "schemes: [$SCHEME]")
            val first = plant.application(scope) { schemes("other") }
            first.start().getOrNull() shouldBe HostOutcome.Running
            first.instance.schemes shouldBe setOf(SCHEME)
            plant.raw(scope).handed(forwardOf(links = listOf("other://x"))) shouldBe ForwardRejection.DisallowedScheme
            plant.raw(scope).handed(forwardOf(links = listOf(LINK))) shouldBe null
            first.stop().isClean shouldBe true
        }
    }

    test("disabled forwarding opens no server and ends a later start without handing over") {
        scoped { scope ->
            val plant = Plant()
            plant.policy(scope, "forwarding: disabled")
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            first.instance.isForwarding shouldBe false
            val second = plant.application(scope, arguments = listOf(LINK))
            val outcome = second.start().getOrNull()
            val concluded = outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            concluded.reason shouldBe "instance.duplicate"
            plant.logging.messages shouldContain
                "The settings disabled forwarding, so later starts end without handing over"
            second.stop().isClean shouldBe true
            first.stop().isClean shouldBe true
        }
    }

    test("the policy makes a limit stricter") {
        scoped { scope ->
            val plant = Plant()
            plant.policy(scope, LIMITS, "  links: 1", "  frameBytes: 1024")
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            plant.raw(scope).handed(forwardOf(links = listOf(LINK, LINK))) shouldBe ForwardRejection.TooLarge
            plant.raw(scope).handed(forwardOf(links = listOf("$LINK/" + "x".repeat(LONG_PATH)))) shouldBe
                ForwardRejection.TooLarge
            first.stop().isClean shouldBe true
        }
    }

    test("refuses the start when the policy is not valid") {
        scoped { scope ->
            listOf(
                yaml(LIMITS, "  links: 17"),
                yaml(LIMITS, "  frameBytes: 10"),
                yaml("schemes: [Bad_Scheme]"),
                yaml("schemes: [${List(Limits.MAX_SCHEMES + 1) { index -> "s$index" }.joinToString()}]"),
                yaml("mode: twice"),
                yaml("unknown: true"),
            ).forEach { text ->
                val plant = Plant()
                plant.write(scope = scope, path = "policy://instance.yaml", text = text)
                val application = plant.application(scope)
                val outcome = application.start()
                outcome.failureOrNull().shouldNotBeNull()
                val _ = application.stop()
            }
        }
    }

    test("shows the settings without their values") {
        val settings = InstanceSettings(
            mode = ModeSetting.Single,
            forwarding = ForwardingSetting.Disabled,
            schemes = listOf(SCHEME),
        )
        settings.toString() shouldBe "InstanceSettings(mode=Single, forwarding=Disabled, schemes=1, limits=" +
            "LimitSettings(frameBytes=65536, arguments=256, files=64, links=16, forwardsPerSecond=10))"
        InstanceSettings().toString() shouldBe "InstanceSettings(mode=none, forwarding=none, schemes=none, limits=" +
            "${LimitSettings()})"
        settings shouldBe InstanceSettings(ModeSetting.Single, ForwardingSetting.Disabled, listOf(SCHEME))
        settings.hashCode() shouldBe InstanceSettings(ModeSetting.Single, ForwardingSetting.Disabled, listOf(SCHEME))
            .hashCode()
        settings shouldNotBe InstanceSettings()
        LimitSettings(links = 1) shouldNotBe LimitSettings()
        LimitSettings().hashCode() shouldBe LimitSettings().hashCode()
        DEFAULT_ENVIRONMENT_PREFIX shouldBe "INSTANCE"
    }
})
