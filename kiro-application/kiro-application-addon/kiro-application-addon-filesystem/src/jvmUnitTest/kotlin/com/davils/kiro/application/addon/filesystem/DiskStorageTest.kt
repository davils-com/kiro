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
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.Entry
import com.davils.katalog.files.create
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.find
import com.davils.katalog.files.info
import com.davils.katalog.files.permissions
import com.davils.katalog.files.realPath
import com.davils.katalog.files.setPermissions
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.filesystem.fixture.APPLICATION
import com.davils.kiro.application.addon.filesystem.fixture.RecordingLogging
import com.davils.kiro.application.addon.filesystem.fixture.allowWriting
import com.davils.kiro.application.addon.filesystem.fixture.forbidWriting
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.fixture.studio
import com.davils.kiro.application.addon.filesystem.internal.SharedDirectory
import com.davils.knot.environment.Environment
import com.davils.knot.platform.Host
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.TestConfiguration
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.single
import kotlinx.coroutines.flow.toList
import kotlin.uuid.Uuid

private const val TEXT: String = "port: 1"

private const val USER: String = "nobody"

private const val SHARED: String = "system"

private const val AUTOSTART: String = "autostart"

private val EMPTY: Environment = Environment.EMPTY

private val Server: Path = Path.parse("config://server.yaml")

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private val disk: Disk = diskOn()

private suspend fun TestConfiguration.folder(): DiskDirectory {
    val folder = disk.temp.directory("kiro-${Uuid.random()}")
    folder.create { ownerOnly() }
    afterSpec { val _ = folder.deleteRecursively() }
    return folder
}

private suspend fun Entry.host(): HostPath = HostPath.parse("${realPath()}")

private fun FileSystemBuilder.below(root: HostPath, shared: HostPath? = null) {
    directories(shared = shared) { portableRoot = root }
}

private suspend fun changeable(
    directory: HostPath,
    user: String,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
): Boolean = SharedDirectory(directory = directory, dispatcher = dispatcher, user = user).isChangeable()

private suspend fun enforcing(parent: DiskDirectory): DiskDirectory {
    val shared = parent.directory(APPLICATION)
    val policy = shared.directory(SharedDirectory.POLICY)
    policy.file("server.yaml").write(TEXT) { createParents() }
    return shared
}

private suspend fun DiskDirectory.entriesBelow(): List<Entry> {
    val found = walk().toList()
    return found.map { visited -> visited.entry }
}

private suspend fun DiskDirectory.protect() {
    entriesBelow().forEach { entry -> entry.forbidWriting() }
}

private suspend fun DiskDirectory.unprotect() {
    entriesBelow().forEach { entry -> entry.allowWriting() }
}

class DiskStorageTest : FunSpec({
    context("the storage on the disk") {
        test("mounts the autostart directory of the user where the system has one") {
            val root = folder()
            val place = root.host()
            val home = place.resolve("home")
            scoped { scope ->
                val application = studio(scope) {
                    install(FileSystem) {
                        directories {
                            portableRoot = place
                            this.home = "$home"
                            environment = EMPTY
                        }
                    }
                }
                application.start().failureOrNull() shouldBe null
                val files = checkNotNull(application.host.addons.find(FileSystem))
                val schemes = files.mounts.map { mount -> mount.scheme.value }
                val entry = Path.parse("autostart://studio.desktop")
                val system = Host.current.system.operatingSystem
                val isPlaced = system == OperatingSystem.MacOs || system == OperatingSystem.Linux
                (AUTOSTART in schemes) shouldBe isPlaced
                if (isPlaced) {
                    files.writeText(entry, TEXT).getOrNull() shouldNotBe null
                    val written = root.find("**/studio.desktop").single()
                    written.info().permissions shouldBe permissions("rw-------")
                }
                application.stop().isClean shouldBe true
            }
        }

        test("lies below the directories of the application and belongs to its user only") {
            val root = folder()
            val place = root.host()
            scoped { scope ->
                val application = studio(scope) { install(FileSystem) { below(place) } }
                application.start().failureOrNull() shouldBe null
                val files = checkNotNull(application.host.addons.find(FileSystem))
                files.writeText(Server, TEXT).getOrNull() shouldNotBe null
                val schemes = files.mounts.map { mount -> mount.scheme.value }
                schemes shouldContainAll listOf("config", "data", "cache", "state", "logs")
                val written = root.find("**/server.yaml").single()
                written.info().permissions?.let { granted -> granted shouldBe permissions("rw-------") }
                application.stop().isClean shouldBe true
            }
        }

        test("refuses the start when it cannot be reached, unless a storage in memory is allowed") {
            val occupied = folder().file("occupied")
            occupied.write(TEXT)
            val blocked = occupied.host()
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
            val place = folder().host()
            val shared = enforcing(folder())
            val enforced = shared.host()
            shared.protect()
            scoped { scope ->
                val application = studio(scope) { install(FileSystem) { below(root = place, shared = enforced) } }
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
            val place = folder().host()
            val shared = enforcing(folder())
            val enforced = shared.host()
            scoped { scope ->
                val refused = studio(scope) { install(FileSystem) { below(root = place, shared = enforced) } }
                val failure = refused.start().failureOrNull()
                failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                val _ = refused.stop()
                val logging = RecordingLogging()
                val warned = studio(scope, logging) {
                    install(FileSystem) {
                        below(root = place, shared = enforced)
                        changeablePolicy = ChangeablePolicy.Warn
                    }
                }
                warned.start().failureOrNull() shouldBe null
                logging.messages shouldContain "The user of the application can change the directory of the policy"
                val _ = warned.stop()
            }
        }

        test("is changeable through a file or its parent, and never for the superuser or without a policy") {
            val shared = enforcing(folder())
            changeable(shared.host(), user = "root") shouldBe false
            changeable(folder().host(), user = USER) shouldBe false
            changeable(shared.host(), user = USER) shouldBe true
            shared.forbidWriting()
            changeable(shared.host(), user = USER) shouldBe true
            shared.allowWriting()
            shared.protect()
            changeable(shared.host(), user = USER) shouldBe false
            shared.unprotect()
        }
    }

    context("a directory the user may enter but not list") {
        test("still has its policy checked") {
            val shared = enforcing(folder())
            val place = shared.host()
            val isPosix = shared.info().permissions != null
            if (isPosix) shared.setPermissions(permissions("--x--x--x"))
            changeable(place, user = USER) shouldBe true
            if (isPosix) shared.setPermissions(permissions("rwx------"))
        }

        test("has no policy below a file") {
            val occupied = folder().file("occupied")
            occupied.write(TEXT)
            changeable(occupied.host(), user = USER) shouldBe false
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
