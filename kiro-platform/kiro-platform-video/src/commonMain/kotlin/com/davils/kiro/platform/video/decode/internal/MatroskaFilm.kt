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
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

internal class MatroskaFilm(private val bytes: FilmBytes) {
    private var place = 0L
    private var scale = USUAL_SCALE
    private var track = 0L
    private var kind = 0L
    private var sound: Long? = null
    private var delay = 0L
    private var lead = 0L
    private var cluster: Long? = null
    private var first: Long? = null
    private var heard: Long? = null
    private var width = 0L
    private var height = 0L
    private var isOver = false

    suspend fun facts(): FilmFacts {
        var left = Limits.PARTS
        while (!isOver && left > 0) {
            step()
            left--
        }
        return FilmFacts(soundStart = startOfSound(), size = FilmFacts.sizeOf(width = width, height = height))
    }

    private fun startOfSound(): Duration {
        val ticks = heard?.minus(first ?: 0L) ?: 0L
        val time = ticks.coerceIn(minimumValue = 0L, maximumValue = LONGEST).toDouble() * scale - lead
        return time.coerceAtLeast(0.0).nanoseconds
    }

    private suspend fun step() {
        val part = partAt(place)
        val isParent = part?.id in parents
        val size = part?.size ?: 0L.takeIf { isParent }
        isOver = part == null || size == null
        if (part == null || size == null) return
        place = part.start + (size.takeUnless { isParent } ?: 0L)
        readers[part.id]?.invoke(this, part)
        isOver = isOver || heard != null || place >= bytes.size
    }

    private suspend fun partAt(place: Long): MatroskaPart? {
        val head = bytes.at(place = place, count = HEAD)
        val idSize = sizeAt(bytes = head, place = 0)
        val sizeSize = sizeAt(bytes = head, place = idSize)
        if (idSize > Int.SIZE_BYTES || sizeSize > Long.SIZE_BYTES) return null
        val start = idSize + sizeSize
        val told = FilmBytes.numberIn(bytes = head, from = idSize, to = start)
        val most = (1L shl sizeSize * BITS) - 1
        val size = told and most
        return MatroskaPart(
            id = FilmBytes.numberIn(bytes = head, to = idSize),
            start = place + start,
            size = size.takeUnless { found -> found == most },
            content = head.copyOfRange(fromIndex = start, toIndex = start + Long.SIZE_BYTES),
        )
    }

    private fun sizeAt(bytes: ByteArray, place: Int): Int = bytes[place].toUByte().countLeadingZeroBits() + 1

    private fun begin() {
        track = 0L
        kind = 0L
        delay = 0L
    }

    private fun describe(track: Long = this.track, kind: Long = this.kind, delay: Long = this.delay) {
        this.track = track
        this.kind = kind
        this.delay = delay
        val isSound = kind == SOUND && track > 0L && (sound ?: track) == track
        if (isSound) sound = track
        if (isSound) lead = delay
    }

    private fun gather(time: Long) {
        cluster = time
        first = first ?: time
    }

    private fun take(content: ByteArray) {
        val size = sizeAt(bytes = content, place = 0)
        if (size > Int.SIZE_BYTES) return
        val number = FilmBytes.numberIn(bytes = content, to = size) and (1L shl size * BITS) - 1
        val shift = FilmBytes.numberIn(bytes = content, from = size, to = size + Short.SIZE_BYTES).toShort()
        val time = (cluster ?: 0L) + shift
        first = first ?: time
        if (number == sound) heard = time
    }

    private companion object {
        const val HEAD: Int = 20
        const val BITS: Int = 7
        const val SOUND: Long = 2L
        const val USUAL_SCALE: Long = 1_000_000L
        const val LONGEST: Long = 1L shl 40
        const val SEGMENT: Long = 0x18538067L
        const val ABOUT: Long = 0x1549A966L
        const val SCALE: Long = 0x2AD7B1L
        const val TRACKS: Long = 0x1654AE6BL
        const val TRACK: Long = 0xAEL
        const val NUMBER: Long = 0xD7L
        const val KIND: Long = 0x83L
        const val DELAY: Long = 0x56AAL
        const val PICTURES: Long = 0xE0L
        const val WIDTH: Long = 0xB0L
        const val HEIGHT: Long = 0xBAL
        const val CLUSTER: Long = 0x1F43B675L
        const val TIME: Long = 0xE7L
        const val BLOCK: Long = 0xA3L
        const val GROUP: Long = 0xA0L
        const val GROUPED: Long = 0xA1L
        val parents: Set<Long> = setOf(SEGMENT, ABOUT, TRACKS, TRACK, PICTURES, CLUSTER, GROUP)
        val readers: Map<Long, MatroskaFilm.(MatroskaPart) -> Unit> = mapOf(
            SCALE to { part -> scale = part.number.coerceIn(minimumValue = 1L, maximumValue = LONGEST) },
            TRACK to { _ -> begin() },
            CLUSTER to { _ -> isOver = sound == null },
            NUMBER to { part -> describe(track = part.number) },
            KIND to { part -> describe(kind = part.number) },
            DELAY to { part -> describe(delay = part.number) },
            WIDTH to { part -> width = width.takeIf { known -> known > 0L } ?: part.number },
            HEIGHT to { part -> height = height.takeIf { known -> known > 0L } ?: part.number },
            TIME to { part -> gather(part.number) },
            BLOCK to { part -> take(part.content) },
            GROUPED to { part -> take(part.content) },
        )
    }
}
