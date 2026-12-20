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

import com.davils.kaddon.core.StartFailure
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.katalog.directories.HostPath
import com.davils.kiro.application.addon.filesystem.fixture.APPLICATION
import com.davils.kiro.application.addon.filesystem.fixture.RecordingLogging
import com.davils.kiro.application.addon.filesystem.fixture.allowWriting
import com.davils.kiro.application.addon.filesystem.fixture.forbidWriting
import com.davils.kiro.application.addon.filesystem.fixture.posixPermissions
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.fixture.studio
import com.davils.kiro.application.addon.filesystem.internal.SharedDirectory
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.io.File

private const val TEXT: String = "port: 1"

private const val USER: String = "nobody"

private const val SHARED: String = "system"

private val Server: Path = Path.parse("config://server.yaml")

private fun File.host(): HostPath = HostPath.parse(canonicalPath)

private fun FileSystemBuilder.below(root: File, shared: File? = null) {
    directories(shared = shared?.host()) { portableRoot = root.host() }
}

private fun enforcing(parent: File): File {
    val shared = parent.resolve(APPLICATION)
    val policy = shared.resolve(SharedDirectory.POLICY)
    policy.mkdirs() shouldBe true
    policy.resolve("server.yaml").writeText(TEXT)
    return shared
}

private fun File.protect() {
    walkBottomUp().forEach { file -> file.forbidWriting() }
}

private fun File.unprotect() {
    walkTopDown().forEach { file -> file.allowWriting() }
}

class DiskStorageTest : FunSpec({
    context("the storage on the disk") {
        test("lies below the directories of the application and belongs to its user only") {
            val root = tempdir()
            scoped { scope ->
                val application = studio(scope) { install(FileSystem) { below(root) } }
                application.start().failureOrNull() shouldBe null
                val files = checkNotNull(application.host.addons.find(FileSystem))
                files.writeText(Server, TEXT).getOrNull() shouldNotBe null
                val schemes = files.mounts.map { mount -> mount.scheme.value }
                schemes shouldContainAll listOf("config", "data", "cache", "state", "logs")
                val written = root.walk().single { file -> file.name == "server.yaml" }
                written.posixPermissions()?.let { permissions -> permissions shouldBe "rw-------" }
                application.stop().isClean shouldBe true
            }
        }

        test("refuses the start when it cannot be reached, unless a storage in memory is allowed") {
            val blocked = tempdir().resolve("occupied")
            blocked.writeText(TEXT)
            scoped { scope ->
                val refused = studio(scope) { install(FileSystem) { below(blocked) } }
                val failure = refused.start().failureOrNull()
                failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                val _ = refused.stop()
                val logging = RecordingLogging()
                val volatile = studio(scope, logging) {
                    install(FileSystem) {
                        below(blocked)
                        isVolatileAllowed = true
                    }
                }
                volatile.start().failureOrNull() shouldBe null
                val files = checkNotNull(volatile.host.addons.find(FileSystem))
                files.writeText(Server, TEXT).getOrNull() shouldNotBe null
                logging.messages shouldContain "The storage of the application cannot be reached"
                logging.messages shouldContain
                    "The storage of the application is in memory and is lost when the application ends"
                val _ = volatile.stop()
            }
        }

        test("is refused with a name Katalog cannot make a directory of") {
            scoped { scope ->
                shouldThrow<ValidationException> {
                    studio(scope) { install(FileSystem) { application = "Not a name" } }
                }
            }
        }
    }

    context("the directory an administrator shares") {
        test("is mounted read-only with its policy") {
            val root = tempdir()
            val shared = enforcing(tempdir())
            shared.protect()
            scoped { scope ->
                val application = studio(scope) { install(FileSystem) { below(root, shared) } }
                application.start().failureOrNull() shouldBe null
                val files = checkNotNull(application.host.addons.find(FileSystem))
                files.readText(Path.parse("policy://server.yaml")).getOrNull() shouldBe TEXT
                files.mount(Scheme.of(SHARED))?.isReadOnly shouldBe true
                files.writeText(Path.parse("policy://other.yaml"), TEXT).getOrNull() shouldBe null
                val _ = application.stop()
            }
            shared.unprotect()
        }

        test("refuses the start when the user can change the policy, unless it only warns") {
            val root = tempdir()
            val shared = enforcing(tempdir())
            scoped { scope ->
                val refused = studio(scope) { install(FileSystem) { below(root, shared) } }
                val failure = refused.start().failureOrNull()
                failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                val _ = refused.stop()
                val logging = RecordingLogging()
                val warned = studio(scope, logging) {
                    install(FileSystem) {
                        below(root, shared)
                        changeablePolicy = ChangeablePolicy.Warn
                    }
                }
                warned.start().failureOrNull() shouldBe null
                logging.messages shouldContain "The user of the application can change the directory of the policy"
                val _ = warned.stop()
            }
        }

        test("is changeable through a file or its parent, and never for the superuser or without a policy") {
            val shared = enforcing(tempdir())
            SharedDirectory(shared.host(), user = "root").isChangeable() shouldBe false
            SharedDirectory(tempdir().host(), user = USER).isChangeable() shouldBe false
            SharedDirectory(shared.host(), user = USER).isChangeable() shouldBe true
            shared.forbidWriting()
            SharedDirectory(shared.host(), user = USER).isChangeable() shouldBe true
            shared.allowWriting()
            shared.protect()
            SharedDirectory(shared.host(), user = USER).isChangeable() shouldBe false
            shared.unprotect()
        }
    }

    context("the default storage") {
        test("has a place on this system and takes the shared directory from no variable") {
            val configuration = FileSystemBuilder().build()
            val storage = configuration.storageOf(APPLICATION)
            val areas = storage.areas.map { area -> area.value }
            areas shouldContainAll listOf("config", "state", "logs")
            storage.backend.isNotBlank() shouldBe true
        }
    }
})
