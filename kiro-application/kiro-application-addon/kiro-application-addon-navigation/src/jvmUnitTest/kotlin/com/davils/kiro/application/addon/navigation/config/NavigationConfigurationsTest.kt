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
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.create
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.find
import com.davils.katalog.files.readText
import com.davils.katalog.files.realPath
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.AppearanceEnforcement
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.addon.navigation.config.fixture.Home
import com.davils.kiro.application.addon.navigation.config.fixture.Main
import com.davils.kiro.application.addon.navigation.config.fixture.StudioThemes
import com.davils.kiro.application.addon.navigation.config.fixture.scoped
import com.davils.kiro.application.addon.navigation.config.fixture.themesAddon
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeOrigin
import com.davils.kiro.application.addon.navigation.theme.ThemeStore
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

private const val NIGHT: String = "night"

private const val STUDIO: String = "studio"

private const val NIGHT_NAME: String = "Night"

private val night: ColorScheme =
    ColorScheme(name = NIGHT_NAME, isDark = true, base = mapOf(BaseColor.Accent to Color(0xFFB4BEFE)))

private const val SNAPSHOT: String = "windows.snapshot"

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
    themes: ThemeStore? = null,
    describe: ConfigBuilder.() -> Unit,
): Application {
    val place = root.host()
    val application = testApplication(scope) {
        kaddon {
            install(Navigation) {
                windows(Main)
                destinations(Home)
            }
            install(FileSystem) {
                changeablePolicy = ChangeablePolicy.Warn
                directories { portableRoot = place }
            }
            install(Config, configure = describe)
            themes?.let { store -> install(themesAddon(store)) }
        }
    }
    application.start().failureOrNull() shouldBe null
    return application
}

private val Application.router: Router get() = checkNotNull(host.addons.find(Navigation))

private val Application.appearance: AppearanceState get() = router.appearance

private suspend fun DiskDirectory.text(name: String): DiskFile = find("**/$name").single()

class NavigationConfigurationsTest : FunSpec({
    context("the appearance") {
        test("is kept by the router until the end of the application") {
            scoped { scope ->
                val application = started(scope, folder()) {}
                application.appearance.change { shown -> shown.copy(mode = ColorMode.Dark) } shouldBe true
                eventually(5.seconds) { application.appearance.value.value.mode shouldBe ColorMode.Dark }
                application.appearance.enforcement.value shouldBe AppearanceEnforcement()
                val _ = application.stop()
            }
        }
    }

    context("the themes") {
        test("are kept until the end of the application") {
            scoped { scope ->
                val application = started(scope, folder()) {}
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

    context("the store of the application") {
        test("keeps the themes, and its own and its broken ones keep their names") {
            val given = ThemeEntry(id = STUDIO, scheme = night, origin = ThemeOrigin.Policy)
            scoped { scope ->
                val store = StudioThemes(given = given, refused = setOf("bad"))
                val application = started(scope, folder(), store) {}
                val themes = application.router.themes
                themes.find(STUDIO) shouldBe given
                themes.freeId("Bad") shouldBe "bad-2"
                themes.put(id = STUDIO, scheme = night) shouldBe false
                themes.remove(STUDIO) shouldBe false
                themes.put(id = NIGHT, scheme = night) shouldBe true
                themes.freeId(NIGHT_NAME) shouldBe "night-2"
                store.all.value.map(ThemeEntry::id) shouldBe listOf(STUDIO, NIGHT)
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
})
