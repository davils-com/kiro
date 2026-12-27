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
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.create
import com.davils.katalog.files.delete
import com.davils.katalog.files.ensureExists
import com.davils.katalog.files.find
import com.davils.katalog.files.info
import com.davils.katalog.files.list
import com.davils.katalog.files.permissions
import com.davils.katalog.files.readText
import com.davils.katalog.files.setPermissions
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.filesystem.fixture.APPLICATION
import com.davils.kiro.application.addon.filesystem.fixture.RecordingLogging
import com.davils.kiro.application.addon.filesystem.fixture.TEXT
import com.davils.kiro.application.addon.filesystem.fixture.administratorsOf
import com.davils.kiro.application.addon.filesystem.fixture.allowWriting
import com.davils.kiro.application.addon.filesystem.fixture.enforcing
import com.davils.kiro.application.addon.filesystem.fixture.folder
import com.davils.kiro.application.addon.filesystem.fixture.forbidWriting
import com.davils.kiro.application.addon.filesystem.fixture.host
import com.davils.kiro.application.addon.filesystem.fixture.protect
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.fixture.studio
import com.davils.kiro.application.addon.filesystem.fixture.unprotect
import com.davils.kiro.application.addon.filesystem.internal.Administrators
import com.davils.kiro.application.addon.filesystem.internal.DirectorySource
import com.davils.kiro.application.addon.filesystem.internal.DiskStorage
import com.davils.kiro.application.addon.filesystem.internal.PolicyState
import com.davils.kiro.application.addon.filesystem.internal.SharedDirectory
import com.davils.knot.environment.Environment
import com.davils.knot.platform.Host
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.single
import com.davils.katalog.directories.directories as storageDirectories

private const val PRIVATE_FILE: String = "rw-------"

private const val PRIVATE_FOLDER: String = "rwx------"

private const val OCCUPIED: String = "occupied"

private const val ROOT_USER: String = "root"

private const val USER: String = "nobody"

private const val SHARED: String = "system"

private const val AUTOSTART: String = "autostart"

private val EMPTY: Environment = Environment.EMPTY

private val Server: Path = Path.parse("config://server.yaml")

private fun FileSystemBuilder.below(root: HostPath, shared: HostPath? = null) {
    directories(shared = shared) { portableRoot = root }
}

private suspend fun stateOf(
    directory: HostPath,
    user: String,
    administrators: Administrators,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
): PolicyState {
    val shared =
        SharedDirectory(directory = directory, dispatcher = dispatcher, administrators = administrators, user = user)
    return shared.state()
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
                    written.info().permissions shouldBe permissions(PRIVATE_FILE)
                }
                application.stop().isClean shouldBe true
            }
        }

        test("mounts the autostart directory it is given on every system, for its user only") {
            val root = folder()
            val place = root.host()
            val described = storageDirectories {
                application = APPLICATION
                portableRoot = place
            }
            val storage = DiskStorage(directories = described, autostart = place.resolve(AUTOSTART))
            storage.optional.map { scheme -> scheme.value } shouldContain AUTOSTART
            scoped { scope ->
                val files = fileSystem(scope) { storage.mount(this) }
                files.writeText(Path.parse("autostart://studio.desktop"), TEXT).getOrNull() shouldNotBe null
                files.close()
            }
            val written = root.file("autostart/studio.desktop")
            written.readText() shouldBe TEXT
            written.info().permissions?.let { granted -> granted shouldBe permissions(PRIVATE_FILE) }
        }

        test("does not need the autostart directory of the user and creates it only when it is used") {
            val root = folder()
            val place = root.host()
            val occupied = root.directory(OCCUPIED)
            occupied.file("Library/LaunchAgents").write(TEXT) { createParents() }
            occupied.file(".config/autostart").write(TEXT) { createParents() }
            val empty = root.directory("empty")
            empty.create()
            scoped { scope ->
                listOf(occupied, empty).forEach { home ->
                    val folder = home.host()
                    val application = studio(scope) {
                        install(FileSystem) {
                            isVolatileAllowed = true
                            directories {
                                portableRoot = place
                                this.home = "$folder"
                                environment = EMPTY
                            }
                        }
                    }
                    application.start().failureOrNull() shouldBe null
                    val files = checkNotNull(application.host.addons.find(FileSystem))
                    files.writeText(Server, TEXT).getOrNull() shouldNotBe null
                    application.stop().isClean shouldBe true
                    val written = root.find("**/config/server.yaml").single()
                    written.delete()
                }
            }
            empty.list() shouldBe emptyList()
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
                written.info().permissions?.let { granted -> granted shouldBe permissions(PRIVATE_FILE) }
                application.stop().isClean shouldBe true
            }
        }

        test("refuses the start when it cannot be reached, unless a storage in memory is allowed") {
            val occupied = folder().file(OCCUPIED)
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
            val owner = administratorsOf(shared)
            shared.protect()
            scoped { scope ->
                val application = studio(scope) {
                    install(FileSystem) {
                        storeIn(DirectorySource(enforced, owner) { portableRoot = place })
                    }
                }
                application.start().failureOrNull() shouldBe null
                application.host.health().status shouldBe HealthStatus.Up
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

        test("is changeable through a file, its parent or its owner, and never without a policy") {
            val shared = enforcing(folder())
            val owner = administratorsOf(shared)
            val others = Administrators(owners = setOf("somebody else"), groups = emptySet())
            stateOf(folder().host(), USER, others) shouldBe PolicyState.Sound
            stateOf(shared.host(), user = ROOT_USER, administrators = owner) shouldBe PolicyState.Sound
            stateOf(shared.host(), USER, owner) shouldBe PolicyState.Changeable
            shared.forbidWriting()
            stateOf(shared.host(), USER, owner) shouldBe PolicyState.Changeable
            shared.allowWriting()
            shared.protect()
            stateOf(shared.host(), USER, owner) shouldBe PolicyState.Sound
            stateOf(shared.host(), USER, others) shouldBe PolicyState.Changeable
            stateOf(shared.host(), user = ROOT_USER, administrators = others) shouldBe PolicyState.Changeable
            shared.unprotect()
        }

        test("is changeable when its group or everybody may write") {
            val shared = enforcing(folder())
            val policy = shared.directory(SharedDirectory.POLICY)
            val group = policy.info().group
            if (policy.info().permissions != null) {
                val owner = policy.info().owner.orEmpty()
                val strangers = Administrators(owners = setOf(owner), groups = emptySet())
                val trusted = Administrators(owners = setOf(owner), groups = setOfNotNull(group))
                policy.setPermissions(permissions("rwxrwxr-x"))
                stateOf(shared.host(), user = ROOT_USER, administrators = strangers) shouldBe PolicyState.Changeable
                stateOf(shared.host(), user = ROOT_USER, administrators = trusted) shouldBe PolicyState.Sound
                policy.setPermissions(permissions("rwxr-xrwx"))
                stateOf(shared.host(), user = ROOT_USER, administrators = trusted) shouldBe PolicyState.Changeable
            }
        }

        test("is checked where a link leads") {
            val shared = enforcing(folder())
            val policy = shared.directory(SharedDirectory.POLICY)
            if (policy.info().permissions != null) {
                val owner = administratorsOf(shared)
                val target = policy.moveTo(folder().directory("elsewhere"))
                shared.link(SharedDirectory.POLICY).create(target.path)
                target.forbidWriting()
                shared.forbidWriting()
                stateOf(shared.host(), USER, owner) shouldBe PolicyState.Changeable
                target.protect()
                stateOf(shared.host(), USER, owner) shouldBe PolicyState.Sound
                shared.allowWriting()
                target.unprotect()
            }
        }

        test("is not checked completely when it is too deep") {
            val shared = enforcing(folder())
            val policy = shared.directory(SharedDirectory.POLICY)
            policy.directory("a/b/c/d/e/f/g/h").ensureExists()
            stateOf(shared.host(), user = ROOT_USER, administrators = administratorsOf(shared)) shouldBe
                PolicyState.Unchecked
        }
    }

    context("a directory the user may enter but not list") {
        test("still has its policy checked") {
            val shared = enforcing(folder())
            val place = shared.host()
            val owner = administratorsOf(shared)
            val isPosix = shared.info().permissions != null
            if (isPosix) shared.setPermissions(permissions("--x--x--x"))
            stateOf(place, USER, owner) shouldBe PolicyState.Changeable
            if (isPosix) shared.setPermissions(permissions(PRIVATE_FOLDER))
        }

        test("has no policy below a file, and one that cannot be reached is not checked") {
            val occupied = folder().file(OCCUPIED)
            occupied.write(TEXT)
            val owner = administratorsOf(occupied)
            stateOf(occupied.host(), USER, owner) shouldBe PolicyState.Sound
            val shared = enforcing(folder())
            val place = shared.host()
            if (shared.info().permissions != null) {
                shared.setPermissions(permissions(PRIVATE_FILE))
                stateOf(place, USER, owner) shouldBe PolicyState.Unchecked
                shared.setPermissions(permissions(PRIVATE_FOLDER))
            }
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
