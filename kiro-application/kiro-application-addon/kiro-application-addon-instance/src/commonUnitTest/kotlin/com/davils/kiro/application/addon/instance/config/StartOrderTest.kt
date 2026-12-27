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
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.instance.Instance
import com.davils.kiro.application.addon.instance.config.internal.ForwardingSetting
import com.davils.kiro.application.addon.instance.config.internal.instanceConfiguration
import com.davils.kiro.application.addon.instance.fixture.EARLIER
import com.davils.kiro.application.addon.instance.fixture.LINK
import com.davils.kiro.application.addon.instance.fixture.Plant
import com.davils.kiro.application.addon.instance.fixture.Recorder
import com.davils.kiro.application.addon.instance.fixture.Server
import com.davils.kiro.application.addon.instance.fixture.earlierOf
import com.davils.kiro.application.addon.instance.fixture.instance
import com.davils.kiro.application.addon.instance.fixture.scoped
import com.davils.kiro.application.addon.instance.fixture.yaml
import com.davils.konfig.core.configuration
import com.davils.konfig.core.policy.OnUnknown
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration

private const val FLAT: String = "config://server.yaml"

private const val FOLDED: String = "config://server/server.yaml"

private const val STAGING: String = "staging"

private const val DISABLED: String = "forwarding: disabled"

private const val INVALID: String = "unknown: true"

private val SERVER = configuration<Server>("server") {
    policies { onUnknown = OnUnknown.Fail }
}

private fun ConfigBuilder.staged() {
    configuration(SERVER)
    profiles(STAGING) { active(STAGING) }
}

class StartOrderTest : FunSpec({
    test("starts right after the file system and before Config and the addons installed after it") {
        scoped { scope ->
            val plant = Plant()
            plant.later = listOf(earlierOf(stop = Duration.ZERO))
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val ours = setOf(FileSystem.id, Instance.id, Config.id, AddonId(EARLIER))
            val installed = first.host.addons.installed
            val order = installed.filter { id -> id in ours }
            order.take(2) shouldBe listOf(FileSystem.id, Instance.id)
            first.stop().isClean shouldBe true
        }
    }

    test("a later start hands over before Config reads or moves a text of the application") {
        scoped { scope ->
            val plant = Plant()
            val leading = Recorder()
            val first = plant.application(scope, leading)
            first.start().getOrNull() shouldBe HostOutcome.Running
            val text = yaml("host: plant")
            plant.write(scope = scope, path = FLAT, text = text)
            plant.configure = ConfigBuilder::staged
            val second = plant.application(scope, arguments = listOf(LINK))
            val outcome = second.start().getOrNull()
            outcome.shouldBeInstanceOf<HostOutcome.Concluded>()
            leading.awaitActivations(2).last().links shouldBe listOf(LINK)
            plant.read(scope, FLAT) shouldBe text
            plant.read(scope, FOLDED) shouldBe null
            val _ = second.stop()
            first.stop().isClean shouldBe true
        }
    }

    test("the settings hold at the place of a profile, for the active profile and at the former place") {
        listOf(
            "policy://instance/instance.yaml",
            "policy://instance/instance.$STAGING.yaml",
            "config://instance.yaml",
            "config://instance/instance.yaml",
        ).forEach { place ->
            scoped { scope ->
                val plant = Plant()
                plant.configure = ConfigBuilder::staged
                plant.write(scope = scope, path = place, text = yaml(DISABLED))
                val first = plant.application(scope)
                first.start().getOrNull() shouldBe HostOutcome.Running
                first.instance.isForwarding shouldBe false
                val configs = first.host.addons.find(Config)
                val config = configs?.find(instanceConfiguration)
                val settings = config.shouldNotBeNull().value
                settings.value.forwarding shouldBe ForwardingSetting.Disabled
                first.host.health().status shouldBe HealthStatus.Up
                first.stop().isClean shouldBe true
            }
        }
    }

    test("the policy holds at the place of the other kind, and two that differ refuse the start") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = "policy://instance/instance.yaml", text = yaml(DISABLED))
            val first = plant.application(scope)
            first.start().getOrNull() shouldBe HostOutcome.Running
            first.instance.isForwarding shouldBe false
            first.stop().isClean shouldBe true
            plant.policy(scope, "forwarding: enabled")
            val second = plant.application(scope)
            val failure = second.start().failureOrNull()
            failure.shouldNotBeNull()
            val _ = second.stop()
        }
    }

    test("refuses the start when its own settings are not valid, whoever wrote them") {
        listOf("policy://instance.yaml", "config://instance.yaml", "system://instance.yaml").forEach { place ->
            scoped { scope ->
                val plant = Plant()
                plant.write(scope = scope, path = place, text = yaml(INVALID))
                val application = plant.application(scope)
                val failure = application.start().failureOrNull()
                failure.shouldNotBeNull()
                val _ = application.stop()
            }
        }
    }
})
