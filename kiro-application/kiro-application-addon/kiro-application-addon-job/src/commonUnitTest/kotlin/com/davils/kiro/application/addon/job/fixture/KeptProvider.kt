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

package com.davils.kiro.application.addon.job.fixture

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

private const val GONE: String = "The disk is gone"

internal class KeptProvider(private val provider: MemoryProvider = memoryProvider()) :
    WritableProvider by provider,
    AppendableProvider by provider,
    MovableProvider by provider,
    WatchableProvider by provider,
    LockableProvider by provider,
    PermissionProvider by provider,
    LinkProvider by provider {
    private val holds: MutableStateFlow<List<RevocableLock>> = MutableStateFlow(emptyList())

    var isBroken: Boolean = false

    var isMoveBroken: Boolean = false

    var isLockRefused: Boolean = false

    var isDeleteBroken: Boolean = false

    var onLock: () -> Unit = {}

    val isLocked: Boolean get() = holds.value.any { hold -> hold.isHeld }

    fun revokeLocks() {
        holds.value.forEach { hold -> hold.isRevoked = true }
    }

    suspend fun releaseLocks() {
        holds.value.forEach { hold -> hold.release() }
    }

    override suspend fun attributes(path: RelativePath): ProviderResult<FileAttributes> =
        broken() ?: provider.attributes(path)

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
        broken() ?: provider.write(path = path, chunks = chunks, mode = mode, maxSize = maxSize)

    override suspend fun move(
        source: RelativePath,
        target: RelativePath,
        isOverwriting: Boolean,
    ): ProviderResult<FileAttributes> {
        val refused = ProviderResult.Failure(FileFailure.Unavailable(GONE)).takeIf { isMoveBroken }
        return refused ?: provider.move(source = source, target = target, isOverwriting = isOverwriting)
    }

    override suspend fun createDirectory(path: RelativePath): ProviderResult<FileAttributes> =
        broken() ?: provider.createDirectory(path)

    override suspend fun delete(path: RelativePath): ProviderResult<Unit> {
        val refused = ProviderResult.Failure(FileFailure.Unavailable(GONE)).takeIf { isDeleteBroken }
        return refused ?: provider.delete(path)
    }

    override suspend fun lock(path: RelativePath, isShared: Boolean, timeout: Duration): ProviderResult<ProviderLock> {
        val refused = ProviderResult.Failure(FileFailure.Unavailable(GONE)).takeIf { isLockRefused }
        val result = refused ?: provider.lock(path = path, isShared = isShared, timeout = timeout)
        val held = (result as? ProviderResult.Success)?.value ?: return result
        val hold = RevocableLock(held)
        holds.update { current -> current + hold }
        onLock()
        return ProviderResult.Success(hold)
    }

    override suspend fun close() = Unit

    private fun broken(): ProviderResult.Failure? =
        ProviderResult.Failure(FileFailure.Unavailable(GONE)).takeIf { isBroken }

    private class RevocableLock(private val lock: ProviderLock) : ProviderLock {
        var isRevoked: Boolean = false

        override val isShared: Boolean get() = lock.isShared

        override val isHeld: Boolean get() = lock.isHeld && !isRevoked

        override suspend fun release() {
            lock.release()
        }
    }
}
