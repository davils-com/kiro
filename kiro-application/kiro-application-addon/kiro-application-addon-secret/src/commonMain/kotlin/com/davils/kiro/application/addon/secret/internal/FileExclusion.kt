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
import com.davils.katalog.core.file.FileLock
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.WriteMode
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.write
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val turn: Duration = 1.seconds

internal class FileExclusion(
    private val files: FileSystem,
    private val directory: Path,
    private val guard: Path,
    private val timeout: Duration,
) {
    suspend fun <T> run(onFailure: (FileResult.Failure) -> Nothing, block: suspend () -> T): T {
        val lock = when (val acquired = prepared() ?: acquired(timeout)) {
            is FileResult.Success -> acquired.value
            is FileResult.Failure -> onFailure(acquired)
        }
        try {
            currentCoroutineContext().ensureActive()
            return block()
        } finally {
            withContext(NonCancellable) { lock.release() }
        }
    }

    private suspend fun prepared(): FileResult.Failure? {
        val created = files.createDirectory(directory)
        if (created is FileResult.Failure) return created
        val placed = files.write(path = guard, bytes = ByteString(), mode = WriteMode.CreateNew)
        return (placed as? FileResult.Failure)?.takeUnless { found -> found.failure == FileFailure.AlreadyExists }
    }

    private tailrec suspend fun acquired(left: Duration): FileResult<FileLock> {
        currentCoroutineContext().ensureActive()
        val acquired = withContext(NonCancellable) { files.lock(path = guard, timeout = minOf(a = turn, b = left)) }
        val isBusy = acquired is FileResult.Failure && acquired.failure == FileFailure.Locked
        if (!isBusy || left <= turn) return acquired
        return acquired(left - turn)
    }
}
