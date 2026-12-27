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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readBytes
import com.davils.katalog.core.writeText
import kotlinx.io.bytestring.decodeToString

private const val ON: String = "on"

private const val OFF: String = "off"

private const val MAX_READ: Long = 8

internal class PortalMarker(private val files: FileSystem) {
    private val path: Path = Path.parse("state://autostart/portal")

    suspend fun isAsked(): Boolean? {
        val read = files.readBytes(path, length = MAX_READ) as? FileResult.Success ?: return null
        return mapOf(ON to true, OFF to false)[read.value.decodeToString()]
    }

    suspend fun keep(isAsked: Boolean) {
        val _ = files.writeText(path = path, text = ON.takeIf { isAsked } ?: OFF)
    }

    override fun toString(): String = "PortalMarker"
}
