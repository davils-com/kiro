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

package com.davils.kiro.ui.transfer.picker

import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kore.core.outcome.Outcome

/**
 * The dialogs of the system in which a person picks files, such as after a click on a drop zone, or a directory, or
 * says where to save a file.
 *
 * It is the one of the operating system, on Linux through the desktop portal wherever one runs, or the one of the
 * browser. A composable takes it from [LocalFilePicker].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface FilePicker {
    /**
     * Opens the dialog and waits until the person closes it. Call it right after a click or a key, since a browser
     * opens none otherwise. Leaving the coroutine closes the dialog where the system allows it.
     *
     * @param request what the person may pick.
     * @return the files, none when the person cancelled, or why nothing was picked. The files are as untrusted as
     * dropped ones: check their number, their endings and their sizes.
     * @since 1.0.0
     */
    public suspend fun pick(request: FileRequest = FileRequest()): Outcome<List<TransferFile>, FilePickerFailure>

    /**
     * Opens the dialog for a directory and waits until the person closes it. Leaving the coroutine closes the dialog
     * where the system allows it.
     *
     * Windows and macOS have such a dialog, and Linux has it through the desktop portal. Without one, and in a browser,
     * the answer is [FilePickerFailure.Unavailable], so offer a field for the path beside it.
     *
     * @param request what the dialog shows.
     * @return the directory, `null` when the person cancelled, or why nothing was picked. Its place on the disk is the
     * `path` of the file.
     * @since 1.0.0
     */
    public suspend fun pickDirectory(
        request: DirectoryRequest = DirectoryRequest(),
    ): Outcome<TransferFile?, FilePickerFailure>

    /**
     * Opens the dialog that asks where to save a file, waits until the person closes it and writes the file. Call it
     * right after a click or a key. Leaving the coroutine closes the dialog where the system allows it.
     *
     * The dialog asks before it replaces a file, and the file then has the old content or the new one, never a part of
     * it. A browser saves among its downloads, without a dialog unless the person asked for one.
     *
     * @param request what the dialog shows.
     * @param content what the file holds afterwards.
     * @return whether the file was written, `false` when the person cancelled, or why it was not.
     * @since 1.0.0
     */
    public suspend fun save(request: SaveRequest, content: ByteArray): Outcome<Boolean, FilePickerFailure>
}
