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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.katalog.core.file.FileAttributes
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.WriteMode
import com.davils.katalog.core.memory.MemoryProvider
import com.davils.katalog.core.memory.memoryProvider
import com.davils.katalog.core.path.RelativePath
import com.davils.katalog.core.provider.AppendableProvider
import com.davils.katalog.core.provider.DirectoryEntry
import com.davils.katalog.core.provider.LinkProvider
import com.davils.katalog.core.provider.LockableProvider
import com.davils.katalog.core.provider.MovableProvider
import com.davils.katalog.core.provider.PermissionProvider
import com.davils.katalog.core.provider.ProviderLock
import com.davils.katalog.core.provider.ProviderResult
import com.davils.katalog.core.provider.WatchableProvider
import com.davils.katalog.core.provider.WritableProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

private const val GONE: String = "The disk is gone"

private const val BROKEN: String = "instance"

internal class KeptProvider(private val provider: MemoryProvider = memoryProvider()) :
    WritableProvider by provider,
    AppendableProvider by provider,
    MovableProvider by provider,
    WatchableProvider by provider,
    LockableProvider by provider,
    PermissionProvider by provider,
    LinkProvider by provider {
    var isBroken: Boolean = false

    var isLockRefused: Boolean = false

    override suspend fun attributes(path: RelativePath): ProviderResult<FileAttributes> =
        broken(path) ?: provider.attributes(path)

    override suspend fun list(path: RelativePath): ProviderResult<List<DirectoryEntry>> = provider.list(path)

    override fun read(
        path: RelativePath,
        offset: Long,
        length: Long?,
        chunkSize: Int,
    ): Flow<ProviderResult<ByteString>> =
        provider.read(path = path, offset = offset, length = length, chunkSize = chunkSize)

    override suspend fun write(
        path: RelativePath,
        chunks: Flow<ByteString>,
        mode: WriteMode,
        maxSize: Long,
    ): ProviderResult<FileAttributes> =
        broken(path) ?: provider.write(path = path, chunks = chunks, mode = mode, maxSize = maxSize)

    override suspend fun createDirectory(path: RelativePath): ProviderResult<FileAttributes> =
        broken(path) ?: provider.createDirectory(path)

    override suspend fun delete(path: RelativePath): ProviderResult<Unit> = provider.delete(path)

    override suspend fun lock(path: RelativePath, isShared: Boolean, timeout: Duration): ProviderResult<ProviderLock> {
        val refused = ProviderResult.Failure(FileFailure.Unavailable(GONE)).takeIf { _ ->
            isLockRefused && isOurs(path)
        }
        return refused ?: provider.lock(path = path, isShared = isShared, timeout = timeout)
    }

    override suspend fun close() = Unit

    private fun isOurs(path: RelativePath): Boolean = "$path" == BROKEN || "$path".startsWith("$BROKEN/")

    private fun broken(path: RelativePath): ProviderResult.Failure? {
        val isAffected = isBroken && isOurs(path)
        return ProviderResult.Failure(FileFailure.Unavailable(GONE)).takeIf { _ -> isAffected }
    }
}
