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

import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.file.Path
import kotlin.concurrent.thread
import kotlin.coroutines.resume

private const val THREAD: String = "kiro-folder-dialog"

internal class WindowsFolderDialogs(private val ask: (title: String, start: String) -> String?) : FileDialogs {
    override suspend fun choose(request: FileRequest): Outcome<List<Path>, FilePickerFailure>? = null

    override suspend fun chooseDirectory(request: DirectoryRequest): Outcome<Path?, FilePickerFailure> {
        val picked = suspendCancellableCoroutine { continuation ->
            val _ = thread(name = THREAD, isDaemon = true) { continuation.resume(isolated { asked(request) }) }
        }
        return picked.fold(
            onSuccess = { path -> Outcome.Success(path) },
            onFailure = { Outcome.Failure(FilePickerFailure.Unavailable) },
        )
    }

    override fun toString(): String = "WindowsFolderDialogs"

    private fun asked(request: DirectoryRequest): Path? {
        val path = ask(request.title.orEmpty(), request.start.orEmpty())
        return path?.let { found -> Path.of(found) }
    }
}
