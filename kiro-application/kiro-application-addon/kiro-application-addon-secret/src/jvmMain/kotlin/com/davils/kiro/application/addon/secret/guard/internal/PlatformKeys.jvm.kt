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

package com.davils.kiro.application.addon.secret.guard.internal

import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.linux.internal.LinuxKeychain
import com.davils.kiro.application.addon.secret.keychain.macos.internal.MacosKeychain
import com.davils.kiro.application.addon.secret.keychain.macos.internal.SecurityItems
import com.davils.kiro.application.addon.secret.keychain.windows.internal.CredentialManager
import com.davils.kiro.application.addon.secret.keychain.windows.internal.WindowsKeychain
import com.davils.kiro.platform.foreign.Foreign
import com.davils.knot.platform.OperatingSystem
import com.davils.kore.core.annotation.DavilsInternal

internal actual fun platformKeys(service: String): PlatformKeys = keysOf(
    system = OperatingSystem.resolve(System.getProperty("os.name")),
    isNativeAllowed = Foreign.isAllowed,
    service = service,
)

internal fun keysOf(system: OperatingSystem?, isNativeAllowed: Boolean, service: String): PlatformKeys {
    val keychain: Keychain? = when (system) {
        OperatingSystem.MacOs -> MacosKeychain(SecurityItems)
        OperatingSystem.Windows -> WindowsKeychain(CredentialManager)
        OperatingSystem.Linux -> LinuxKeychain()
        OperatingSystem.Wasm, null -> null
    }
    val isNative = keychain is MacosKeychain || keychain is WindowsKeychain
    return PlatformKeys(
        keychain = keychain,
        console = ConsolePrompt.of(service),
        isObstructed = isNative && !isNativeAllowed,
        isRoaming = system == OperatingSystem.Windows,
    )
}
