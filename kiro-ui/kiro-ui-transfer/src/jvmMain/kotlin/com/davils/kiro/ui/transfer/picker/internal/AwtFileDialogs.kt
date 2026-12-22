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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.transfer.picker.internal

import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import java.awt.Dialog
import java.awt.EventQueue
import java.awt.FileDialog
import java.awt.Frame
import java.awt.GraphicsEnvironment
import java.awt.KeyboardFocusManager
import java.io.File
import java.nio.file.Path
import kotlin.coroutines.resume

private const val OS_NAME: String = "os.name"
private const val WINDOWS: String = "windows"

@DavilsPlatformBinding
internal object AwtFileDialogs : FileDialogs {
    override suspend fun choose(request: FileRequest): Outcome<List<Path>, FilePickerFailure>? {
        if (GraphicsEnvironment.isHeadless()) return null
        val paths = suspendCancellableCoroutine { continuation ->
            EventQueue.invokeLater { continuation.resume(shown(request, continuation)) }
        }
        return paths?.let { found -> Outcome.Success(found) } ?: Outcome.Failure(FilePickerFailure.Unavailable)
    }

    override fun toString(): String = "AwtFileDialogs"

    private fun shown(request: FileRequest, continuation: CancellableContinuation<List<Path>?>): List<Path>? {
        if (!continuation.isActive) return null
        val picked = isolated {
            val dialog = dialogOf(request)
            continuation.invokeOnCancellation { EventQueue.invokeLater(dialog::dispose) }
            dialog.isVisible = true
            dialog.files.map(File::toPath)
        }
        return picked.getOrNull()
    }

    private fun dialogOf(request: FileRequest): FileDialog {
        val active = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
        val title = request.title.orEmpty()
        val above = (active as? Dialog)?.let { owner -> FileDialog(owner, title, FileDialog.LOAD) }
        val dialog = above ?: FileDialog(active as? Frame, title, FileDialog.LOAD)
        dialog.isMultipleMode = request.isMultiple
        if (request.extensions.isNotEmpty()) dialog.offer(request.extensions)
        return dialog
    }

    private fun FileDialog.offer(extensions: Set<String>) {
        val system = System.getProperty(OS_NAME).orEmpty()
        val isWindows = system.startsWith(prefix = WINDOWS, ignoreCase = true)
        if (isWindows) file = extensions.joinToString(separator = ";") { ending -> "*.$ending" }
        setFilenameFilter { _, name -> extensions.any { ending -> name.endsWith(".$ending", ignoreCase = true) } }
    }
}
