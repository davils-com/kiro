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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.decode.internal.Checksum
import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.little
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal object OggPages {
    const val HEAD: Int = 27
    private const val FLAGS: Int = 5
    private const val PLACE: Int = 6
    private const val STREAM: Int = 14
    private const val SUM: Int = 22
    private const val COUNT: Int = 26
    private const val UNENDED: Int = 3

    fun startsOf(file: ByteArray): List<Int> =
        (0..file.size - HEAD).filter { start -> file.latin(index = start, size = Bytes.WORD) == "OggS" }

    fun repair(file: ByteArray, starts: List<Int>) {
        starts.asReversed().forEach { start -> repair(file = file, start = start) }
    }

    private fun repair(file: ByteArray, start: Int) {
        val bodyStart = start + HEAD + file.unsigned(start + COUNT)
        if (bodyStart > file.size) return
        val end = bodyStart + (start + HEAD..<bodyStart).sumOf { index -> file.unsigned(index) }
        if (end > file.size) return
        write(file = file, index = start + SUM, value = 0L, size = Bytes.WORD)
        val sum = Checksum.OggPage.of(bytes = file, start = start, end = end)
        write(file = file, index = start + SUM, value = sum.toLong(), size = Bytes.WORD)
    }

    fun moved(file: ByteArray, by: Long): ByteArray = changed(file) { page, start ->
        val place = page.little(index = start + PLACE, size = Long.SIZE_BYTES)
        if (place > 0L) write(file = page, index = start + PLACE, value = place + by, size = Long.SIZE_BYTES)
    }

    fun unended(file: ByteArray): ByteArray = changed(file) { page, start ->
        page[start + FLAGS] = (page.unsigned(start + FLAGS) and UNENDED).toByte()
    }

    fun renumbered(file: ByteArray, stream: Long): ByteArray = changed(file) { page, start ->
        write(file = page, index = start + STREAM, value = stream, size = Bytes.WORD)
    }

    private fun changed(file: ByteArray, change: (ByteArray, Int) -> Unit): ByteArray {
        val changed = file.copyOf()
        val starts = startsOf(file)
        starts.forEach { start -> change(changed, start) }
        repair(file = changed, starts = starts)
        return changed
    }

    private fun write(file: ByteArray, index: Int, value: Long, size: Int) {
        repeat(size) { part -> file[index + part] = (value shr part * Byte.SIZE_BITS).toByte() }
    }
}
