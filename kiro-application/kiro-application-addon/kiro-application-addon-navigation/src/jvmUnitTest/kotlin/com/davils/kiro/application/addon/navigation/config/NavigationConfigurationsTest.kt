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

import androidx.compose.ui.graphics.Color
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.create
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.exists
import com.davils.katalog.files.find
import com.davils.katalog.files.readText
import com.davils.katalog.files.realPath
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.config.fault.ConfigFault
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.navigation.Limits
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
import com.davils.kiro.application.addon.navigation.theme.ThemeCatalog
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.testing.testApplication
import com.davils.kiro.ui.core.scheme.BaseColor
import com.davils.kiro.ui.core.scheme.ColorScheme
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

private const val DARK_MODE: String = "mode: dark"

private const val TEXT: String = "appearance.yaml"

private const val CHANGED: String = """
mode: light
interfaceScale: 1.25
contrast: high
motion: reduced
"""

private const val OLD: String = "\$version: 1\nmode: dark\ninterfaceScale: 1.25"

private const val NIGHT: String = "night"

private const val NIGHT_NAME: String = "Night"

private val night: ColorScheme =
    ColorScheme(name = NIGHT_NAME, isDark = true, base = mapOf(BaseColor.Accent to Color(0xFFB4BEFE)))

private const val ENFORCED_SCALE: Float = 1.5f

private const val SNAPSHOT: String = "windows.snapshot"

private const val POLICY: String = "policy"

private const val BROKEN: String = "mode: [\n"

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private val disk: Disk = diskOn()

private suspend fun TestConfiguration.folder(): DiskDirectory {
    val folder = disk.temp.directory("kiro-${Uuid.random()}")
    folder.create { ownerOnly() }
    afterSpec { val _ = folder.deleteRecursively() }
    return folder
}

private fun ThemeCatalog.schemeOf(id: String): ColorScheme? = find(id)?.scheme

private suspend fun TestConfiguration.studio(): DiskDirectory = folder().directory("studio")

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
                root.text(TEXT).readText() shouldContain DARK_MODE
                val second = started(scope, root) { appearance() }
                eventually(5.seconds) { second.appearance.value.value.mode shouldBe ColorMode.Dark }
                root.text(TEXT).write(CHANGED)
                eventually(20.seconds) {
                    second.appearance.value.value shouldBe Appearance(
                        mode = ColorMode.Light,
                        interfaceScale = 1.25f,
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
                listOf(BROKEN, "textScale: 9", "interfaceScale: 9").forEach { content ->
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
            val shared = studio()
            val policy = shared.directory(POLICY)
            policy.file(TEXT).write("mode: dark\ninterfaceScale: 1.5\ncontrast: high") { createParents() }
            scoped { scope ->
                val application = started(scope, folder(), shared) { appearance() }
                val enforced = AppearanceEnforcement(
                    isModeEnforced = true,
                    isInterfaceScaleEnforced = true,
                    isContrastEnforced = true,
                )
                eventually(5.seconds) { application.appearance.enforcement.value shouldBe enforced }
                application.appearance.value.value.mode shouldBe ColorMode.Dark
                application.appearance.change { shown -> shown.copy(mode = ColorMode.Light) } shouldBe false
                application.appearance.change { shown -> shown.copy(interfaceScale = 1f) } shouldBe false
                application.appearance.value.value.interfaceScale shouldBe ENFORCED_SCALE
                application.appearance.change { shown -> shown.copy(motion = MotionMode.Reduced) } shouldBe true
                val _ = application.stop()
            }
        }

        test("tells a policy that comes or goes with the value of the user, and keeps it without the settings") {
            val shared = studio()
            val policy = shared.directory(POLICY).file(TEXT)
            policy.write(DARK_MODE) { createParents() }
            scoped { scope ->
                val application = started(scope, folder(), shared) { appearance() }
                application.appearance.change { shown -> shown.copy(contrast = ContrastMode.High) } shouldBe true
                eventually(20.seconds) { application.appearance.value.value.contrast shouldBe ContrastMode.High }
                policy.write("mode: dark\ncontrast: high")
                val both = AppearanceEnforcement(isModeEnforced = true, isContrastEnforced = true)
                eventually(20.seconds) { application.appearance.enforcement.value shouldBe both }
                policy.write(DARK_MODE)
                val one = AppearanceEnforcement(isModeEnforced = true)
                eventually(20.seconds) { application.appearance.enforcement.value shouldBe one }
                application.host.unload(Config.id).failureOrNull() shouldBe null
                application.appearance.change { shown -> shown.copy(mode = ColorMode.Light) } shouldBe false
                application.appearance.value.value.mode shouldBe ColorMode.Dark
                application.appearance.enforcement.value shouldBe one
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

    context("a text of version 1") {
        test("keeps what it says, knows no themes yet and is written anew with the first change") {
            val root = folder()
            scoped { scope ->
                val preparing = started(scope, root) {}
                val _ = preparing.stop()
                val text = root.config().file(TEXT)
                text.write(OLD)
                val application = started(scope, root) { appearance() }
                application.appearance.value.value shouldBe Appearance(mode = ColorMode.Dark, interfaceScale = 1.25f)
                application.appearance.change { shown -> shown.copy(darkTheme = NIGHT) } shouldBe true
                val _ = application.stop()
                text.readText() shouldContain "version: 2"
                text.readText() shouldContain "darkTheme: $NIGHT"
                text.readText() shouldContain "interfaceScale: 1.25"
            }
        }
    }

    context("the themes") {
        test("lie in a file each, are there after the next start and follow their files") {
            val root = folder()
            scoped { scope ->
                val first = started(scope, root) { appearance() }
                val themes = first.router.themes
                themes.freeId(NIGHT_NAME) shouldBe NIGHT
                themes.put(id = NIGHT, scheme = night) shouldBe true
                themes.find(NIGHT) shouldBe ThemeEntry(id = NIGHT, scheme = night, origin = ThemeOrigin.User)
                themes.freeId(NIGHT_NAME) shouldBe "night-2"
                val _ = first.stop()
                val text = root.text("$NIGHT.yaml")
                text.readText() shouldContain "accent: \"#b4befe\""
                val second = started(scope, root) { appearance() }
                val kept = second.router.themes
                kept.schemeOf(NIGHT) shouldBe night
                text.write("name: Night\nmode: light")
                eventually(20.seconds) { kept.schemeOf(NIGHT)?.isDark shouldBe false }
                kept.remove(NIGHT) shouldBe true
                kept.find(NIGHT) shouldBe null
                text.exists() shouldBe false
                val _ = second.stop()
            }
        }

        test("that are not valid are left out and told") {
            val root = folder()
            scoped { scope ->
                val preparing = started(scope, root) {}
                val _ = preparing.stop()
                val themes = root.config().directory("themes")
                themes.file("bad.yaml").write("colors:\n  accent: lavender") { createParents() }
                themes.file("unnamed.yaml").write("mode: light")
                val application = started(scope, root) { appearance() }
                val found = application.router.themes
                found.find("bad") shouldBe null
                found.schemeOf("unnamed")?.name shouldBe "unnamed"
                val configs = checkNotNull(application.host.addons.find(Config))
                configs.faults.value.map(ConfigFault::configuration) shouldBe listOf("themes/bad")
                val _ = application.stop()
            }
        }

        test("of an administrator are there for everyone, and those of the user can be forbidden") {
            val shared = studio()
            val policy = shared.directory(POLICY)
            policy.file(TEXT).write("darkTheme: $NIGHT\nownThemes: false") { createParents() }
            policy.file("themes/$NIGHT.yaml").write("name: Studio\nmode: dark") { createParents() }
            scoped { scope ->
                val application = started(scope, folder(), shared) { appearance() }
                val themes = application.router.themes
                themes.find(NIGHT)?.origin shouldBe ThemeOrigin.Policy
                application.appearance.enforcement.value.isDarkThemeEnforced shouldBe true
                application.appearance.change { shown -> shown.copy(darkTheme = null) } shouldBe false
                themes.put(id = NIGHT, scheme = night) shouldBe false
                themes.put(id = "mine", scheme = night) shouldBe false
                themes.remove(NIGHT) shouldBe false
                themes.all.value.count(ThemeEntry::isOwn) shouldBe 0
                val _ = application.stop()
            }
        }

        test("are kept until the end of the application without the block") {
            scoped { scope ->
                val application = started(scope, folder()) { appearance(themes = null) }
                val themes = application.router.themes
                themes.put(id = NIGHT, scheme = night) shouldBe true
                themes.put(id = "kiro-dark", scheme = night) shouldBe false
                themes.put(id = "../night", scheme = night) shouldBe false
                themes.all.value.map(ThemeEntry::id) shouldBe listOf("kiro-light", "kiro-dark", NIGHT)
                themes.remove(NIGHT) shouldBe true
                themes.all.value shouldHaveSize 2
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
                root.text(SNAPSHOT).readText() shouldContain "main"
                val second = started(scope, root) { windows() }
                eventually(5.seconds) { second.router.windows.windows.value shouldHaveSize 2 }
                val _ = second.stop()
            }
        }

        test("open as at the first start when the file is longer than a snapshot may be") {
            val root = folder()
            val padding = "\n".repeat(Limits.MAX_SNAPSHOT_BYTES)
            scoped { scope ->
                val preparing = started(scope, root) { windows() }
                val opened = preparing.router.windows.open(Main)
                opened.isSuccess shouldBe true
                val _ = preparing.stop()
                val text = root.text(SNAPSHOT)
                text.write(text.readText() + padding)
                val application = started(scope, root) { windows() }
                eventually(5.seconds) { application.router.windows.windows.value shouldHaveSize 1 }
                val _ = application.stop()
            }
            root.text(SNAPSHOT).readText() shouldContain "main"
        }
    }

    test("the settings show what a text holds") {
        val settings = AppearanceSettings(mode = AppearanceSettings.Mode.Dark)
        settings shouldBe AppearanceSettings(mode = AppearanceSettings.Mode.Dark)
        settings.hashCode() shouldBe AppearanceSettings(mode = AppearanceSettings.Mode.Dark).hashCode()
        "$settings" shouldBe
            "AppearanceSettings(mode=Dark, textScale=1.0, interfaceScale=1.0, contrast=System, motion=System, " +
            "lightTheme=none, darkTheme=none, areOwnThemesAllowed=true)"
    }
})
