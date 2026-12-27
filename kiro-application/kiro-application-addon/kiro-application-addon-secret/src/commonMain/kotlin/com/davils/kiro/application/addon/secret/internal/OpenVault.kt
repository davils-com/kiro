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
package com.davils.kiro.application.addon.secret.internal

import com.davils.kiro.application.addon.secret.document.internal.Directory
import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.guard.internal.Guarded
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuard
import com.davils.krypt.keyset.Keyset
import kotlinx.io.bytestring.ByteString

internal class OpenVault(
    val document: VaultDocument,
    val directory: Directory,
    val keyset: Keyset,
    val guard: KeyGuard,
    val guarded: Guarded,
    val stamp: FileStamp?,
) {
    val header: VaultHeader get() = document.header

    val vaultId: ByteString get() = header.vaultId

    val revision: Long get() = header.revision

    fun with(document: VaultDocument, directory: Directory, stamp: FileStamp?): OpenVault = OpenVault(
        document = document,
        directory = directory,
        keyset = keyset,
        guard = guard,
        guarded = guarded,
        stamp = stamp,
    )

    fun placed(stamp: FileStamp?): OpenVault = with(document = document, directory = directory, stamp = stamp)
}
