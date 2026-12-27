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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.autostart

import com.davils.kiro.application.addon.autostart.fixture.FakeInspection
import com.davils.kiro.application.addon.autostart.fixture.FakePortal
import com.davils.kiro.application.addon.autostart.fixture.POLICY
import com.davils.kiro.application.addon.autostart.fixture.Plant
import com.davils.kiro.application.addon.autostart.fixture.USER
import com.davils.kiro.application.addon.autostart.fixture.control
import com.davils.kiro.application.addon.autostart.fixture.eventually
import com.davils.kiro.application.addon.autostart.fixture.scoped
import com.davils.kiro.application.addon.autostart.internal.LinuxPlatform
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val SANDBOX: String = "com.acme.Plant"

private const val FLATPAK_LAUNCHER: String = "/app/bin/plant"

private fun FakePortal.isLastAsked(isAutostart: Boolean): Boolean =
    requests.lastOrNull()?.get("autostart") == isAutostart

private val TIMEOUT: Duration = 500.milliseconds

private suspend fun <T> sandboxed(
    scope: CoroutineScope,
    portal: FakePortal,
    isBusThere: Boolean = true,
    timeout: Duration = TIMEOUT,
    block: suspend (Plant) -> T,
): T = DbusMock { call -> portal.answer(this, call) }.use { bus ->
    bus.start(scope)
    val environment = { name: String ->
        bus.environment(name).takeIf { isBusThere } ?: SANDBOX.takeIf { name == "FLATPAK_ID" }
    }
    val inspection = FakeInspection()
    val platform = LinuxPlatform(environment = environment, inspection = inspection, responseTimeout = timeout)
    block(Plant(inspection = inspection, platform = platform))
}

class PortalTest : FunSpec({
    test("in Flatpak the background portal is asked for the autostart with the command line and the reason") {
        scoped { scope ->
            val portal = FakePortal()
            portal.sender = ":9.9"
            sandboxed(scope, portal) { plant ->
                val application = plant.started(scope) {
                    launcher = FLATPAK_LAUNCHER
                    reason = "Keeps the shop in sync"
                }
                application.control.state.value shouldBe AutostartState.Disabled
                application.control.enable() shouldBe AutostartResult.Done
                application.control.state.value shouldBe AutostartState.Enabled
                val request = portal.requests.last()
                request["commandline"] shouldBe listOf(FLATPAK_LAUNCHER, "--kiro-autostart")
                request["reason"] shouldBe "Keeps the shop in sync"
                request["dbus-activatable"] shouldBe false
                application.control.disable() shouldBe AutostartResult.Done
                portal.requests.last()["autostart"] shouldBe false
                plant.read("autostart://plant.desktop").shouldBeNull()
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a user who denies or cancels leaves the autostart disabled by the user") {
        scoped { scope ->
            val portal = FakePortal()
            portal.isGranting = false
            sandboxed(scope, portal) { plant ->
                val application = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                application.control.enable() shouldBe AutostartResult.Done
                application.control.state.value shouldBe AutostartState.DisabledByUser
                portal.response = 1
                application.control.disable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
                application.control.enable() shouldBe AutostartResult.Done
                portal.response = 2
                application.control.disable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
                application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.Portal)
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a portal that refuses, does not answer or a response of another kind breaks the autostart") {
        scoped { scope ->
            val portal = FakePortal()
            sandboxed(scope, portal) { plant ->
                val application = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                portal.isRefusing = true
                application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
                portal.isRefusing = false
                portal.isAnswering = false
                application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
                application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.Portal)
                portal.isAnswering = true
                portal.response = 2
                application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a portal nobody has is unsupported, and one that is not needed is not asked") {
        scoped { scope ->
            val portal = FakePortal()
            portal.isMissing = true
            sandboxed(scope, portal) { plant ->
                val application = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                delay(TIMEOUT)
                application.control.state.value shouldBe AutostartState.Disabled
                application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.Unsupported)
                application.control.state.value shouldBe AutostartState.Unsupported(UnsupportedReason.NoPortal)
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a portal that was asked once is asked to end the autostart when nothing wants it anymore") {
        scoped { scope ->
            val portal = FakePortal()
            sandboxed(scope, portal) { plant ->
                plant.write(scope = scope, path = POLICY, text = "enabled: true")
                val first = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                eventually { first.control.state.value == AutostartState.Enabled }
                first.stop().isClean shouldBe true
                plant.write(scope = scope, path = POLICY, text = "{}")
                portal.isAnswering = false
                val second = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                eventually { portal.isLastAsked(isAutostart = false) }
                second.control.state.value shouldNotBe AutostartState.Disabled
                eventually { second.control.state.value == AutostartState.Broken(AutostartFailure.Portal) }
                second.stop().isClean shouldBe true
                portal.isAnswering = true
                val third = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                eventually { third.control.state.value == AutostartState.Disabled }
                third.stop().isClean shouldBe true
                val asked = portal.requests.size
                val fourth = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                fourth.control.state.value shouldBe AutostartState.Disabled
                delay(TIMEOUT)
                portal.requests.size shouldBe asked
                fourth.stop().isClean shouldBe true
            }
        }
    }

    test("a wish against the autostart is told to a portal nobody knows the answer of") {
        scoped { scope ->
            val portal = FakePortal()
            sandboxed(scope, portal) { plant ->
                plant.write(scope = scope, path = USER, text = "wish: false")
                val application = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                eventually { portal.isLastAsked(isAutostart = false) }
                eventually { application.control.state.value == AutostartState.Disabled }
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a session bus that leaves while the user is asked breaks the autostart") {
        scoped { scope ->
            val portal = FakePortal()
            portal.isLeaving = true
            sandboxed(scope = scope, portal = portal, timeout = 1.minutes) { plant ->
                val application = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                val result = withTimeout(10.seconds) { application.control.enable() }
                result shouldBe AutostartResult.Refused(AutostartRefusal.System)
                application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.Portal)
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a user who thinks about the question does not hold the start") {
        scoped { scope ->
            val portal = FakePortal()
            portal.isAnswering = false
            sandboxed(scope = scope, portal = portal, timeout = 1.minutes) { plant ->
                val application = withTimeout(10.seconds) {
                    plant.started(scope) {
                        launcher = FLATPAK_LAUNCHER
                        isEnabledByDefault = true
                    }
                }
                eventually { portal.requests.isNotEmpty() }
                application.stop().isClean shouldBe true
            }
        }
    }

    test("without a session bus or with a launcher of another system Flatpak cannot be asked") {
        scoped { scope ->
            sandboxed(scope, FakePortal(), isBusThere = false) { plant ->
                val application = plant.started(scope) { launcher = FLATPAK_LAUNCHER }
                application.control.state.value shouldBe AutostartState.Unsupported(UnsupportedReason.NoSessionBus)
                application.stop().isClean shouldBe true
            }
            sandboxed(scope, FakePortal()) { plant ->
                val application = plant.started(scope) { launcher = """C:\plant.exe""" }
                application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
                application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.InvalidLauncher)
                application.stop().isClean shouldBe true
            }
        }
    }
})
