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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.ui.transfer.picker.internal

import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kiro.ui.transfer.content.internal.BrowserTransferFile
import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePicker
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.pickedFiles
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.await
import kotlin.js.Promise

internal object BrowserFilePicker : FilePicker {
    override suspend fun pick(request: FileRequest): Outcome<List<TransferFile>, FilePickerFailure> {
        val accepted = request.extensions.joinToString(separator = ",") { ending -> ".$ending" }
        val files = filesFrom(accept = accepted, isMultiple = request.isMultiple).await<JsAny?>()
            ?: return Outcome.Failure(FilePickerFailure.Denied)
        val count = minOf(countOf(files), Limits.MAX_FILES + 1)
        return pickedFiles(picked = List(count) { index -> fileAt(files, index) }, file = ::BrowserTransferFile)
    }

    override suspend fun pickDirectory(request: DirectoryRequest): Outcome<TransferFile?, FilePickerFailure> =
        Outcome.Failure(FilePickerFailure.Unavailable)

    override fun toString(): String = "BrowserFilePicker"
}

@JsFun(
    """(accept, isMultiple) => new Promise((resolve) => {
        const activation = navigator.userActivation;
        if (activation && !activation.isActive) { resolve(null); return; }
        const input = document.createElement("input");
        input.type = "file";
        input.accept = accept;
        input.multiple = isMultiple;
        input.style.display = "none";
        const end = (files) => { input.remove(); resolve(files); };
        input.addEventListener("change", () => end(Array.from(input.files)));
        input.addEventListener("cancel", () => end([]));
        document.body.append(input);
        input.click();
    })""",
)
private external fun filesFrom(accept: String, isMultiple: Boolean): Promise<JsAny?>

@JsFun("(files) => files.length")
private external fun countOf(files: JsAny): Int

@JsFun("(files, index) => files[index]")
private external fun fileAt(files: JsAny, index: Int): JsAny
