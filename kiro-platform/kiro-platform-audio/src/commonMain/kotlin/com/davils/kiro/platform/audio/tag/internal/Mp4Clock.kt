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

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class Mp4Clock(val rate: Long, val length: Long?) {
    fun timeOf(count: Long): Duration = (count.toDouble() / rate).seconds

    fun cut(start: Long, count: Long?): Mp4Cut? {
        val room = (length ?: Long.MAX_VALUE) - start
        val isInside = start >= 0L && (count ?: 1L) in 1L..room
        return Mp4Cut(start = start, count = count, rate = rate).takeIf { isInside }
    }

    companion object {
        fun of(boxes: Mp4Boxes, box: IntRange): Mp4Clock? {
            val size = boxes.sizeOf(box)
            val place = Mp4Boxes.WORD + 2 * size
            val rate = boxes.number(box = box, place = place) ?: 0L
            val length = boxes.number(box = box, place = place + Mp4Boxes.WORD, size = size)
            return Mp4Clock(rate = rate, length = length).takeIf { rate > 0L && length != null }
        }
    }
}
