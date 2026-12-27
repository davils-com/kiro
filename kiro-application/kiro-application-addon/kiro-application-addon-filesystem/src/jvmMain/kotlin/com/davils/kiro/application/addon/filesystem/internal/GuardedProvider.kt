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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.katalog.core.file.FileAttributes
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.path.RelativePath
import com.davils.katalog.core.provider.DirectoryEntry
import com.davils.katalog.core.provider.ProviderHint
import com.davils.katalog.core.provider.ProviderResult
import com.davils.katalog.core.provider.WatchableProvider
import com.davils.katalog.files.FileKey
import com.davils.katalog.local.LocalProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.transformLatest
import kotlinx.io.bytestring.ByteString

internal class GuardedProvider(
    private val identity: suspend () -> FileKey?,
    private val open: () -> LocalProvider,
) : WatchableProvider {
    private val current: MutableStateFlow<Door> = MutableStateFlow(Door.Absent)

    suspend fun found(): FileKey? = identity()

    suspend fun settle(key: FileKey?): Boolean {
        if (key == null) leave()
        return key == null || isAdmitted(key)
    }

    suspend fun withhold() {
        if (current.value != Door.Absent) moved(Door.Withheld)
    }

    override suspend fun attributes(path: RelativePath): ProviderResult<FileAttributes> =
        within { provider -> provider.attributes(path) }

    override suspend fun list(path: RelativePath): ProviderResult<List<DirectoryEntry>> =
        within { provider -> provider.list(path) }

    override fun read(
        path: RelativePath,
        offset: Long,
        length: Long?,
        chunkSize: Int,
    ): Flow<ProviderResult<ByteString>> = when (val door = current.value) {
        is Door.Open -> door.provider.read(path = path, offset = offset, length = length, chunkSize = chunkSize)
        is Door.Closed -> flowOf(ProviderResult.Failure(door.failure))
    }

    override suspend fun watch(): ProviderResult<Flow<ProviderHint>> {
        val begun = current.value
        return ProviderResult.Success(
            current.transformLatest { door ->
                if (door != begun) emit(ProviderHint.Resync(RelativePath.EMPTY, isRecursive = true))
                if (door is Door.Open) follow(door)
            },
        )
    }

    override suspend fun close() {
        moved(Door.Absent)
    }

    private suspend fun FlowCollector<ProviderHint>.follow(door: Door.Open) {
        when (val watched = door.provider.watch()) {
            is ProviderResult.Success -> emitAll(watched.value)
            is ProviderResult.Failure -> Unit
        }
        check(current.value != door) { "The watch of a shared directory ended" }
    }

    private suspend fun isAdmitted(key: FileKey): Boolean {
        val door = current.value
        if (door is Door.Open && door.key == key) return true
        val provider = open()
        val _ = provider.attributes(RelativePath.EMPTY)
        val isSame = identity() == key
        if (isSame) moved(Door.Open(provider, key))
        if (!isSame) provider.close()
        return isSame
    }

    private suspend fun leave() {
        val next = when (current.value) {
            is Door.Open -> Door.Withheld

            Door.Withheld,
            Door.Absent,
            -> Door.Absent
        }
        moved(next)
    }

    private suspend fun moved(next: Door) {
        val before = current.getAndUpdate { next }
        if (before is Door.Open && before != next) before.provider.close()
    }

    private suspend fun <T> within(block: suspend (LocalProvider) -> ProviderResult<T>): ProviderResult<T> =
        when (val door = current.value) {
            is Door.Open -> block(door.provider)
            is Door.Closed -> ProviderResult.Failure(door.failure)
        }

    private sealed interface Door {
        class Open(val provider: LocalProvider, val key: FileKey) : Door

        sealed interface Closed : Door {
            val failure: FileFailure
        }

        object Absent : Closed {
            override val failure: FileFailure get() = FileFailure.NotFound
        }

        object Withheld : Closed {
            override val failure: FileFailure = FileFailure.Unavailable("withheld")
        }
    }
}
