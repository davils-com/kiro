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
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.write
import com.davils.kiro.application.addon.secret.Limits
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.document.internal.VaultDocument
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.document.internal.VaultMark
import com.davils.kore.core.outcome.getOrNull
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val ROAMING: String = "data"

private const val LOCAL: String = "state"

private val patience: Duration = 10.seconds

internal class VaultFiles(private val files: FileSystem, isRoaming: Boolean = false) {
    private val isMoving: Boolean = isRoaming && files.mount(Scheme.of(LOCAL)) != null
    private val place: VaultPlace = VaultPlace(LOCAL.takeIf { isMoving } ?: ROAMING)
    private val former: VaultPlace? = VaultPlace(ROAMING).takeIf { isMoving }

    suspend fun stamp(): FileStamp? = stampOf(home().vault)

    suspend fun read(): KeptVault? = readAt(home().vault)

    suspend fun isMarked(): Boolean = stampOf(place.mark) != null

    suspend fun mark(): VaultMark? {
        val stamp = stampOf(place.mark)
        val isReadable = stamp != null && stamp.size <= VaultMark.MAX_BYTES
        if (!isReadable) return null
        val bytes = answered(files.readBytes(place.mark))
        return guarded { VaultMark.read(bytes) }.getOrNull()
    }

    suspend fun mark(mark: VaultMark) {
        val _ = answered(files.write(path = place.mark, bytes = mark.encoded()))
    }

    suspend fun unmark() {
        delete(place.mark)
    }

    suspend fun write(bytes: ByteString): FileStamp = writeAt(home(), bytes)

    suspend fun begin(bytes: ByteString): FileStamp = writeAt(place, bytes)

    suspend fun isStray(header: VaultHeader): Boolean {
        val old = former?.takeIf { _ -> header.protection == Protection.Keychain } ?: return false
        return isAt(old, header.vaultId)
    }

    suspend fun house(vault: VaultDocument): FileStamp? {
        val old = former ?: return null
        return exclusively(old) {
            val stamp = stampOf(place.vault) ?: begin(vault.encoded())
            delete(old.vault)
            stamp
        }
    }

    suspend fun abandon(vaultId: ByteString) {
        val old = former?.takeIf { found -> isAt(found, vaultId) } ?: return
        exclusively(old) { delete(old.vault) }
    }

    suspend fun <T> exclusively(block: suspend () -> T): T = exclusively(place, block)

    private suspend fun home(): VaultPlace {
        val old = former?.takeIf { found -> stampOf(place.vault) == null && stampOf(found.vault) != null }
        return old ?: place
    }

    private suspend fun isAt(old: VaultPlace, vaultId: ByteString): Boolean {
        val found = guarded { readAt(old.vault) }
        return found.getOrNull()?.vaultId == vaultId
    }

    private suspend fun writeAt(place: VaultPlace, bytes: ByteString): FileStamp {
        if (bytes.size > Limits.MAX_VAULT_BYTES) refuse(SecretFailure.TooLarge)
        return FileStamp.of(answered(files.write(path = place.vault, bytes = bytes)))
    }

    private suspend fun <T> exclusively(place: VaultPlace, block: suspend () -> T): T {
        val exclusion = FileExclusion(
            files = files,
            directory = place.directory,
            guard = place.lock,
            timeout = patience,
        )
        return exclusion.run(onFailure = { _ -> refuse(SecretFailure.Unavailable) }, block = block)
    }

    private suspend fun readAt(path: Path): KeptVault? {
        val stamp = stampOf(path) ?: return null
        if (stamp.size > Limits.MAX_VAULT_BYTES) refuse(SecretFailure.Damaged)
        val bytes = answered(files.readBytes(path))
        return KeptVault(document = VaultDocument.read(bytes), stamp = stamp)
    }

    private suspend fun stampOf(path: Path): FileStamp? = when (val found = files.stat(path)) {
        is FileResult.Success -> FileStamp.of(found.value)
        is FileResult.Failure -> missing(found.failure)
    }

    private suspend fun delete(path: Path) {
        val deleted = files.delete(path)
        if (deleted is FileResult.Failure) missing(deleted.failure)
    }

    private fun <T> answered(result: FileResult<T>): T = result.getOrNull() ?: refuse(SecretFailure.Unavailable)

    private fun missing(failure: FileFailure): Nothing? {
        if (failure != FileFailure.NotFound) refuse(SecretFailure.Unavailable)
        return null
    }
}
