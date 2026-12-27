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
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds

private const val ERROR: String = "org.freedesktop.DBus.Error"

private val isPosix: Boolean = DbusConnectors.descriptors(isNativeAllowed = true) != null

private val Entry: KeychainEntry = KeychainEntry(service = "s", account = "a")

private val Value: SecretBytes = SecretBytes.copyOf(byteArrayOf(1, 2, 3))

private suspend fun withService(service: SecretServiceMock, test: suspend (LinuxKeychain) -> Unit) {
    withBus(service.bus, test)
}

private suspend fun withBus(bus: DbusMock, test: suspend (LinuxKeychain) -> Unit) {
    scoped { scope ->
        bus.use { open ->
            open.start(scope)
            test(LinuxKeychain(environment = open.environment, timeout = 500.milliseconds))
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
