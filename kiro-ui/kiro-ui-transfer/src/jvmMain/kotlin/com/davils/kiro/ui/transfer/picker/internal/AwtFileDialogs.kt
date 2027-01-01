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

import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.FileRequest
import com.davils.kiro.ui.transfer.picker.SaveRequest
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
private const val MACOS: String = "mac"
private const val DIRECTORIES: String = "apple.awt.fileDialogForDirectories"

@DavilsPlatformBinding
internal object AwtFileDialogs : FileDialogs {
    override suspend fun choose(request: FileRequest): Outcome<List<Path>, FilePickerFailure>? {
        if (GraphicsEnvironment.isHeadless()) return null
        return asked { dialogOf(request) }
    }

    override suspend fun chooseDirectory(request: DirectoryRequest): Outcome<Path?, FilePickerFailure>? {
        if (GraphicsEnvironment.isHeadless() || !isSystem(MACOS)) return null
        return firstOf(asked(isDirectory = true) { dialogOf(request) })
    }

    override suspend fun chooseTarget(request: SaveRequest): Outcome<Path?, FilePickerFailure>? {
        if (GraphicsEnvironment.isHeadless()) return null
        return firstOf(asked { dialogOf(request) })
    }

    override fun toString(): String = "AwtFileDialogs"

    private fun firstOf(answer: Outcome<List<Path>, FilePickerFailure>): Outcome<Path?, FilePickerFailure> =
        when (answer) {
            is Outcome.Failure -> answer
            is Outcome.Success -> Outcome.Success(answer.value.firstOrNull())
        }

    private suspend fun asked(
        isDirectory: Boolean = false,
        dialog: () -> FileDialog,
    ): Outcome<List<Path>, FilePickerFailure> {
        val paths = suspendCancellableCoroutine { continuation ->
            EventQueue.invokeLater { continuation.resume(shown(isDirectory, continuation, dialog)) }
        }
        return paths?.let { found -> Outcome.Success(found) } ?: Outcome.Failure(FilePickerFailure.Unavailable)
    }

    private fun shown(
        isDirectory: Boolean,
        continuation: CancellableContinuation<List<Path>?>,
        create: () -> FileDialog,
    ): List<Path>? {
        if (!continuation.isActive) return null
        val picked = isolated {
            val dialog = create()
            continuation.invokeOnCancellation { EventQueue.invokeLater(dialog::dispose) }
            forDirectories(isDirectory) { dialog.isVisible = true }
            dialog.files.map(File::toPath)
        }
        return picked.getOrNull()
    }

    private fun forDirectories(isDirectory: Boolean, show: () -> Unit) {
        if (!isDirectory) return show()
        val before = System.getProperty(DIRECTORIES).orEmpty()
        System.setProperty(DIRECTORIES, "true")
        try {
            show()
        } finally {
            System.setProperty(DIRECTORIES, before)
        }
    }

    private fun dialogOf(request: DirectoryRequest): FileDialog {
        val dialog = dialogOf(request.title)
        request.start?.let { start -> dialog.directory = start }
        return dialog
    }

    private fun dialogOf(request: SaveRequest): FileDialog {
        val dialog = dialogOf(title = request.title, mode = FileDialog.SAVE)
        dialog.file = request.name
        return dialog
    }

    private fun dialogOf(title: String?, mode: Int = FileDialog.LOAD): FileDialog {
        val active = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
        val above = (active as? Dialog)?.let { owner -> FileDialog(owner, title.orEmpty(), mode) }
        return above ?: FileDialog(active as? Frame, title.orEmpty(), mode)
    }

    private fun dialogOf(request: FileRequest): FileDialog {
        val dialog = dialogOf(request.title)
        dialog.isMultipleMode = request.isMultiple
        if (request.extensions.isNotEmpty()) dialog.offer(request.extensions)
        return dialog
    }

    private fun FileDialog.offer(extensions: Set<String>) {
        if (isSystem(WINDOWS)) file = extensions.joinToString(separator = ";") { ending -> "*.$ending" }
        setFilenameFilter { _, name -> extensions.any { ending -> name.endsWith(".$ending", ignoreCase = true) } }
    }

    private fun isSystem(name: String): Boolean {
        val system = System.getProperty(OS_NAME).orEmpty()
        return system.startsWith(prefix = name, ignoreCase = true)
    }
}
