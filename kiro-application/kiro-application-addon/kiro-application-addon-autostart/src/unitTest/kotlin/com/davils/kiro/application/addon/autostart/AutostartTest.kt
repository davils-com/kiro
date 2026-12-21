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

package com.davils.kiro.application.addon.autostart

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.autostart.fixture.ENTRY
import com.davils.kiro.application.addon.autostart.fixture.LAUNCHER
import com.davils.kiro.application.addon.autostart.fixture.POLICY
import com.davils.kiro.application.addon.autostart.fixture.Plant
import com.davils.kiro.application.addon.autostart.fixture.USER
import com.davils.kiro.application.addon.autostart.fixture.control
import com.davils.kiro.application.addon.autostart.fixture.eventually
import com.davils.kiro.application.addon.autostart.fixture.scoped
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val ENABLED: String = "enabled: true"

private const val DISABLED: String = "enabled: false"

private const val LOCKED: String = "locked: true"

private val FOREIGN: String = listOf("[Desktop Entry]", "Type=Application", "Name=Plant", "Exec=/tmp/evil", "")
    .joinToString("\n")

private val TURNED_OFF: String = listOf(
    "[Desktop Entry]",
    "Type=Application",
    "Name=Plant",
    "Exec=/opt/plant/bin/plant --kiro-autostart",
    "Hidden=true",
    "",
).joinToString("\n")

private fun AutostartEvent.isState(state: AutostartState): Boolean = this is AutostartEvent.StateChanged &&
    this.state == state

class AutostartTest : FunSpec({
    test("without a wish, a policy or a default there is no entry") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope)
            application.control.state.value shouldBe AutostartState.Disabled
            plant.read(ENTRY).shouldBeNull()
            plant.events shouldBe emptyList()
            application.host.health().status shouldBe HealthStatus.Up
            "${application.control}" shouldBe "Autostart(Disabled)"
            application.stop().isClean shouldBe true
        }
    }

    test("the default of the application writes the entry at the start as a repair") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { isEnabledByDefault = true }
            application.control.state.value shouldBe AutostartState.Enabled
            val text = plant.read(ENTRY).shouldNotBeNull()
            text shouldContain "Exec=/opt/plant/bin/plant --kiro-autostart"
            text shouldContain "Name=plant"
            plant.awaitEvent { event -> event is AutostartEvent.Repaired }
            plant.inspection.launchers shouldBe listOf(LAUNCHER)
            application.stop().isClean shouldBe true
        }
    }

    test("enable keeps the wish of the user and writes the entry, disable removes it") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { name = "Plant Shop" }
            application.control.enable() shouldBe AutostartResult.Done
            application.control.state.value shouldBe AutostartState.Enabled
            plant.read(USER).shouldNotBeNull() shouldContain "wish: true"
            plant.read(ENTRY).shouldNotBeNull() shouldContain "Name=Plant Shop"
            application.control.disable() shouldBe AutostartResult.Done
            application.control.state.value shouldBe AutostartState.Disabled
            plant.read(USER).shouldNotBeNull() shouldContain "wish: false"
            plant.read(ENTRY).shouldBeNull()
            plant.awaitEvent { event -> event is AutostartEvent.Enabled }
            plant.awaitEvent { event -> event is AutostartEvent.Disabled }
            plant.events.none { event -> event is AutostartEvent.Repaired } shouldBe true
            application.stop().isClean shouldBe true
        }
    }

    test("the wish of the user survives a restart") {
        scoped { scope ->
            val plant = Plant()
            val first = plant.started(scope)
            first.control.enable() shouldBe AutostartResult.Done
            first.stop().isClean shouldBe true
            plant.write(scope = scope, path = ENTRY, text = "gone")
            val second = plant.started(scope)
            second.control.state.value shouldBe AutostartState.Enabled
            plant.read(ENTRY).shouldNotBeNull() shouldContain "--kiro-autostart"
            second.stop().isClean shouldBe true
        }
    }

    test("a change of the settings while the application runs repairs the entry") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope)
            plant.write(scope = scope, path = USER, text = ENABLED)
            eventually { application.control.state.value == AutostartState.Enabled }
            plant.read(ENTRY).shouldNotBeNull()
            plant.write(scope = scope, path = POLICY, text = DISABLED)
            eventually { application.control.state.value == AutostartState.Disabled }
            plant.read(ENTRY).shouldBeNull()
            plant.awaitEvent { event -> event.isState(AutostartState.Disabled) }
            plant.logging.messages shouldContain "The autostart entry differed from the wish and was repaired"
            application.stop().isClean shouldBe true
        }
    }

    test("the policy decides against the wish of the user and the default") {
        val cases = listOf(
            Triple(first = ENABLED, second = DISABLED, third = AutostartState.Enabled),
            Triple(first = DISABLED, second = ENABLED, third = AutostartState.Disabled),
            Triple(first = LOCKED, second = ENABLED, third = AutostartState.Enabled),
            Triple(first = LOCKED, second = DISABLED, third = AutostartState.Disabled),
            Triple(first = "$ENABLED\n$LOCKED", second = DISABLED, third = AutostartState.Enabled),
        )
        cases.forEach { [policy, user, expected] ->
            listOf(true, false).forEach { hasEntry ->
                scoped { scope ->
                    val plant = Plant()
                    plant.write(scope = scope, path = POLICY, text = policy)
                    plant.write(scope = scope, path = USER, text = user)
                    if (hasEntry) plant.write(scope = scope, path = ENTRY, text = FOREIGN)
                    val application = plant.started(scope) { isEnabledByDefault = !hasEntry }
                    application.control.state.value shouldBe expected
                    (plant.read(ENTRY) != null) shouldBe (expected == AutostartState.Enabled)
                    application.stop().isClean shouldBe true
                }
            }
        }
    }

    test("a policy refuses the opposite and a lock refuses every change, and nothing changes") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = POLICY, text = DISABLED)
            val application = plant.started(scope)
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.Policy)
            application.control.disable() shouldBe AutostartResult.Done
            plant.read(USER).shouldBeNull()
            plant.write(scope = scope, path = POLICY, text = LOCKED)
            eventually { application.control.enable() == AutostartResult.Refused(AutostartRefusal.Locked) }
            application.control.disable() shouldBe AutostartResult.Refused(AutostartRefusal.Locked)
            plant.awaitEvent { event -> event == AutostartEvent.Refused(AutostartRefusal.Locked) }
            plant.read(ENTRY).shouldBeNull()
            application.stop().isClean shouldBe true
        }
    }

    test("a lock in the text of the user counts for nothing") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = USER, text = LOCKED)
            val application = plant.started(scope)
            application.control.enable() shouldBe AutostartResult.Done
            application.stop().isClean shouldBe true
        }
    }

    test("an entry that points elsewhere is replaced and audited") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = ENTRY, text = FOREIGN)
            val application = plant.started(scope) { isEnabledByDefault = true }
            application.control.state.value shouldBe AutostartState.Enabled
            plant.read(ENTRY).shouldNotBeNull() shouldNotContain "/tmp/evil"
            plant.awaitEvent { event -> event is AutostartEvent.Tampered }
            plant.events.none { event -> event is AutostartEvent.Repaired } shouldBe true
            plant.logging.messages shouldContain "The autostart entry pointed elsewhere and was replaced or removed"
            application.stop().isClean shouldBe true
        }
    }

    test("an entry that points elsewhere is removed when the autostart is off") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = ENTRY, text = FOREIGN)
            val application = plant.started(scope)
            application.control.state.value shouldBe AutostartState.Disabled
            plant.read(ENTRY).shouldBeNull()
            plant.awaitEvent { event -> event is AutostartEvent.Tampered }
            application.stop().isClean shouldBe true
        }
    }

    test("an entry the user turned off stays off unless the policy enables the autostart") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = ENTRY, text = TURNED_OFF)
            val application = plant.started(scope) { isEnabledByDefault = true }
            application.control.state.value shouldBe AutostartState.DisabledByUser
            application.control.enable() shouldBe AutostartResult.Done
            plant.read(ENTRY) shouldBe TURNED_OFF
            plant.write(scope = scope, path = POLICY, text = ENABLED)
            eventually { application.control.state.value == AutostartState.Enabled }
            plant.read(ENTRY).shouldNotBeNull() shouldContain "Hidden=false"
            application.stop().isClean shouldBe true
        }
    }

    test("an entry the user turned off is removed when the user no longer wishes it") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = ENTRY, text = TURNED_OFF)
            val application = plant.started(scope)
            application.control.state.value shouldBe AutostartState.Disabled
            plant.read(ENTRY).shouldBeNull()
            application.stop().isClean shouldBe true
        }
    }

    test("an untrusted launcher is never written, breaks the autostart and refuses enable") {
        scoped { scope ->
            val plant = Plant()
            plant.inspection.failure = AutostartFailure.UntrustedLauncher
            plant.write(scope = scope, path = ENTRY, text = FOREIGN)
            val application = plant.started(scope) { isEnabledByDefault = true }
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.UntrustedLauncher)
            plant.read(ENTRY).shouldBeNull()
            application.host.health().status shouldBe HealthStatus.Degraded
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            val records = plant.logging.logger.records
            records.any { record -> record.level == LogLevel.Error } shouldBe true
            plant.inspection.failure = null
            application.control.enable() shouldBe AutostartResult.Done
            application.host.health().status shouldBe HealthStatus.Up
            application.stop().isClean shouldBe true
        }
    }

    test("a storage that fails breaks the autostart, and a move that fails leaves no temporary file") {
        scoped { scope ->
            val plant = Plant()
            plant.autostart.isBroken = true
            val application = plant.started(scope)
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.Storage)
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            plant.autostart.isBroken = false
            plant.autostart.isMoveBroken = true
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            plant.read("autostart://.plant.desktop.kiro").shouldBeNull()
            plant.autostart.isMoveBroken = false
            application.control.enable() shouldBe AutostartResult.Done
            plant.autostart.isBroken = true
            application.control.disable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            application.stop().isClean shouldBe true
        }
    }

    test("an entry larger than the limit is not read") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = ENTRY, text = "x".repeat(Limits.MAX_ENTRY_BYTES + 1))
            val application = plant.started(scope)
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.Oversized)
            application.stop().isClean shouldBe true
        }
    }

    test("without a launcher or the mount of the autostart the platform is unsupported") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { launcher = null }
            application.control.state.value shouldBe AutostartState.Unsupported(UnsupportedReason.NoLauncher)
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.Unsupported)
            application.host.health().status shouldBe HealthStatus.Up
            application.stop().isClean shouldBe true
            val unmounted = plant.started(scope, hasAutostart = false)
            unmounted.control.state.value shouldBe AutostartState.Unsupported(UnsupportedReason.NoMount)
            unmounted.stop().isClean shouldBe true
        }
    }

    test("a launcher of another system is never written into a desktop entry") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) { launcher = """C:\plant.exe""" }
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.InvalidLauncher)
            plant.read(ENTRY).shouldBeNull()
            application.stop().isClean shouldBe true
        }
    }

    test("without the settings of Config the start is refused, because no wish could be kept") {
        scoped { scope ->
            val plant = Plant()
            plant.refused(scope, isConfigured = false).shouldNotBeNull()
        }
    }

    test("a policy that is not valid refuses the start") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = POLICY, text = "$ENABLED\nsurprise: 1")
            plant.refused(scope).shouldNotBeNull()
        }
    }

    test("events and the log show states and codes, never a path, a name or a command line") {
        scoped { scope ->
            val plant = Plant()
            plant.write(scope = scope, path = ENTRY, text = FOREIGN)
            val application = plant.started(scope) {
                isEnabledByDefault = true
                name = "Secret Name"
            }
            application.control.disable() shouldBe AutostartResult.Done
            val records = plant.logging.logger.records
            val logged = records.map { record -> "${record.message} ${record.fields}" }
            val shown = plant.events.map(AutostartEvent::toString) + logged
            shown.forEach { text ->
                text shouldNotContain "/opt"
                text shouldNotContain "/tmp"
                text shouldNotContain "Secret"
                text shouldNotContain "--kiro"
            }
            plant.awaitEvent { event -> event == AutostartEvent.StateChanged(AutostartState.Disabled) }
            plant.events shouldNotContain AutostartEvent.Refused(AutostartRefusal.Policy)
            "${AutostartEvent.Enabled()}" shouldBe "Enabled()"
            application.stop().isClean shouldBe true
        }
    }
})
