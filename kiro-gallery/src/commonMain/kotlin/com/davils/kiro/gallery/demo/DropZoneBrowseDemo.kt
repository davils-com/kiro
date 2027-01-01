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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.dropzone.DropZone
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.drag.accepting
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.launch

private const val NOTHING: String = "Nothing picked."

@Composable
internal fun DropZoneBrowseDemo() {
    var note by remember { mutableStateOf("Drop a file, paste one or click the area.") }
    val picker = LocalFilePicker.current
    val scope = rememberCoroutineScope()
    val show = { files: List<TransferFile> -> note = files.joinToString { file -> file.name }.ifEmpty { NOTHING } }
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DropZone(
            accepts = accepting(TransferKind.Files),
            onTransfer = { content ->
                show(content.files)
                true
            },
            onBrowse = {
                scope.launch {
                    when (val picked = picker.pick(FileRequest(isMultiple = true))) {
                        is Outcome.Success -> show(picked.value)
                        is Outcome.Failure -> note = noteOf(picked.failure)
                    }
                }
            },
        )
        Text(note, color = theme.colors.content.subtle)
    }
}

private fun noteOf(failure: FilePickerFailure): String = when (failure) {
    FilePickerFailure.Busy -> "The file dialog is already open, maybe behind this window."
    FilePickerFailure.Denied -> "The browser did not allow the file dialog."
    FilePickerFailure.TooLarge -> "Those are too many files at once."
    FilePickerFailure.Unavailable -> "This system offers no file dialog."
    FilePickerFailure.NotWritten -> "The file could not be written there."
}
