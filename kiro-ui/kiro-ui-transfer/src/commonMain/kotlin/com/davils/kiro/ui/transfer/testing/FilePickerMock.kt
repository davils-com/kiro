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

package com.davils.kiro.ui.transfer.testing

import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePicker
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.SaveRequest
import com.davils.kore.core.outcome.Outcome

/**
 * A [FilePicker] for tests that picks without a dialog.
 *
 * Provide it through [com.davils.kiro.ui.transfer.picker.LocalFilePicker]. Not thread-safe.
 *
 * @property files what the person picks, or none for a person who cancels.
 * @property failure what every call answers instead of picking, or `null` for a dialog that works.
 * @property directory the directory the person picks, or `null` for a person who cancels.
 * @property isSaving whether the person saves a file, or cancels.
 * @since 1.0.0
 */
public class FilePickerMock(
    public var files: List<TransferFile> = emptyList(),
    public var failure: FilePickerFailure? = null,
    public var directory: TransferFile? = null,
    public var isSaving: Boolean = true,
) : FilePicker {
    private val asked: MutableList<FileRequest> = mutableListOf()
    private val askedDirectories: MutableList<DirectoryRequest> = mutableListOf()
    private val askedTargets: MutableList<SaveRequest> = mutableListOf()
    private val kept: MutableMap<String, ByteArray> = mutableMapOf()

    /**
     * What was asked for so far, the oldest first.
     *
     * @since 1.0.0
     */
    public val requests: List<FileRequest> get() = asked.toList()

    /**
     * The directories asked for so far, the oldest first.
     *
     * @since 1.0.0
     */
    public val directoryRequests: List<DirectoryRequest> get() = askedDirectories.toList()

    /**
     * The files to save asked for so far, the oldest first.
     *
     * @since 1.0.0
     */
    public val saveRequests: List<SaveRequest> get() = askedTargets.toList()

    /**
     * What the person saved so far, by the suggested names.
     *
     * @since 1.0.0
     */
    public val saved: Map<String, ByteArray> get() = kept.mapValues { [_, content] -> content.copyOf() }

    override suspend fun pick(request: FileRequest): Outcome<List<TransferFile>, FilePickerFailure> {
        asked += request
        val refused = failure ?: return Outcome.Success(files)
        return Outcome.Failure(refused)
    }

    override suspend fun pickDirectory(request: DirectoryRequest): Outcome<TransferFile?, FilePickerFailure> {
        askedDirectories += request
        val refused = failure ?: return Outcome.Success(directory)
        return Outcome.Failure(refused)
    }

    override suspend fun save(request: SaveRequest, content: ByteArray): Outcome<Boolean, FilePickerFailure> {
        askedTargets += request
        failure?.let { refused -> return Outcome.Failure(refused) }
        if (isSaving) kept[request.name] = content.copyOf()
        return Outcome.Success(isSaving)
    }
}
