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

package com.davils.kiro.application.addon.config.crash.internal

import com.davils.katalog.core.FileEntry
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.writeText
import com.davils.kiro.application.addon.config.crash.CrashReportsConfiguration
import com.davils.knot.failure.sink.CrashReport
import com.davils.knot.failure.sink.FailureSink
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

internal class CrashFileSink(private val configuration: CrashReportsConfiguration) : FailureSink {
    private val lock: Mutex = Mutex()
    private val waiting: ArrayDeque<CrashReport> = ArrayDeque()
    private val working: MutableStateFlow<Boolean> = MutableStateFlow(true)
    private var directory: Directory? = null

    val isWorking: Boolean get() = working.value

    suspend fun open(files: FileSystem, clock: Clock) {
        lock.withLock {
            val opened = Directory(files, clock)
            opened.prepare()
            waiting.forEach { report -> opened.keep(report) }
            waiting.clear()
            directory = opened
        }
    }

    override suspend fun write(report: CrashReport) {
        lock.withLock {
            val opened = directory ?: return wait(report)
            val kept = attempted { opened.keep(report) }
            working.value = kept.isSuccess
            kept.getOrThrow()
        }
    }

    private fun wait(report: CrashReport) {
        if (waiting.size == MAX_WAITING) return
        waiting += report
    }

    private inner class Directory(private val files: FileSystem, private val clock: Clock) {
        suspend fun prepare() {
            val _ = files.createDirectory(ROOT).getOrThrow()
            tidy()
        }

        suspend fun keep(report: CrashReport) {
            val _ = files.writeText(ROOT.resolve(report.suggestedName), report.text).getOrThrow()
            tidy()
        }

        private suspend fun tidy() {
            val listed = files.list(ROOT).getOrNull()
            val entries = listed.orEmpty()
            val reports = entries.filter { entry -> entry.isFile && entry.name.orEmpty().startsWith(PREFIX) }
            val newest = reports.sortedByDescending { entry -> entry.name }
            val excess = newest.drop(configuration.keep) + newest.take(configuration.keep).filter(::isTooOld)
            excess.forEach { entry -> val _ = files.delete(entry.path) }
        }

        private fun isTooOld(entry: FileEntry): Boolean {
            val age = clock.now() - entry.attributes.modifiedAt
            return age > configuration.maxAge
        }
    }

    private companion object {
        val ROOT: Path = Path.parse("state://crashes")

        const val PREFIX: String = "crash-"

        const val MAX_WAITING: Int = 16
    }
}
