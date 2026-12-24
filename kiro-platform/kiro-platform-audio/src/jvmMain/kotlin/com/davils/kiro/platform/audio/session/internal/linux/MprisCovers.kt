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

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.TempDirectory
import com.davils.katalog.files.deleteIfExists
import com.davils.katalog.files.tempDirectory
import com.davils.katalog.files.write
import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kore.core.failure.attempted

internal class MprisCovers(private val disk: Disk) {
    private var directory: TempDirectory? = null
    private var shown: AudioCover? = null
    private var file: DiskFile? = null
    private var count: Int = 0

    suspend fun addressOf(cover: AudioCover?): String? {
        if (cover != shown) {
            val before = file
            val written = attempted { cover?.let { found -> written(found) } }
            val _ = attempted { before?.deleteIfExists() }
            shown = cover
            file = written.getOrNull()
        }
        return file?.run { path.toUri() }
    }

    fun close() {
        directory?.close()
    }

    private suspend fun written(cover: AudioCover): DiskFile {
        val place = directory ?: disk.tempDirectory(prefix = "kiro").also { made -> directory = made }
        val file = place.file("cover-${count++}")
        file.write(cover.bytes.toByteArray())
        return file
    }
}
