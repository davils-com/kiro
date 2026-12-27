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
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.info
import com.davils.katalog.files.permissions
import com.davils.katalog.files.setPermissions
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.filesystem.fixture.RecordingLogging
import com.davils.kiro.application.addon.filesystem.fixture.TEXT
import com.davils.kiro.application.addon.filesystem.fixture.enforcing
import com.davils.kiro.application.addon.filesystem.fixture.folder
import com.davils.kiro.application.addon.filesystem.fixture.host
import com.davils.kiro.application.addon.filesystem.fixture.protect
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.fixture.studio
import com.davils.kiro.application.addon.filesystem.fixture.unprotect
import com.davils.kiro.application.addon.filesystem.internal.Administrators
import com.davils.kiro.application.core.Application
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import com.davils.katalog.core.FileSystem as KatalogFileSystem

private const val POLICY: String = "policy"

private val Enforced: Path = Path.parse("policy://server.yaml")

private val Kept: Path = Path.parse("config://server.yaml")

private val Application.files: KatalogFileSystem get() = checkNotNull(host.addons.find(FileSystem))

private suspend fun refusalOf(scope: CoroutineScope, place: HostPath, enforced: HostPath): StartFailure? {
    val application = studio(scope) {
        install(FileSystem) { directories(shared = enforced) { portableRoot = place } }
    }
    val failure = application.start().failureOrNull()
    val _ = application.stop()
    return failure
}

class SharedPolicyTest : FunSpec({
    context("the policy of an administrator") {
        test("refuses the start when it belongs to the user, whatever its permissions say at the moment") {
            val place = folder().host()
            val shared = enforcing(folder())
            val enforced = shared.host()
            shared.protect()
            val isOfAdministrator = Administrators.OfThisSystem.isOnlyTheirs(shared.info())
            scoped { scope ->
                val refusal = refusalOf(scope, place, enforced)
                (refusal is StartFailure.AddonFailed) shouldBe !isOfAdministrator
            }
            shared.unprotect()
        }

        test("refuses the start when it cannot be read") {
            val place = folder().host()
            val shared = enforcing(folder())
            val policy = shared.directory(POLICY)
            val enforced = shared.host()
            if (policy.info().permissions != null) {
                policy.setPermissions(permissions("---------"))
                val logging = RecordingLogging()
                scoped { scope ->
                    val application = studio(scope, logging) {
                        install(FileSystem) {
                            changeablePolicy = ChangeablePolicy.Warn
                            directories(shared = enforced) { portableRoot = place }
                        }
                    }
                    val failure = application.start().failureOrNull()
                    failure.shouldBeInstanceOf<StartFailure.AddonFailed>()
                    val _ = application.stop()
                }
                logging.messages shouldContain "The policy of an administrator could not be checked"
                policy.setPermissions(permissions("rwx------"))
            }
        }

        test("stays in force beside a storage in memory, which degrades the health") {
            val occupied = folder().file("occupied")
            occupied.write(TEXT)
            val blocked = occupied.host()
            val enforced = enforcing(folder()).host()
            scoped { scope ->
                val application = studio(scope) {
                    install(FileSystem) {
                        isVolatileAllowed = true
                        changeablePolicy = ChangeablePolicy.Warn
                        directories(shared = enforced) { portableRoot = blocked }
                    }
                }
                application.start().failureOrNull() shouldBe null
                application.files.writeText(Kept, TEXT).getOrNull()
                application.files.readText(Enforced).getOrNull() shouldBe TEXT
                application.host.health().status shouldBe HealthStatus.Degraded
                val _ = application.stop()
            }
        }
    }
})
