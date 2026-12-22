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

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.write
import com.davils.kiro.application.addon.secret.Limits
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val directory: Path = Path.parse("data://secrets")

private val vault: Path = Path.parse("data://secrets/vault.krypt")

private val guard: Path = Path.parse("data://secrets/vault.lock")

private val patience: Duration = 10.seconds

internal class VaultFiles(private val files: FileSystem) {
    private val exclusion: FileExclusion =
        FileExclusion(files = files, directory = directory, guard = guard, timeout = patience)

    suspend fun stamp(): FileStamp? = when (val found = files.stat(vault)) {
        is FileResult.Success -> FileStamp.of(found.value)
        is FileResult.Failure -> missing(found.failure)
    }

    suspend fun read(): KeptVault? {
        val stamp = stamp() ?: return null
        if (stamp.size > Limits.MAX_VAULT_BYTES) refuse(SecretFailure.Damaged)
        val bytes = answered(files.readBytes(vault))
        return KeptVault(document = VaultDocument.read(bytes), stamp = stamp)
    }

    suspend fun write(bytes: ByteString): FileStamp {
        if (bytes.size > Limits.MAX_VAULT_BYTES) refuse(SecretFailure.TooLarge)
        return FileStamp.of(answered(files.write(path = vault, bytes = bytes)))
    }

    suspend fun delete() {
        val deleted = files.delete(vault)
        if (deleted is FileResult.Failure) missing(deleted.failure)
    }

    suspend fun <T> exclusively(block: suspend () -> T): T =
        exclusion.run(onFailure = { _ -> refuse(SecretFailure.Unavailable) }, block = block)

    private fun <T> answered(result: FileResult<T>): T = result.getOrNull() ?: refuse(SecretFailure.Unavailable)

    private fun missing(failure: FileFailure): Nothing? {
        if (failure != FileFailure.NotFound) refuse(SecretFailure.Unavailable)
        return null
    }
}
