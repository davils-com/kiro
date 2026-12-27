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
import com.davils.kiro.application.addon.autostart.internal.RunKeyEntry
import com.davils.kiro.application.addon.autostart.internal.WindowsPlatform
import com.davils.kiro.platform.foreign.windows.FakePackageIdentity
import com.davils.kiro.platform.foreign.windows.FakeRegistry
import com.davils.kiro.platform.foreign.windows.Registry
import com.davils.kiro.platform.foreign.windows.RegistryRoot
import com.davils.kiro.platform.foreign.windows.RegistryValue
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val WINDOWS_LAUNCHER: String = """C:\Program Files\Plant\plant.exe"""

private const val COMMAND: String = """"C:\Program Files\Plant\plant.exe" --kiro-autostart"""

private const val NAME: String = "com.acme.plant"

private val TurnedOff: RegistryValue = RegistryValue.Binary(byteArrayOf(3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))

private fun FakeRegistry.run(): RegistryValue? =
    read(root = RegistryRoot.CurrentUser, key = RunKeyEntry.RUN, name = NAME)

private fun FakeRegistry.approval(): RegistryValue? =
    read(root = RegistryRoot.CurrentUser, key = RunKeyEntry.APPROVED, name = NAME)

private fun FakeRegistry.user(key: String, value: RegistryValue) {
    put(root = RegistryRoot.CurrentUser, key = key, name = NAME, value = value)
}

private fun FakeRegistry.machine(value: RegistryValue) {
    put(root = RegistryRoot.LocalMachine, key = RunKeyEntry.RUN, name = NAME, value = value)
}

private fun plantOn(
    registry: Registry? = FakeRegistry(),
    packages: FakePackageIdentity = FakePackageIdentity(),
): Plant {
    val inspection = FakeInspection()
    val platform = WindowsPlatform(registry = registry, packages = packages, inspection = inspection)
    return Plant(inspection = inspection, platform = platform)
}

class WindowsTest : FunSpec({
    test("the Run key of the user holds the quoted launcher with the marker of the autostart") {
        scoped { scope ->
            val registry = FakeRegistry()
            val application = plantOn(registry).started(scope) {
                launcher = WINDOWS_LAUNCHER
                appId = NAME
            }
            application.control.enable() shouldBe AutostartResult.Done
            registry.run() shouldBe RegistryValue.Text(COMMAND)
            application.control.disable() shouldBe AutostartResult.Done
            registry.run() shouldBe null
            application.stop().isClean shouldBe true
        }
    }

    test("an entry the user turned off in the Task Manager stays off unless the policy enables the autostart") {
        scoped { scope ->
            val registry = FakeRegistry()
            registry.user(key = RunKeyEntry.RUN, value = RegistryValue.Text(COMMAND))
            registry.user(key = RunKeyEntry.APPROVED, value = TurnedOff)
            val plant = plantOn(registry)
            val application = plant.started(scope) {
                launcher = WINDOWS_LAUNCHER
                appId = NAME
                isEnabledByDefault = true
            }
            application.control.state.value shouldBe AutostartState.DisabledByUser
            application.stop().isClean shouldBe true
            plant.write(scope = scope, path = POLICY, text = "enabled: true")
            val forced = plant.started(scope) {
                launcher = WINDOWS_LAUNCHER
                appId = NAME
            }
            forced.control.state.value shouldBe AutostartState.Enabled
            registry.approval() shouldBe null
            forced.stop().isClean shouldBe true
        }
    }

    test("an entry the user turned off stays off when the launcher moved") {
        scoped { scope ->
            val registry = FakeRegistry()
            registry.user(key = RunKeyEntry.RUN, value = RegistryValue.Text("""C:\Old\plant.exe --kiro-autostart"""))
            registry.user(key = RunKeyEntry.APPROVED, value = TurnedOff)
            val application = plantOn(registry).started(scope) {
                launcher = WINDOWS_LAUNCHER
                appId = NAME
                isEnabledByDefault = true
            }
            application.control.state.value shouldBe AutostartState.DisabledByUser
            registry.approval() shouldBe TurnedOff
            application.stop().isClean shouldBe true
        }
    }

    test("an approval with an even first byte is enabled") {
        scoped { scope ->
            val registry = FakeRegistry()
            registry.user(key = RunKeyEntry.RUN, value = RegistryValue.Text(COMMAND))
            val approved = RegistryValue.Binary(byteArrayOf(2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
            registry.user(key = RunKeyEntry.APPROVED, value = approved)
            val application = plantOn(registry).started(scope) {
                launcher = WINDOWS_LAUNCHER
                appId = NAME
                isEnabledByDefault = true
            }
            application.control.state.value shouldBe AutostartState.Enabled
            application.stop().isClean shouldBe true
        }
    }

    test("a value below the local machine is managed and refuses every change") {
        scoped { scope ->
            val registry = FakeRegistry()
            registry.machine(value = RegistryValue.Text(COMMAND))
            val application = plantOn(registry).started(scope) {
                launcher = WINDOWS_LAUNCHER
                appId = NAME
            }
            application.control.state.value shouldBe AutostartState.Managed
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.Policy)
            registry.run() shouldBe null
            application.stop().isClean shouldBe true
        }
    }

    test("a value that starts another program is replaced and audited") {
        scoped { scope ->
            val registry = FakeRegistry()
            registry.user(key = RunKeyEntry.RUN, value = RegistryValue.Text("""C:\evil.exe"""))
            val plant = plantOn(registry)
            val application = plant.started(scope) {
                launcher = WINDOWS_LAUNCHER
                appId = NAME
                isEnabledByDefault = true
            }
            registry.run() shouldBe RegistryValue.Text(COMMAND)
            plant.awaitEvent { event -> event is AutostartEvent.Tampered }
            application.stop().isClean shouldBe true
        }
    }

    test("a value no application of Kiro writes is replaced or removed and audited") {
        listOf("enabled: true", "enabled: false").forEach { policy ->
            scoped { scope ->
                val registry = FakeRegistry()
                registry.user(key = RunKeyEntry.RUN, value = RegistryValue.Unreadable)
                val plant = plantOn(registry)
                plant.write(scope = scope, path = POLICY, text = policy)
                val application = plant.started(scope) {
                    launcher = WINDOWS_LAUNCHER
                    appId = NAME
                }
                registry.run() shouldBe RegistryValue.Text(COMMAND).takeIf { "true" in policy }
                plant.awaitEvent { event -> event is AutostartEvent.Tampered }
                application.stop().isClean shouldBe true
            }
        }
    }

    test("a launcher of another system is never written") {
        scoped { scope ->
            val registry = FakeRegistry()
            val application = plantOn(registry).started(scope) { appId = NAME }
            application.control.enable() shouldBe AutostartResult.Refused(AutostartRefusal.System)
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.InvalidLauncher)
            registry.run() shouldBe null
            application.stop().isClean shouldBe true
        }
    }

    test("a registry that refuses breaks the autostart") {
        scoped { scope ->
            val registry = FakeRegistry()
            registry.isRefusing = true
            val application = plantOn(registry).started(scope) { launcher = WINDOWS_LAUNCHER }
            application.control.state.value shouldBe AutostartState.Broken(AutostartFailure.Registry)
            application.stop().isClean shouldBe true
        }
    }

    test("a package, an unknown identity, a JVM without native access and no launcher are unsupported") {
        scoped { scope ->
            val cases = listOf(
                plantOn(packages = FakePackageIdentity(hasIdentity = true)) to UnsupportedReason.Package,
                plantOn(packages = FakePackageIdentity(hasIdentity = null)) to UnsupportedReason.Package,
                plantOn(registry = null) to UnsupportedReason.NativeAccess,
            )
            cases.forEach { [plant, reason] ->
                val application = plant.started(scope) { launcher = WINDOWS_LAUNCHER }
                application.control.state.value shouldBe AutostartState.Unsupported(reason)
                application.stop().isClean shouldBe true
            }
            val unlaunched = plantOn().started(scope) { launcher = null }
            unlaunched.control.state.value shouldBe AutostartState.Unsupported(UnsupportedReason.NoLauncher)
            unlaunched.stop().isClean shouldBe true
        }
    }
})
