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

package com.davils.kiro.application.addon.translation.config

import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.create
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.readText
import com.davils.katalog.files.realPath
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.application.addon.translation.fixture.ShopLanguages
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.TestConfiguration
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.single
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

private val PATIENCE: Duration = 20.seconds

private const val GERMAN_TEXT: String = "language: de"

private const val TEXT: String = "language.yaml"

private const val STUDIO: String = "studio"

private const val POLICY: String = "policy"

private const val REGION: String = "region: DE"

private val GERMAN: LanguageTag = LanguageTag.of("de")

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private val disk: Disk = diskOn()

private suspend fun TestConfiguration.folder(): DiskDirectory {
    val folder = disk.temp.directory("kiro-${Uuid.random()}")
    folder.create { ownerOnly() }
    afterSpec { val _ = folder.deleteRecursively() }
    return folder
}

private suspend fun DiskDirectory.host(): HostPath = HostPath.parse("${realPath()}")

private suspend fun configured(
    root: DiskDirectory,
    shared: DiskDirectory? = null,
    block: suspend (application: Application, translator: Translator) -> Unit,
) {
    val place = root.host()
    val enforced = shared?.host()
    val scope = CoroutineScope(SupervisorJob())
    val application = kiro(scope) {
        identity {
            name = STUDIO
            version = SemanticVersion(major = 1, minor = 0, patch = 0)
        }
        kaddon {
            install(FileSystem) {
                changeablePolicy = ChangeablePolicy.Warn
                directories(shared = enforced) { portableRoot = place }
            }
            install(Config) { language() }
            install(Translation) { languages(ShopLanguages) }
        }
    }
    application.start().failureOrNull() shouldBe null
    block(application, checkNotNull(application.host.addons.find(Translation)))
    val _ = application.stop()
    scope.cancel()
}

private suspend fun DiskDirectory.text(): DiskFile {
    val folder = walk { include("**/config") }.single()
    return disk.file(folder.path.resolve(TEXT))
}

class LanguageConfigurationTest : FunSpec({
    test("the chosen language is kept for the next start, and a change of the text is spoken at once") {
        val root = folder()
        configured(root) { _, translator ->
            translator.choose(LanguageChoice(language = GERMAN, region = "DE")) shouldBe true
            eventually(PATIENCE) { translator.formats.value.language.tag shouldBe GERMAN }
        }
        root.text().readText() shouldContain GERMAN_TEXT
        configured(root) { _, translator ->
            eventually(PATIENCE) { translator.formats.value.language.tag shouldBe GERMAN }
            root.text().write("language: en\nregion: US")
            eventually(PATIENCE) {
                val formats = translator.formats.value
                formats.language.tag shouldBe LanguageTag.of("en")
                formats.region shouldBe "US"
            }
        }
    }

    test("a broken text never keeps the application from starting and stays as it is") {
        val root = folder()
        configured(root) { _, _ -> }
        listOf("language: [", "language: nothing at all", "region: Germany").forEach { content ->
            root.text().write(content)
            configured(root) { application, translator ->
                application.host.health().status shouldBe HealthStatus.Degraded
                translator.choice.value shouldBe LanguageChoice()
                translator.choose(LanguageChoice(language = GERMAN)) shouldBe false
            }
            root.text().readText() shouldBe content
        }
    }

    test("an administrator enforces a language") {
        val shared = folder().directory(STUDIO)
        val policy = shared.directory(POLICY)
        policy.file(TEXT).write(GERMAN_TEXT) { createParents() }
        configured(root = folder(), shared = shared) { _, translator ->
            eventually(PATIENCE) { translator.enforcement.value shouldBe true }
            translator.formats.value.language.tag shouldBe GERMAN
            translator.choose(LanguageChoice(language = LanguageTag.of("en"))) shouldBe false
            translator.choose(LanguageChoice(language = GERMAN, region = "CH")) shouldBe true
            eventually(PATIENCE) { translator.formats.value.region shouldBe "CH" }
        }
    }

    test("a policy that comes or goes with the value of the user is told without a restart") {
        val root = folder()
        val shared = folder().directory(STUDIO)
        val policy = shared.directory(POLICY)
        policy.file(TEXT).write(REGION) { createParents() }
        configured(root = root, shared = shared) { _, translator ->
            translator.choose(LanguageChoice(language = GERMAN, region = "DE")) shouldBe true
            eventually(PATIENCE) { translator.formats.value.language.tag shouldBe GERMAN }
            translator.enforcement.value shouldBe false
            policy.file(TEXT).write("language: de\nregion: DE")
            eventually(PATIENCE) { translator.enforcement.value shouldBe true }
            translator.formats.value.language.tag shouldBe GERMAN
            policy.file(TEXT).write(REGION)
            eventually(PATIENCE) { translator.enforcement.value shouldBe false }
            translator.formats.value.language.tag shouldBe GERMAN
        }
    }

    test("the language of an administrator holds on when the addon of the settings goes away") {
        val shared = folder().directory(STUDIO)
        val policy = shared.directory(POLICY)
        policy.file(TEXT).write(GERMAN_TEXT) { createParents() }
        configured(root = folder(), shared = shared) { application, translator ->
            eventually(PATIENCE) { translator.enforcement.value shouldBe true }
            application.host.unload(Config.id).failureOrNull() shouldBe null
            translator.choose(LanguageChoice(language = LanguageTag.of("en"))) shouldBe false
            translator.enforcement.value shouldBe true
            translator.formats.value.language.tag shouldBe GERMAN
        }
    }

    test("the settings show what a text holds") {
        LanguageSettings(language = "de") shouldBe LanguageSettings(language = "de")
        LanguageSettings(language = "de").hashCode() shouldBe LanguageSettings(language = "de").hashCode()
        "${LanguageSettings()}" shouldBe "LanguageSettings(language=system, region=system)"
    }
})
