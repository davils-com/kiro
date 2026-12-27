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
import com.davils.kron.kaml.JobRecordCodec
import com.davils.kron.kaml.RecordDecoding
import com.davils.kron.kaml.RecordLimits
import com.davils.kron.kaml.RecordStorage
import kotlinx.io.bytestring.decodeToString

private const val BYTES_PER_CHARACTER: Long = 4L

private const val INVALID: String = "Invalid"

internal class KatalogRecordStorage(private val files: FileSystem, private val telemetry: JobTelemetry) :
    RecordStorage {
    private val codec: JobRecordCodec = JobRecordCodec()

    override suspend fun read(id: JobId): String? {
        val limit = RecordLimits.MAX_TEXT_LENGTH * BYTES_PER_CHARACTER
        return when (val read = files.readBytes(path = Places.recordOf(id), length = limit + 1)) {
            is FileResult.Success -> textOf(id, read.value.decodeToString())
            is FileResult.Failure -> unread(id, read.failure)
        }
    }

    override suspend fun write(id: JobId, text: String) {
        val temporary = Places.temporaryOf(id)
        val written = files.writeText(path = temporary, text = text)
        if (written is FileResult.Failure) return failed(id, operation = "write", failure = written.failure)
        val moved = files.move(source = temporary, target = Places.recordOf(id), isOverwriting = true)
        if (moved is FileResult.Failure) {
            val _ = files.delete(temporary)
            return failed(id, operation = "move", failure = moved.failure)
        }
        telemetry.recordKept(id)
    }

    override suspend fun delete(id: JobId) {
        val deleted = files.delete(Places.recordOf(id))
        val isGone = deleted is FileResult.Success || (deleted as? FileResult.Failure)?.failure == FileFailure.NotFound
        if (!isGone) return failed(id, operation = "delete", failure = (deleted as FileResult.Failure).failure)
        telemetry.recordKept(id)
    }

    private fun textOf(id: JobId, text: String): String? {
        val decoded = codec.decode(text) as? RecordDecoding.Decoded
        if (decoded != null && decoded.record.id == id) return text
        telemetry.recordUnknown(id, INVALID)
        return null
    }

    private fun unread(id: JobId, failure: FileFailure): String? {
        if (failure != FileFailure.NotFound) telemetry.recordUnknown(id, failure::class.simpleName.orEmpty())
        return null
    }

    private fun failed(id: JobId, operation: String, failure: FileFailure) {
        telemetry.recordFailed(id, operation = operation, failure = failure::class.simpleName.orEmpty())
    }
}
