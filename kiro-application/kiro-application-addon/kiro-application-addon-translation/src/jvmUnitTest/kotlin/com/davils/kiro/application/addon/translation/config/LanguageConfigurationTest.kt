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
import com.davils.kiro.application.addon.config.Config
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
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 20.seconds

private const val TEXT: String = "language.yaml"

private val GERMAN: LanguageTag = LanguageTag.of("de")

private fun File.host(): HostPath = HostPath.parse(canonicalPath)

private suspend fun configured(
    root: File,
    shared: File? = null,
    block: suspend (application: Application, translator: Translator) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob())
    val application = kiro(scope) {
        identity {
            name = "studio"
            version = SemanticVersion(major = 1, minor = 0, patch = 0)
        }
        kaddon {
            install(FileSystem) { directories(shared = shared?.host()) { portableRoot = root.host() } }
            install(Config) { language() }
            install(Translation) { languages(ShopLanguages) }
        }
    }
    application.start().failureOrNull() shouldBe null
    block(application, checkNotNull(application.host.addons.find(Translation)))
    val _ = application.stop()
    scope.cancel()
}

private fun File.text(): File {
    val folder = walk().single { file -> file.isDirectory && file.name == "config" }
    return folder.resolve(TEXT)
}

class LanguageConfigurationTest : FunSpec({
    test("the chosen language is kept for the next start, and a change of the text is spoken at once") {
        val root = tempdir()
        configured(root) { _, translator ->
            translator.choose(LanguageChoice(language = GERMAN, region = "DE")) shouldBe true
            eventually(PATIENCE) { translator.formats.value.language.tag shouldBe GERMAN }
        }
        root.text().readText() shouldContain "language: de"
        configured(root) { _, translator ->
            eventually(PATIENCE) { translator.formats.value.language.tag shouldBe GERMAN }
            root.text().writeText("language: en\nregion: US")
            eventually(PATIENCE) {
                val formats = translator.formats.value
                formats.language.tag shouldBe LanguageTag.of("en")
                formats.region shouldBe "US"
            }
        }
    }

    test("a broken text never keeps the application from starting and stays as it is") {
        val root = tempdir()
        configured(root) { _, _ -> }
        listOf("language: [", "language: nothing at all", "region: Germany").forEach { content ->
            root.text().writeText(content)
            configured(root) { application, translator ->
                application.host.health().status shouldBe HealthStatus.Degraded
                translator.choice.value shouldBe LanguageChoice()
                translator.choose(LanguageChoice(language = GERMAN)) shouldBe false
            }
            root.text().readText() shouldBe content
        }
    }

    test("an administrator enforces a language") {
        val shared = tempdir().resolve("studio")
        val policy = shared.resolve("policy")
        policy.mkdirs() shouldBe true
        val files = listOf(policy.resolve(TEXT), policy, shared)
        files.first().writeText("language: de")
        files.forEach { file -> file.setWritable(false) }
        configured(root = tempdir(), shared = shared) { _, translator ->
            eventually(PATIENCE) { translator.enforcement.value shouldBe true }
            translator.formats.value.language.tag shouldBe GERMAN
            translator.choose(LanguageChoice(language = LanguageTag.of("en"))) shouldBe false
            translator.choose(LanguageChoice(language = GERMAN, region = "CH")) shouldBe true
            eventually(PATIENCE) { translator.formats.value.region shouldBe "CH" }
        }
        files.reversed().forEach { file -> file.setWritable(true) }
    }

    test("the settings show what a text holds") {
        LanguageSettings(language = "de") shouldBe LanguageSettings(language = "de")
        LanguageSettings(language = "de").hashCode() shouldBe LanguageSettings(language = "de").hashCode()
        "${LanguageSettings()}" shouldBe "LanguageSettings(language=system, region=system)"
    }
})
