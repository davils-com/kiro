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
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.writeText
import com.davils.kron.core.JobId
import kotlinx.io.bytestring.decodeToString

internal class RunMarks(private val files: FileSystem, private val telemetry: JobTelemetry) {
    suspend fun read(id: JobId): RunMark? =
        when (val read = files.readBytes(path = Places.markOf(id), length = RunMark.MAX_LENGTH)) {
            is FileResult.Success -> RunMark.parse(read.value.decodeToString())
            is FileResult.Failure -> unread(id, read.failure)
        }

    suspend fun write(id: JobId, mark: RunMark) {
        val written = files.writeText(path = Places.markOf(id), text = mark.text)
        if (written is FileResult.Failure) failed(id, operation = "mark", failure = written.failure)
    }

    suspend fun delete(id: JobId) {
        val deleted = files.delete(Places.markOf(id))
        val failure = (deleted as? FileResult.Failure)?.failure
        if (failure != null && failure != FileFailure.NotFound) failed(id, operation = "unmark", failure = failure)
    }

    private fun unread(id: JobId, failure: FileFailure): RunMark? {
        if (failure == FileFailure.NotFound) return null
        failed(id, operation = "read", failure = failure)
        return null
    }

    private fun failed(id: JobId, operation: String, failure: FileFailure) {
        telemetry.recordFailed(id, operation = operation, failure = failure::class.simpleName.orEmpty())
    }
}
