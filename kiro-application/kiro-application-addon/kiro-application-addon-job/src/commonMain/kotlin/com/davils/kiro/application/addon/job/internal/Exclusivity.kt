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

package com.davils.kiro.application.addon.job.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileAttributes
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileLock
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.WriteMode
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.write
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

internal class Exclusivity(private val files: FileSystem) {
    private var lock: FileLock? = null
    private var stamp: FileAttributes? = null

    suspend fun isKept(): Boolean {
        val isHeld = lock?.isHeld == true
        return isHeld && isUnchanged(files.stat(Places.guard))
    }

    suspend fun attempt(): Attempt {
        val unprepared = preparationFailure()
        if (unprepared != null) return Attempt.Broken(unprepared)
        val before = files.stat(Places.guard).getOrNull()
        return withContext(NonCancellable) { taken(before) }
    }

    suspend fun release() {
        val held = lock
        lock = null
        withContext(NonCancellable) { held?.release() }
    }

    private suspend fun taken(before: FileAttributes?): Attempt =
        when (val acquired = files.lock(path = Places.guard, timeout = Duration.ZERO)) {
            is FileResult.Success -> held(acquired.value, before)
            is FileResult.Failure -> attemptOf(acquired.failure)
        }

    private suspend fun preparationFailure(): FileFailure? {
        val created = files.createDirectory(Places.directory)
        if (created is FileResult.Failure) return created.failure
        val placed = files.write(path = Places.guard, bytes = ByteString(), mode = WriteMode.CreateNew)
        val failure = (placed as? FileResult.Failure)?.failure
        return failure.takeUnless { found -> found == FileFailure.AlreadyExists }
    }

    private suspend fun held(acquired: FileLock, before: FileAttributes?): Attempt {
        lock = acquired
        stamp = before
        if (isUnchanged(files.stat(Places.guard))) return Attempt.Acquired
        release()
        return Attempt.Busy
    }

    private fun isUnchanged(found: FileResult<FileAttributes>): Boolean = when (found) {
        is FileResult.Success -> isSame(found = found.value, known = stamp)
        is FileResult.Failure -> found.failure != FileFailure.NotFound
    }

    private fun isSame(found: FileAttributes, known: FileAttributes?): Boolean {
        val isNew = known?.createdAt != found.createdAt || known?.modifiedAt != found.modifiedAt
        return known == null || !isNew
    }

    private fun attemptOf(failure: FileFailure): Attempt {
        val isBusy = failure == FileFailure.Locked || failure is FileFailure.TimedOut
        return Attempt.Busy.takeIf { isBusy } ?: Attempt.Broken(failure)
    }

    sealed interface Attempt {
        object Acquired : Attempt

        object Busy : Attempt

        class Broken(val failure: FileFailure) : Attempt
    }
}
