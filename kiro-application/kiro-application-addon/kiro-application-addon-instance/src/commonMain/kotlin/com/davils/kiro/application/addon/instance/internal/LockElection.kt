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

package com.davils.kiro.application.addon.instance.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileLock
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.WriteMode
import com.davils.katalog.core.write
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration

internal class LockElection(private val installation: Installation) : Election {
    private val files: FileSystem get() = installation.files

    private val places: Places get() = installation.places

    override suspend fun elect(): Seat {
        if (!isPrepared()) return Seat.Broken
        return when (val acquired = files.lock(path = places.guard, timeout = Duration.ZERO)) {
            is FileResult.Success -> held(acquired.value)
            is FileResult.Failure -> seatOf(acquired.failure)
        }
    }

    private suspend fun isPrepared(): Boolean {
        val created = files.createDirectory(places.directory)
        if (created is FileResult.Failure) return false
        val placed = files.write(path = places.guard, bytes = ByteString(), mode = WriteMode.CreateNew)
        val failure = (placed as? FileResult.Failure)?.failure
        return failure == null || failure == FileFailure.AlreadyExists
    }

    private fun held(lock: FileLock): Seat = Seat.Held { withContext(NonCancellable) { lock.release() } }

    private fun seatOf(failure: FileFailure): Seat {
        val isBusy = failure == FileFailure.Locked || failure is FileFailure.TimedOut
        return Seat.Taken.takeIf { _ -> isBusy } ?: Seat.Broken
    }
}
