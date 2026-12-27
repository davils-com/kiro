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
import com.davils.kiro.application.addon.autostart.fixture.POLICY
import com.davils.kiro.application.addon.autostart.fixture.Plant
import com.davils.kiro.application.addon.autostart.fixture.control
import com.davils.kiro.application.addon.autostart.fixture.scoped
import com.davils.kiro.application.addon.autostart.internal.MacosPlatform
import com.davils.kiro.platform.foreign.macos.FakeLoginItems
import com.davils.kiro.platform.foreign.macos.LoginItemStatus
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val AGENT: String = "autostart://com.acme.plant.plist"

private const val APP: String = "com.acme.plant"

private fun plantOn(items: FakeLoginItems): Plant {
    val inspection = FakeInspection()
    return Plant(inspection = inspection, platform = MacosPlatform(items = items, inspection = inspection))
}

class MacosTest : FunSpec({
    test("a signed bundle becomes a login item through SMAppService, checked by the path of the bundle") {
        scoped { scope ->
            val items = FakeLoginItems()
            val plant = plantOn(items)
            val application = plant.started(scope) { launcher = null }
            application.control.enable() shouldBe AutostartResult.Done
            items.registered shouldBe 1
            application.control.state.value shouldBe AutostartState.Enabled
            plant.inspection.launchers shouldBe listOf("/Applications/Plant.app")
            application.control.disable() shouldBe AutostartResult.Done
            items.unregistered shouldBe 1
            application.control.state.value shouldBe AutostartState.Disabled
            application.stop().isClean shouldBe true
        }
    }

    test("a login item that waits for the approval of the user says so") {
        scoped { scope ->
            val items = FakeLoginItems()
            items.isApprovalRequired = true
            val application = plantOn(items).started(scope) { isEnabledByDefault = true }
            application.control.state.value shouldBe AutostartState.AwaitingApproval
            application.control.enable() shouldBe AutostartResult.Done
            application.control.disable() shouldBe AutostartResult.Done
            items.current shouldBe LoginItemStatus.NotRegistered
            application.stop().isClean shouldBe true
        }
    }

    test("SMAppService that refuses breaks the autostart") {
        scoped { scope ->
            val items = FakeLoginItems()
            items.isRefusing = true
            val application = plantOn(items).started(scope)
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.ServiceManagement)
            items.current = LoginItemStatus.Enabled
            application.control.disable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            application.stop().isClean shouldBe true
        }
    }

    test("without a bundle or below macOS 13 a launch agent is written through the file system") {
        listOf(FakeLoginItems(bundlePath = null), FakeLoginItems(current = null)).forEach { items ->
            scoped { scope ->
                val plant = plantOn(items)
                val application = plant.started(scope) { appId = APP }
                application.control.enable() shouldBe AutostartResult.Done
                val text = plant.read(AGENT).shouldNotBeNull()
                text shouldContain "<string>com.acme.plant</string>"
                text shouldContain "<string>/opt/plant/bin/plant</string>"
                text shouldContain "<string>--kiro-autostart</string>"
                text shouldContain "<key>RunAtLoad</key>"
                items.registered shouldBe 0
                application.control.disable() shouldBe AutostartResult.Done
                plant.read(AGENT).shouldBeNull()
                application.stop().isClean shouldBe true
            }
        }
    }

    test("the login item takes the place of a launch agent, and the other way round") {
        scoped { scope ->
            val items = FakeLoginItems(current = null)
            val plant = plantOn(items)
            val first = plant.started(scope) { appId = APP }
            first.control.enable() shouldBe AutostartResult.Done
            plant.read(AGENT).shouldNotBeNull()
            first.stop().isClean shouldBe true
            items.current = LoginItemStatus.NotRegistered
            val second = plant.started(scope) { appId = APP }
            second.control.state.value shouldBe AutostartState.Enabled
            items.current shouldBe LoginItemStatus.Enabled
            plant.read(AGENT).shouldBeNull()
            plant.awaitEvent { event -> event is AutostartEvent.Repaired }
            second.stop().isClean shouldBe true
            items.bundlePath = null
            val third = plant.started(scope) { appId = APP }
            third.control.state.value shouldBe AutostartState.Enabled
            items.current shouldBe LoginItemStatus.NotRegistered
            plant.read(AGENT).shouldNotBeNull()
            third.stop().isClean shouldBe true
        }
    }

    test("turning the autostart off removes the launch agent and the login item") {
        listOf("enabled: false", null).forEach { policy ->
            listOf("/Applications/Plant.app", null).forEach { bundle ->
                scoped { scope ->
                    val items = FakeLoginItems(current = null)
                    val plant = plantOn(items)
                    val first = plant.started(scope) { appId = APP }
                    first.control.enable() shouldBe AutostartResult.Done
                    first.stop().isClean shouldBe true
                    items.current = LoginItemStatus.Enabled
                    items.bundlePath = bundle
                    policy?.let { text -> plant.write(scope = scope, path = POLICY, text = text) }
                    val second = plant.started(scope) { appId = APP }
                    second.control.disable() shouldBe AutostartResult.Done
                    second.control.state.value shouldBe AutostartState.Disabled
                    items.current shouldBe LoginItemStatus.NotRegistered
                    plant.read(AGENT).shouldBeNull()
                    second.stop().isClean shouldBe true
                }
            }
        }
    }

    test("a login item that macOS does not remove for the launch agent breaks the autostart") {
        scoped { scope ->
            val items = FakeLoginItems(bundlePath = null, current = LoginItemStatus.Enabled)
            items.isRefusing = true
            val application = plantOn(items).started(scope) {
                appId = APP
                isEnabledByDefault = true
            }
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.ServiceManagement)
            application.stop().isClean shouldBe true
        }
    }

    test("a login item without a launch agent that could take its place is kept or removed as wished") {
        scoped { scope ->
            val items = FakeLoginItems(bundlePath = null, current = LoginItemStatus.Enabled)
            val plant = plantOn(items)
            val wanted = plant.started(scope) {
                launcher = null
                isEnabledByDefault = true
            }
            wanted.control.state.value shouldBe AutostartState.Enabled
            wanted.control.disable() shouldBe AutostartResult.Done
            items.current shouldBe LoginItemStatus.NotRegistered
            wanted.stop().isClean shouldBe true
        }
    }

    test("a launch agent that points elsewhere is removed and audited next to a login item") {
        scoped { scope ->
            val items = FakeLoginItems()
            val plant = plantOn(items)
            plant.write(scope = scope, path = AGENT, text = "<plist/>")
            val application = plant.started(scope) { appId = APP }
            application.control.state.value shouldBe AutostartState.Disabled
            plant.read(AGENT).shouldBeNull()
            plant.awaitEvent { event -> event is AutostartEvent.Tampered }
            application.stop().isClean shouldBe true
        }
    }

    test("a launch agent needs a launcher and the mount of the autostart") {
        scoped { scope ->
            val plant = plantOn(FakeLoginItems(bundlePath = null))
            val application = plant.started(scope) { launcher = null }
            application.control.state.value shouldBe AutostartState.Unsupported(UnsupportedReason.NoLauncher)
            application.stop().isClean shouldBe true
            val unmounted = plant.started(scope, hasAutostart = false)
            unmounted.control.state.value shouldBe AutostartState.Unsupported(UnsupportedReason.NoMount)
            unmounted.stop().isClean shouldBe true
        }
    }
})
