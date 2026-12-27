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

package com.davils.kiro.application.addon.filesystem

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kaddon.testing.testHost
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.memory.memory
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.filesystem.fixture.Endless
import com.davils.kiro.application.addon.filesystem.fixture.EndlessStorage
import com.davils.kiro.application.addon.filesystem.fixture.RecordingLogging
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.fixture.studio
import com.davils.kiro.application.addon.filesystem.internal.MemoryStorage
import com.davils.kiro.application.addon.filesystem.internal.NoStorage
import com.davils.kiro.application.addon.filesystem.internal.PolicyState
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import com.davils.kore.core.validation.violation.ViolationCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration
import com.davils.katalog.core.FileSystem as KatalogFileSystem

private const val TEXT: String = "kept"

private const val DONE: String = "acme.done"

private val Notes: Path = Path.parse("notes://today.txt")

private val inMemory: FileSystemBuilder.() -> Unit = {
    isStorageMounted = false
    katalog { mount(Scheme.of("notes")) { memory() } }
}

private fun codesOf(describe: FileSystemBuilder.() -> Unit): Map<String, String> {
    val builder = FileSystemBuilder()
    builder.describe()
    val refusal = shouldThrow<ValidationException> { builder.build() }
    return refusal.report.violations.associate { found -> "${found.path}" to found.code.value }
}

class FileSystemTest : FunSpec({
    context("the file system of an application") {
        test("mounts what Katalog describes, is healthy and logs that it opened") {
            scoped { scope ->
                val logging = RecordingLogging()
                val application = studio(scope, logging) { install(FileSystem, configure = inMemory) }
                application.start().failureOrNull() shouldBe null
                val files = checkNotNull(application.host.addons.find(FileSystem))
                files.mounts.map { mount -> mount.scheme.value } shouldBe listOf("notes")
                files.writeText(Notes, TEXT).getOrNull() shouldNotBe null
                files.readText(Notes).getOrNull() shouldBe TEXT
                application.host.health().status shouldBe HealthStatus.Up
                logging.messages shouldContain "The file system opened"
                val _ = application.stop()
            }
        }

        test("stays open until the logging closed and closes with the shutdown") {
            scoped { scope ->
                val found = mutableListOf<KatalogFileSystem>()
                val openAtTheEnd = mutableListOf<Boolean>()
                val logging = RecordingLogging(onClose = { openAtTheEnd += found.map { files -> !files.isClosed } })
                val application = studio(scope, logging) { install(FileSystem, configure = inMemory) }
                application.start().failureOrNull() shouldBe null
                found += checkNotNull(application.host.addons.find(FileSystem))
                application.stop().isClean shouldBe true
                openAtTheEnd shouldBe listOf(true)
                found.single().isClosed shouldBe true
            }
        }

        test("stays open for the logging when a later addon fails or concludes the start") {
            val starts = listOf<suspend AddonContext.() -> Unit>({ error("broken") }, { conclude(DONE) }, {})
            starts.forEach { starting ->
                scoped { scope ->
                    val found = mutableListOf<KatalogFileSystem>()
                    val openAtTheEnd = mutableListOf<Boolean>()
                    val logging = RecordingLogging(onClose = { openAtTheEnd += found.map { files -> !files.isClosed } })
                    val later = createAddon<Unit>(id = "com.acme.later") {
                        val files = requires(FileSystem)
                        start {
                            found += files.get()
                            starting()
                        }
                        started { error("broken") }
                    }
                    val application = studio(scope, logging) {
                        install(FileSystem, configure = inMemory)
                        install(later)
                    }
                    val _ = application.start()
                    found.single().isClosed shouldBe false
                    val _ = application.stop()
                    openAtTheEnd shouldBe listOf(true)
                    found.single().isClosed shouldBe true
                }
            }
        }

        test("closes when it is unloaded and opens again when it is loaded") {
            scoped { scope ->
                val application = studio(scope) { install(FileSystem, configure = inMemory) }
                application.start().failureOrNull() shouldBe null
                val first = checkNotNull(application.host.addons.find(FileSystem))
                application.host.unload(FileSystem.id).failureOrNull() shouldBe null
                first.isClosed shouldBe true
                application.host.load(FileSystem, configure = inMemory).failureOrNull() shouldBe null
                val second = checkNotNull(application.host.addons.find(FileSystem))
                second.isClosed shouldBe false
                application.stop().isClean shouldBe true
                second.isClosed shouldBe true
            }
        }

        test("runs in a plain host as well") {
            scoped { scope ->
                val host = testHost(scope) { install(FileSystem, configure = inMemory) }
                host.start().failureOrNull() shouldBe null
                val files = checkNotNull(host.addons.find(FileSystem))
                host.stop().isClean shouldBe true
                files.isClosed shouldBe true
            }
        }
    }

    context("a storage in memory") {
        test("has the areas of the one it stands in for and shares what that one shares") {
            scoped { scope ->
                val replaced = EndlessStorage(Endless())
                val storage = MemoryStorage(replaced)
                val files = fileSystem(scope) {
                    storage.mount(this)
                    NoStorage.mount(this)
                    NoStorage.shared.mount(this)
                }
                files.mounts.map { mount -> mount.scheme }.toSet() shouldBe storage.areas.toSet()
                storage.areas shouldBe replaced.areas + replaced.optional
                storage.shared shouldBe replaced.shared
                NoStorage.backend shouldBe "none"
                NoStorage.isLasting() shouldBe true
                NoStorage.shared.inspect(ChangeablePolicy.Refuse) shouldBe PolicyState.Sound
                files.close()
            }
        }
    }

    context("the description") {
        test("is refused with a timeout that is not possible and with two blocks for Katalog") {
            codesOf {
                closeTimeout = Duration.ZERO
                katalog {}
                katalog {}
            } shouldBe mapOf(
                "closeTimeout" to ViolationCodes.INVALID_CLOSE_TIMEOUT.value,
                "katalog" to ViolationCode.DUPLICATE.value,
            )
        }

        test("shows no path and takes nothing once it is built") {
            val builder = FileSystemBuilder()
            builder.application shouldBe null
            builder.isStorageMounted shouldBe true
            builder.isVolatileAllowed shouldBe false
            builder.application = "secret-name"
            builder.build().toString() shouldBe "FileSystemConfiguration(isStorageMounted=true, " +
                "isVolatileAllowed=false, changeablePolicy=Refuse, closeTimeout=5s)"
            shouldThrow<IllegalStateException> { builder.isVolatileAllowed = true }
        }
    }
})
