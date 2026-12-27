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

package com.davils.kiro.application.addon.instance.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.write
import kotlinx.io.bytestring.ByteString

internal class Ending(private val installation: Installation) {
    private val files: FileSystem get() = installation.files

    private val mark: Path get() = installation.places.ending

    suspend fun announce() {
        val _ = files.write(path = mark, bytes = ByteString())
    }

    suspend fun clear() {
        val _ = files.delete(mark)
    }

    suspend fun isAnnounced(): Boolean = files.exists(mark).getOrNull() == true
}
