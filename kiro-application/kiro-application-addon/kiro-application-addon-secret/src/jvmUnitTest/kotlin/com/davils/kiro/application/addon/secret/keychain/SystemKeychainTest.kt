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
package com.davils.kiro.application.addon.secret.keychain

import com.davils.kiro.application.addon.secret.guard.internal.keysOf
import com.davils.knot.platform.OperatingSystem
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import java.util.UUID

private const val ALLOWED: String = "KIRO_KEYCHAIN_TESTS"

private const val TRUE: String = "true"

private val system: OperatingSystem? = OperatingSystem.resolve(System.getProperty("os.name"))

private val isRunner: Boolean = System.getenv("GITHUB_ACTIONS") == TRUE && system == OperatingSystem.Windows

class SystemKeychainTest : FunSpec({
    test("the keychain of this system keeps its contract")
        .config(enabled = isRunner || System.getenv(ALLOWED) == TRUE) {
            val keys = keysOf(system = system, isNativeAllowed = true, service = "test")
            keepsItsContract(keys.keychain.shouldNotBeNull(), "com.davils.kiro.test.${UUID.randomUUID()}")
        }
})
