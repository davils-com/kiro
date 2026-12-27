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

package com.davils.kiro.platform.video.decode.internal

import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoSize
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class Mp4Film(private val bytes: FilmBytes) {
    private var left = Limits.PARTS
    private var scale = 0L

    suspend fun facts(): FilmFacts {
        val movie = child(Mp4Box(name = "", start = 0L, end = bytes.size), "moov") ?: return FilmFacts()
        scale = child(movie, "mvhd")?.let { head -> numberIn(box = head, place = SCALE + 2 * growthOf(head)) } ?: 0L
        val more = child(movie, "mvex")
        val tracks = tracksOf(movie)
        return FilmFacts(
            soundStart = tracks[SOUND]?.let { track -> startOf(track) } ?: Duration.ZERO,
            length = child(more, "mehd")?.let { head -> lengthIn(head) },
            size = tracks[PICTURES]?.let { track -> sizeOf(track) },
            isInFragments = more != null,
        )
    }

    private suspend fun tracksOf(movie: Mp4Box): Map<String, Mp4Box> {
        val tracks = mutableMapOf<String, Mp4Box>()
        var track = child(movie, TRACK)
        while (track != null) {
            val handler = child(child(track, MEDIA), "hdlr")
            val kind = handler?.let { box -> nameAt(box.start + KIND) }.orEmpty()
            if (kind !in tracks) tracks[kind] = track
            track = child(Mp4Box(name = movie.name, start = track.end, end = movie.end), TRACK)
        }
        return tracks
    }

    private suspend fun lengthIn(head: Mp4Box): Duration? {
        val ticks = numberIn(box = head, place = WORD, size = sizeIn(head))
        return timeOf(ticks).takeIf { time -> ticks != UNKNOWN && time.isPositive() }
    }

    private suspend fun startOf(track: Mp4Box): Duration {
        val list = child(child(track, "edts"), "elst") ?: return Duration.ZERO
        val size = sizeIn(list)
        val count = minOf(a = numberIn(list, WORD), b = Limits.EDITS.toLong())
        var ticks = 0L
        var index = 0L
        var isEmpty = true
        while (isEmpty && index < count) {
            val place = 2 * WORD + index * (2 * size + WORD)
            val from = numberIn(box = list, place = place + size, size = size)
            isEmpty = from == EMPTY.takeIf { size > WORD } ?: UNKNOWN
            if (isEmpty) ticks += numberIn(box = list, place = place, size = size).coerceAtLeast(0L)
            index++
        }
        return timeOf(ticks)
    }

    private suspend fun sizeOf(track: Mp4Box): VideoSize? {
        val table = child(child(child(track, MEDIA), "minf"), "stbl")
        val entry = child(table, "stsd") ?: return null
        val [width, height] = listOf(WIDTH, WIDTH + HALF).map { place ->
            numberIn(box = entry, place = place, size = HALF)
        }
        return FilmFacts.sizeOf(width = width, height = height)
    }

    private fun timeOf(ticks: Long): Duration {
        val time = (ticks.toDouble() / scale).takeIf { found -> scale > 0L && found > 0.0 } ?: 0.0
        return time.seconds
    }

    private suspend fun child(parent: Mp4Box?, name: String): Mp4Box? {
        var at = parent?.start ?: 0L
        var found: Mp4Box? = null
        val end = parent?.end ?: 0L
        while (found?.name != name && at + HEAD <= end && left > 0) {
            left--
            found = boxAt(place = at, end = end) ?: return null
            at = found.end
        }
        return found?.takeIf { box -> box.name == name }
    }

    private suspend fun boxAt(place: Long, end: Long): Mp4Box? {
        val head = bytes.at(place = place, count = LONG_HEAD)
        val told = FilmBytes.numberIn(bytes = head, to = WORD.toInt())
        val start = LONG_HEAD.takeIf { told == 1L } ?: HEAD
        val long = FilmBytes.numberIn(bytes = head, from = HEAD).takeIf { told == 1L }
        val rest = (end - place).takeIf { told == 0L }
        val size = long ?: rest ?: told
        val isRight = size in start.toLong()..end - place
        return Mp4Box(name = nameIn(head), start = place + start, end = place + size).takeIf { isRight }
    }

    private suspend fun numberIn(box: Mp4Box, place: Long, size: Long = WORD): Long {
        val isInside = box.start + place + size <= box.end
        return bytes.number(place = box.start + place, count = size.toInt()).takeIf { isInside } ?: 0L
    }

    private suspend fun growthOf(box: Mp4Box): Long = sizeIn(box) - WORD

    private suspend fun sizeIn(box: Mp4Box): Long =
        Long.SIZE_BYTES.toLong().takeIf { bytes.number(place = box.start, count = 1) == 1L } ?: WORD

    private suspend fun nameAt(place: Long): String = nameIn(bytes.at(place = place - WORD, count = HEAD))

    private fun nameIn(head: ByteArray): String =
        CharArray(WORD.toInt()) { index -> Char(head[index + WORD.toInt()].toUByte().toInt()) }.concatToString()

    private companion object {
        const val SOUND: String = "soun"
        const val PICTURES: String = "vide"
        const val TRACK: String = "trak"
        const val MEDIA: String = "mdia"
        const val WORD: Long = 4L
        const val HALF: Long = 2L
        const val HEAD: Int = 8
        const val LONG_HEAD: Int = 16
        const val KIND: Long = 8L
        const val SCALE: Long = 12L
        const val WIDTH: Long = 40L
        const val EMPTY: Long = -1L
        const val UNKNOWN: Long = 0xFFFFFFFFL
    }
}
