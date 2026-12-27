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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kore.core.failure.isolated
import java.io.InputStream
import kotlin.concurrent.thread

internal class HelperWords(private val stream: InputStream, private val patience: Long = 1_000) {
    @Volatile
    private var last: String = ""

    private val reading: Thread = thread(isDaemon = true, name = "kiro-web-words") { val _ = isolated(::read) }

    fun said(): String {
        reading.join(patience)
        return last
    }

    private fun read() {
        val part = ByteArray(KEPT)
        var kept = ByteArray(0)
        var count = stream.read(part)
        while (count >= 0) {
            val all = kept + part.copyOf(count)
            kept = all.copyOfRange(fromIndex = (all.size - KEPT).coerceAtLeast(0), toIndex = all.size)
            last = kept.decodeToString()
            count = stream.read(part)
        }
    }

    private companion object {
        const val KEPT: Int = 2_048
    }
}
