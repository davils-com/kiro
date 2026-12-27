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
package com.davils.kiro.application.addon.secret.guard.internal

import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.krypt.core.SecretBytes
import kotlinx.io.bytestring.ByteString

internal object KeyNote {
    fun packed(id: ByteString, key: SecretBytes): SecretBytes =
        key.reveal { bytes -> SecretBytes.adopt(id.toByteArray() + bytes) }

    fun unpacked(note: SecretBytes, id: ByteString): SecretBytes? = note.reveal { bytes ->
        val isFitting = bytes.size == VaultHeader.ID_BYTES + RootKey.BYTES &&
            ByteString(data = bytes, startIndex = 0, endIndex = VaultHeader.ID_BYTES) == id
        bytes.takeIf { _ -> isFitting }?.let { found ->
            SecretBytes.adopt(found.copyOfRange(fromIndex = VaultHeader.ID_BYTES, toIndex = found.size))
        }
    }
}
