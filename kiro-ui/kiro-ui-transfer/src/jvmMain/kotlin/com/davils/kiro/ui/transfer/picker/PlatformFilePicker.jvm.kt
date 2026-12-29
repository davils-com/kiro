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

package com.davils.kiro.ui.transfer.picker

import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.windows.WindowsFolderDialog
import com.davils.kiro.ui.transfer.picker.internal.AwtFileDialogs
import com.davils.kiro.ui.transfer.picker.internal.PortalFileDialogs
import com.davils.kiro.ui.transfer.picker.internal.SystemFilePicker
import com.davils.kiro.ui.transfer.picker.internal.WindowsFolderDialogs
import com.davils.kore.core.annotation.DavilsInternal

private val system: FilePicker by lazy {
    val portal = DbusAddress.of(System::getenv)?.let { bus -> PortalFileDialogs(bus) }
    val folders = WindowsFolderDialogs(WindowsFolderDialog::ask).takeIf { isWindows() }
    SystemFilePicker(listOfNotNull(portal, folders, AwtFileDialogs))
}

internal actual fun platformFilePicker(): FilePicker = system

private fun isWindows(): Boolean {
    val system = System.getProperty("os.name").orEmpty()
    return system.startsWith(prefix = "windows", ignoreCase = true)
}
