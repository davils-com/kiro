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

package com.davils.kiro.ui.transfer.picker.internal

import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.transferFile
import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePicker
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.pickedFiles
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.sync.Mutex

internal class SystemFilePicker(private val dialogs: List<FileDialogs>) : FilePicker {
    private val turn: Mutex = Mutex()

    override suspend fun pick(request: FileRequest): Outcome<List<TransferFile>, FilePickerFailure> =
        alone { chosen(request) }

    override suspend fun pickDirectory(request: DirectoryRequest): Outcome<TransferFile?, FilePickerFailure> =
        alone { chosen(request) }

    override fun toString(): String = "SystemFilePicker(dialogs=${dialogs.size})"

    private suspend fun <T> alone(ask: suspend () -> Outcome<T, FilePickerFailure>): Outcome<T, FilePickerFailure> {
        if (!turn.tryLock()) return Outcome.Failure(FilePickerFailure.Busy)
        try {
            return ask()
        } finally {
            turn.unlock()
        }
    }

    private suspend fun chosen(request: DirectoryRequest): Outcome<TransferFile?, FilePickerFailure> {
        val answer = dialogs.firstNotNullOfOrNull { dialog -> dialog.chooseDirectory(request) }
        return when (answer) {
            null -> Outcome.Failure(FilePickerFailure.Unavailable)
            is Outcome.Failure -> answer
            is Outcome.Success -> Outcome.Success(answer.value?.let { path -> transferFile(path) })
        }
    }

    private suspend fun chosen(request: FileRequest): Outcome<List<TransferFile>, FilePickerFailure> {
        val answer = dialogs.firstNotNullOfOrNull { dialog -> dialog.choose(request) }
        return when (answer) {
            null -> Outcome.Failure(FilePickerFailure.Unavailable)
            is Outcome.Failure -> answer
            is Outcome.Success -> pickedFiles(picked = answer.value) { path -> transferFile(path) }
        }
    }
}
