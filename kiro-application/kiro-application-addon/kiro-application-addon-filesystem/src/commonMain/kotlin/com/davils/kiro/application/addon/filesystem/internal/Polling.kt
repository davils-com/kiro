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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class Polling(
    private val files: FileSystem,
    private val storage: Storage,
    private val log: FileSystemLog,
    private val interval: Duration = INTERVAL,
) {
    private var isWarned: Boolean = false

    suspend fun run() {
        while (storage.polled.isNotEmpty()) {
            delay(interval)
            poll()
        }
    }

    private suspend fun poll() {
        if (storage.isPolicyChangeable()) return warn()
        storage.polled.forEach { scheme -> refresh(scheme) }
    }

    private suspend fun refresh(scheme: Scheme) {
        val _ = files.refresh(Path.parse("${scheme.value}://"), isRecursive = true)
    }

    private fun warn() {
        if (!isWarned) log.changeablePolicy()
        isWarned = true
    }

    private companion object {
        val INTERVAL: Duration = 30.seconds
    }
}
