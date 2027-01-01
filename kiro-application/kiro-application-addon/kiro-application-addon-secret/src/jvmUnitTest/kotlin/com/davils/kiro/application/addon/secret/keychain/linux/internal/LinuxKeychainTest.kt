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
@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.secret.keychain.linux.internal

import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.addon.secret.keychain.keepsItsContract
import com.davils.kiro.platform.foreign.dbus.DbusConnectors
import com.davils.kiro.platform.foreign.dbus.DbusMock
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val ERROR: String = "org.freedesktop.DBus.Error"

private val isPosix: Boolean = DbusConnectors.descriptors(isNativeAllowed = true) != null

private val Entry: KeychainEntry = KeychainEntry(service = "s", account = "a")

private val Value: SecretBytes = SecretBytes.copyOf(byteArrayOf(1, 2, 3))

private val Newer: SecretBytes = SecretBytes.copyOf(byteArrayOf(4))

private suspend fun withService(
    service: SecretServiceMock,
    promptTimeout: Duration = 2.minutes,
    test: suspend (LinuxKeychain) -> Unit,
) {
    withBus(bus = service.bus, promptTimeout = promptTimeout, test = test)
}

private suspend fun withBus(
    bus: DbusMock,
    promptTimeout: Duration = 2.minutes,
    test: suspend (LinuxKeychain) -> Unit,
) {
    scoped { scope ->
        bus.use { open ->
            open.start(scope)
            val keychain = LinuxKeychain(
                environment = open.environment,
                timeout = 500.milliseconds,
                promptTimeout = promptTimeout,
            )
            test(keychain)
        }
    }
}

class LinuxKeychainTest : FunSpec({
    context("the Secret Service of a Linux desktop") {
        test("keeps a value, which crosses the bus encrypted") {
            val service = SecretServiceMock()
            withService(service) { keychain ->
                keepsItsContract(keychain, "s")
                "$keychain" shouldBe "LinuxKeychain"
            }
        }

        test("that runs already is used, although the bus cannot start it") {
            val service =
                SecretServiceMock(hasService = false, isRunning = true, refusal = "$ERROR.ServiceUnknown")
            withService(service) { keychain -> keepsItsContract(keychain, "s") }
            service.bus.callsOf("StartServiceByName") shouldBe emptyList()
        }

        test("is absent without a bus, without a service and without a collection") {
            val alone = LinuxKeychain(environment = { null })
            alone.load(Entry).failureOrNull() shouldBe KeychainFailure.Absent
            withService(SecretServiceMock(hasService = false, refusal = "$ERROR.ServiceUnknown")) { keychain ->
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Absent
            }
            withService(SecretServiceMock(hasCollection = false)) { keychain ->
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Absent
                keychain.store(Entry, Value).failureOrNull() shouldBe KeychainFailure.Absent
            }
        }

        test("that is there but does not start is unavailable, never absent").config(enabled = isPosix) {
            withService(SecretServiceMock(hasService = false, refusal = "$ERROR.TimedOut")) { keychain ->
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Unavailable
            }
            DbusMock(greeting = "REJECTED") {}.use { bus ->
                withBus(bus) { keychain ->
                    keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Unavailable
                }
            }
        }

        test("listens to no answer but the one of its own prompt") {
            val service = SecretServiceMock(isLocked = true, isDismissing = true, isForged = true)
            withService(service) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe KeychainFailure.Locked
            }
        }

        test("is unlocked by the user when it is locked") {
            withService(SecretServiceMock(isLocked = true)) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                keychain.load(Entry).getOrNull() shouldBe Value
            }
        }

        test("asks for a locked collection even when the service does not name what lies in it") {
            val service = SecretServiceMock().apply { isNaming = false }
            withService(service) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                service.lock(LOGIN)
                keychain.load(Entry).getOrNull() shouldBe Value
                service.prompts shouldBe 1
                service.lock(LOGIN)
                service.isDismissing = true
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Locked
                keychain.delete(Entry).failureOrNull() shouldBe KeychainFailure.Locked
            }
        }

        test("says when another collection may hold what it does not find") {
            val service = SecretServiceMock().apply { isNaming = false }
            withService(service) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                keychain.isHiding() shouldBe false
                service.standard = OTHER
                service.lock(LOGIN)
                keychain.load(Entry) shouldBe Outcome.Success(null)
                keychain.isHiding() shouldBe true
                service.prompts shouldBe 0
            }
            LinuxKeychain(environment = { null }).isHiding() shouldBe true
        }

        test("keeps a value where it lies when another collection becomes the standard one") {
            val service = SecretServiceMock()
            withService(service) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                service.standard = OTHER
                keychain.store(Entry, Newer).failureOrNull() shouldBe null
                service.paths.size shouldBe 1
                keychain.load(Entry).getOrNull() shouldBe Newer
                service.standard = LOGIN
                keychain.load(Entry).getOrNull() shouldBe Newer
            }
        }

        test("reads the value written last when two collections have one, and leaves one") {
            val service = SecretServiceMock()
            withService(service) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                service.duplicate(OTHER)
                service.forget(LOGIN)
                keychain.store(Entry, Newer).failureOrNull() shouldBe null
                service.restore()
                service.standard = LOGIN
                keychain.load(Entry).getOrNull() shouldBe Newer
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                service.paths.size shouldBe 1
                keychain.load(Entry).getOrNull() shouldBe Value
                service.duplicate(LOGIN)
                keychain.delete(Entry).failureOrNull() shouldBe null
                service.paths shouldBe emptySet()
            }
        }

        test("keeps the value it wrote when a collection has it twice") {
            val service = SecretServiceMock()
            withService(service) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                service.repeatLast()
                keychain.store(Entry, Newer).failureOrNull() shouldBe null
                service.paths.size shouldBe 1
                keychain.load(Entry).getOrNull() shouldBe Newer
                service.repeatLast()
                service.isConfirming = true
                service.standard = LOGIN
                keychain.store(Entry, Value).failureOrNull() shouldBe null
                service.paths.size shouldBe 1
                keychain.load(Entry).getOrNull() shouldBe Value
            }
        }

        test("does not wait for the user when the bus is gone").config(timeout = 20.seconds) {
            val service = SecretServiceMock(isLocked = true).apply { isLeaving = true }
            withService(service) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe KeychainFailure.Unavailable
            }
        }

        test("waits longer for a search, during which the service may ask the user itself") {
            val service = SecretServiceMock().apply { isSearching = true }
            withService(service, promptTimeout = 200.milliseconds) { keychain ->
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Locked
            }
        }

        test("is refused when it answers the session with something else") {
            withService(SecretServiceMock(isConfused = true)) { keychain ->
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Unavailable
            }
        }

        test("stays locked when the user dismisses the prompt") {
            withService(SecretServiceMock(isLocked = true, isDismissing = true)) { keychain ->
                keychain.store(Entry, Value).failureOrNull() shouldBe KeychainFailure.Locked
            }
        }

        test("is not trusted when it offers a key that protects nothing") {
            withService(SecretServiceMock(peer = byteArrayOf(1))) { keychain ->
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Unavailable
            }
        }

        test("that does not answer is unavailable") {
            withService(SecretServiceMock(isSilent = true)) { keychain ->
                keychain.load(Entry).failureOrNull() shouldBe KeychainFailure.Unavailable
            }
        }
    }
})
