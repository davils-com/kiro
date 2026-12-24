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

internal class OggWriter(private val stream: Long = 7L) {
    private val pages = mutableListOf<ByteArray>()

    fun packet(content: ByteArray, place: Long = NOWHERE, isLast: Boolean = false) {
        val sizes = List(content.size / FULL) { FULL } + content.size % FULL
        var at = 0
        sizes.chunked(FULL).forEachIndexed { index, lacing ->
            val end = at + lacing.sum()
            val isEnd = end == content.size && lacing.last() < FULL
            val continued = CONTINUED.takeIf { index > 0 } ?: 0
            page(
                lacing = lacing,
                body = content.copyOfRange(fromIndex = at, toIndex = end),
                place = place.takeIf { isEnd } ?: NOWHERE,
                flags = continued or (LAST.takeIf { isLast && isEnd } ?: 0),
            )
            at = end
        }
    }

    fun page(lacing: List<Int>, body: ByteArray, place: Long = NOWHERE, flags: Int = 0) {
        val first = FIRST.takeIf { pages.isEmpty() } ?: 0
        val page = bytes {
            latin("OggS")
            of(0, flags or first)
            little(value = place, size = Long.SIZE_BYTES)
            little(value = stream, size = Bytes.WORD)
            little(value = pages.size.toLong(), size = Bytes.WORD)
            skip(Bytes.WORD)
            of(lacing.size)
            lacing.forEach { size -> of(size) }
            add(body)
        }
        OggPages.repair(file = page, starts = listOf(0))
        pages += page
    }

    fun toByteArray(): ByteArray {
        val file = ByteArray(pages.sumOf(ByteArray::size))
        var at = 0
        pages.forEach { page ->
            page.copyInto(destination = file, destinationOffset = at)
            at += page.size
        }
        return file
    }

    companion object {
        const val CONTINUED: Int = 1
        const val LAST: Int = 4
        const val FULL: Int = 255
        private const val FIRST: Int = 2
        private const val NOWHERE: Long = -1L
    }
}
