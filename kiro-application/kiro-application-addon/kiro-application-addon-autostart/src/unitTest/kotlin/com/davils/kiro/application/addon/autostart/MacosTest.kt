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
                val application = plant.started(scope) { appId = "com.acme.plant" }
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
