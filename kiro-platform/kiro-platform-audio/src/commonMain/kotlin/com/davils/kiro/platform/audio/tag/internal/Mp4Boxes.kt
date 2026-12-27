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

package com.davils.kiro.platform.audio.tag.internal

import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.latin

internal class Mp4Boxes(val bytes: ByteArray) {
    val isInFragments: Boolean get() = child(start = 0, end = bytes.size, name = "mvex") != null

    fun inside(box: IntRange, vararg path: String): IntRange? = path.fold(box) { range: IntRange?, name ->
        range?.let { parent -> child(start = parent.first, end = parent.last + 1, name = name) }
    }

    fun child(start: Int, end: Int, name: String): IntRange? {
        var found: IntRange? = null
        each(start = start, end = end) { box, range -> if (box == name && found == null) found = range }
        return found
    }

    fun each(start: Int, end: Int, action: (String, IntRange) -> Unit) {
        var at = start
        var count = 0
        while (at + HEAD <= end && count < Limits.CHUNKS) {
            val size = bytes.big(index = at, size = WORD)
            if (size < HEAD || size > end - at) return
            action(bytes.latin(index = at + WORD, size = WORD), at + HEAD..<at + size.toInt())
            at += size.toInt()
            count++
        }
    }

    fun number(box: IntRange, place: Int, size: Int = WORD): Long? {
        val start = box.first + place
        val isInside = start + size <= box.last + 1
        return start.takeIf { isInside }?.let { at -> bytes.big(index = at, size = size) }
    }

    fun sizeOf(box: IntRange): Int {
        val isLong = box.first in bytes.indices && bytes[box.first] > 0
        return Long.SIZE_BYTES.takeIf { isLong } ?: Int.SIZE_BYTES
    }

    companion object {
        const val WORD: Int = 4
        const val HEAD: Int = 2 * WORD
    }
}
