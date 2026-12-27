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

import com.davils.kiro.platform.audio.decode.internal.big

internal class Mp4Edits(private val boxes: Mp4Boxes) {
    fun blankOf(track: IntRange, position: Long): Mp4Blank? {
        val list = track.takeIf { boxes.isInFragments }?.let { box -> boxes.inside(box, "edts", "elst") }
        val last = list?.let(::lastOf)
        val isShort = last != null && isWithinFirst(track = track, edit = last)
        return last.takeIf { isShort }?.run { Mp4Blank(start = position + first, size = count()) }
    }

    private fun lastOf(list: IntRange): IntRange? {
        val size = boxes.sizeOf(list)
        val step = 2 * size + Mp4Boxes.WORD
        val count = (list.last + 1 - list.first - Mp4Boxes.HEAD) / step
        val start = list.first + Mp4Boxes.HEAD + (count - 1) * step
        return (start..<start + size).takeIf { count > 0 }
    }

    private fun isWithinFirst(track: IntRange, edit: IntRange): Boolean {
        val media = boxes.inside(track, "mdia", "mdhd")?.let(::clockOf)
        val movie = boxes.child(start = 0, end = boxes.bytes.size, name = "mvhd")?.let(::clockOf)
        if (media == null || movie == null) return false
        val size = edit.count()
        val length = boxes.bytes.big(index = edit.first, size = size)
        val start = boxes.bytes.big(index = edit.first + size, size = size)
        val end = start.toDouble() / media.rate + length.toDouble() / movie.rate
        val first = framesOf(track) / media.rate
        return length > 0L && first > 0.0 && end <= first + 1.0 / movie.rate
    }

    private fun clockOf(box: IntRange): Mp4Clock? = Mp4Clock.of(boxes = boxes, box = box)

    private fun framesOf(track: IntRange): Double {
        val table = boxes.inside(track, "mdia", "minf", "stbl", "stts") ?: return 0.0
        val runs = table.first + Mp4Boxes.HEAD..table.last + 1 - Mp4Boxes.HEAD step Mp4Boxes.HEAD
        return runs.sumOf { at ->
            val count = boxes.bytes.big(index = at, size = Mp4Boxes.WORD)
            val length = boxes.bytes.big(index = at + Mp4Boxes.WORD, size = Mp4Boxes.WORD)
            count.toDouble() * length
        }
    }
}
