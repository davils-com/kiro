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
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

internal class FileExclusion(
    private val files: FileSystem,
    private val directory: Path,
    private val guard: Path,
    private val timeout: Duration,
) {
    suspend fun <T> run(onFailure: (FileResult.Failure) -> Nothing, block: suspend () -> T): T {
        val lock = when (val acquired = acquired()) {
            is FileResult.Success -> acquired.value
            is FileResult.Failure -> onFailure(acquired)
        }
        try {
            return block()
        } finally {
            withContext(NonCancellable) { lock.release() }
        }
    }

    private suspend fun acquired(): FileResult<FileLock> {
        val created = files.createDirectory(directory)
        if (created is FileResult.Failure) return created
        val placed = files.write(path = guard, bytes = ByteString(), mode = WriteMode.CreateNew)
        val isMissing = placed is FileResult.Failure && placed.failure != FileFailure.AlreadyExists
        return placed.takeIf { isMissing } as? FileResult.Failure ?: files.lock(path = guard, timeout = timeout)
    }
}
