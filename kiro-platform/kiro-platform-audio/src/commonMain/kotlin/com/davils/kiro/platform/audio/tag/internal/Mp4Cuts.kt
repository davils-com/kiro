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
import kotlin.math.round

internal class Mp4Cuts(private val boxes: Mp4Boxes, private val gapless: String) {
    private val bytes = boxes.bytes
    private val isInFragments = boxes.isInFragments

    fun of(track: IntRange): Mp4Cut? {
        val media = boxes.inside(track, "mdia", "mdhd")?.let(::clockOf)
        return media?.let { clock -> named(clock) ?: edited(track = track, media = clock) }
    }

    private fun named(media: Mp4Clock): Mp4Cut? {
        val words = gapless.trim().split(' ', limit = VALID + 2)
        val numbers = words.map { word -> word.toLongOrNull(HEX) ?: -1L }
        val isKnown = numbers.size > VALID && media.length != null
        return media.takeIf { isKnown }?.cut(start = numbers[1], count = numbers[VALID])
    }

    private fun edited(track: IntRange, media: Mp4Clock): Mp4Cut? {
        val [span, start] = boxes.inside(track, "edts", "elst")?.let(::editOf) ?: return null
        val movie = boxes.child(start = 0, end = bytes.size, name = "mvhd")?.let(::clockOf)
        val tick = movie?.let { clock -> media.rate.toDouble() / clock.rate } ?: 0.0
        val frames = round(span * tick).toLong()
        val told = frames.takeIf { count -> count in 1L..<UNKNOWN && !isInFragments }
        val rest = media.length?.let { length -> length - start }
        val isShorter = told != null && (rest == null || rest - told > tick)
        return media.cut(start = start, count = told.takeIf { isShorter } ?: rest)
    }

    private fun editOf(list: IntRange): Pair<Long, Long>? {
        val size = boxes.sizeOf(list)
        val step = 2 * size + Mp4Boxes.WORD
        val count = minOf(a = (list.last + 1 - list.first - Mp4Boxes.HEAD) / step, b = Limits.CHUNKS)
        val edits = (0..<count).map { index ->
            val at = list.first + Mp4Boxes.HEAD + index * step
            bytes.big(index = at, size = size) to bytes.big(index = at + size, size = size)
        }
        return edits.singleOrNull { [_, start] -> start in 0L..<UNKNOWN }
    }

    private fun clockOf(box: IntRange): Mp4Clock? {
        val told = Mp4Clock.of(boxes = boxes, box = box)
        val length = told?.length?.takeIf { frames -> frames in 1L..<UNKNOWN && !isInFragments }
        return told?.let { clock -> Mp4Clock(rate = clock.rate, length = length) }
    }

    private companion object {
        const val HEX: Int = 16
        const val VALID: Int = 3
        const val UNKNOWN: Long = 0xFFFFFFFFL
    }
}
