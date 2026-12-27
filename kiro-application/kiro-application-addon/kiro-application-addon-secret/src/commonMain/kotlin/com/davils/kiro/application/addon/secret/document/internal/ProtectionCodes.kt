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
package com.davils.kiro.application.addon.secret.document.internal

import com.davils.kiro.application.addon.secret.Protection

internal object ProtectionCodes {
    private val codes: Map<Protection, Int> = mapOf(
        Protection.Passphrase to 1,
        Protection.Browser to 2,
        Protection.Keychain to 3,
        Protection.KeyService to 4,
    )

    fun of(protection: Protection): Int = codes.getValue(protection)

    fun protectionOf(code: Int): Protection? = codes.entries.firstOrNull { entry -> entry.value == code }?.key
}
