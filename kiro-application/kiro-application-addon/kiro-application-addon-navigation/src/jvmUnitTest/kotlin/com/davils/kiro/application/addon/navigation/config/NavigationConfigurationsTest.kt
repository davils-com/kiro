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

package com.davils.kiro.application.addon.navigation.config

import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.create
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.find
import com.davils.katalog.files.readText
import com.davils.katalog.files.realPath
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.addon.navigation.appearance.ContrastMode
import com.davils.kiro.application.addon.navigation.appearance.MotionMode
import com.davils.kiro.application.addon.navigation.config.fixture.Home
import com.davils.kiro.application.addon.navigation.config.fixture.Main
import com.davils.kiro.application.addon.navigation.config.fixture.scoped
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.testing.testApplication
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.TestConfiguration
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.single
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

private const val TEXT: String = "appearance.yaml"

private const val BROKEN: String = "mode: [\n"

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private val disk: Disk = diskOn()

private suspend fun TestConfiguration.folder(): DiskDirectory {
    val folder = disk.temp.directory("kiro-${Uuid.random()}")
    folder.create { ownerOnly() }
    afterSpec { val _ = folder.deleteRecursively() }
    return folder
}

private suspend fun DiskDirectory.host(): HostPath = HostPath.parse("${realPath()}")

private suspend fun started(
    scope: CoroutineScope,
    root: DiskDirectory,
    shared: DiskDirectory? = null,
    describe: ConfigBuilder.() -> Unit,
): Application {
    val place = root.host()
    val enforced = shared?.host()
    val application = testApplication(scope) {
        kaddon {
            install(Navigation) {
                windows(Main)
                destinations(Home)
            }
            install(FileSystem) {
                changeablePolicy = ChangeablePolicy.Warn
                directories(shared = enforced) { portableRoot = place }
            }
            install(Config, configure = describe)
        }
    }
    application.start().failureOrNull() shouldBe null
    return application
}

private val Application.router: Router get() = checkNotNull(host.addons.find(Navigation))

private val Application.appearance: AppearanceState get() = router.appearance

private suspend fun DiskDirectory.text(name: String): DiskFile = find("**/$name").single()

private suspend fun DiskDirectory.config(): DiskDirectory {
    val found = walk { include("**/config") }.single()
    return disk.directory(found.path)
}

class NavigationConfigurationsTest : FunSpec({
    context("the appearance") {
        test("is written to its text, kept for the next start and follows the text") {
            val root = folder()
            scoped { scope ->
                val first = started(scope, root) { appearance(defaults = Appearance(textScale = 1.5f)) }
                first.appearance.value.value shouldBe Appearance(textScale = 1.5f)
                first.appearance.change { shown -> shown.copy(mode = ColorMode.Dark) } shouldBe true
                eventually(5.seconds) { first.appearance.value.value.mode shouldBe ColorMode.Dark }
                val _ = first.stop()
                root.text(TEXT).readText() shouldContain "mode: dark"
                val second = started(scope, root) { appearance() }
                eventually(5.seconds) { second.appearance.value.value.mode shouldBe ColorMode.Dark }
                root.text(TEXT).write("mode: light\ncontrast: high\nmotion: reduced")
                eventually(20.seconds) {
                    second.appearance.value.value shouldBe Appearance(
                        mode = ColorMode.Light,
                        contrast = ContrastMode.High,
                        motion = MotionMode.Reduced,
                    )
                }
                val _ = second.stop()
            }
        }

        test("falls back to its defaults while its text is broken, and keeps the text") {
            val root = folder()
            scoped { scope ->
                val preparing = started(scope, root) {}
                val _ = preparing.stop()
                val text = root.config().file(TEXT)
                listOf(BROKEN, "textScale: 9").forEach { content ->
                    text.write(content)
                    val application = started(scope, root) { appearance() }
                    application.appearance.value.value shouldBe Appearance()
                    application.host.health().status shouldBe HealthStatus.Degraded
                    application.appearance.change { shown -> shown.copy(mode = ColorMode.Dark) } shouldBe false
                    val _ = application.stop()
                    text.readText() shouldBe content
                }
            }
        }

        test("cannot be changed where an administrator enforces it") {
            val shared = folder().directory("studio")
            val policy = shared.directory("policy")
            policy.file(TEXT).write("mode: dark\ncontrast: high") { createParents() }
            scoped { scope ->
                val application = started(scope, folder(), shared) { appearance() }
                val enforced = AppearanceEnforcement(isModeEnforced = true, isContrastEnforced = true)
                eventually(5.seconds) { application.appearance.enforcement.value shouldBe enforced }
                application.appearance.value.value.mode shouldBe ColorMode.Dark
                application.appearance.change { shown -> shown.copy(mode = ColorMode.Light) } shouldBe false
                application.appearance.change { shown -> shown.copy(motion = MotionMode.Reduced) } shouldBe true
                val _ = application.stop()
            }
        }

        test("is forgotten without the block, and the router keeps it until then") {
            scoped { scope ->
                val application = started(scope, folder()) {}
                application.appearance.change { shown -> shown.copy(mode = ColorMode.Dark) } shouldBe true
                eventually(5.seconds) { application.appearance.value.value.mode shouldBe ColorMode.Dark }
                application.appearance.enforcement.value shouldBe AppearanceEnforcement()
                val _ = application.stop()
            }
        }
    }

    context("the windows") {
        test("are open again after the next start") {
            val root = folder()
            scoped { scope ->
                val first = started(scope, root) { windows() }
                eventually(5.seconds) { first.router.windows.windows.value shouldHaveSize 1 }
                val opened = first.router.windows.open(Main)
                opened.isSuccess shouldBe true
                val _ = first.stop()
                root.text("windows.snapshot").readText() shouldContain "main"
                val second = started(scope, root) { windows() }
                eventually(5.seconds) { second.router.windows.windows.value shouldHaveSize 2 }
                val _ = second.stop()
            }
        }
    }

    test("the settings show what a text holds") {
        val settings = AppearanceSettings(mode = AppearanceSettings.Mode.Dark)
        settings shouldBe AppearanceSettings(mode = AppearanceSettings.Mode.Dark)
        settings.hashCode() shouldBe AppearanceSettings(mode = AppearanceSettings.Mode.Dark).hashCode()
        "$settings" shouldBe "AppearanceSettings(mode=Dark, textScale=1.0, contrast=System, motion=System)"
    }
})
