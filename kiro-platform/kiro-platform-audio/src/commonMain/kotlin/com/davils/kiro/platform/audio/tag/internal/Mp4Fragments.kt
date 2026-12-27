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

internal class Mp4Fragments private constructor(val length: Duration?) {
    companion object {
        private const val UNKNOWN: Long = 0xFFFFFFFFL

        fun of(boxes: Mp4Boxes, sound: IntRange?): Mp4Fragments? {
            val more = boxes.child(start = 0, end = boxes.bytes.size, name = "mvex") ?: return null
            val head = boxes.child(start = 0, end = boxes.bytes.size, name = "mvhd")
            val movie = head?.let { box -> Mp4Clock.of(boxes = boxes, box = box) }
            val own = movie?.length.takeIf { isEmpty(boxes = boxes, sound = sound) }
            val count = known(wholeOf(boxes = boxes, more = more)) ?: known(own)
            val length = count?.let { ticks -> movie?.timeOf(ticks) }
            return Mp4Fragments(length = length?.takeIf(Duration::isFinite))
        }

        private fun wholeOf(boxes: Mp4Boxes, more: IntRange): Long? {
            val box = boxes.inside(more, "mehd")
            return box?.let { head -> boxes.number(box = head, place = Mp4Boxes.WORD, size = boxes.sizeOf(head)) }
        }

        private fun isEmpty(boxes: Mp4Boxes, sound: IntRange?): Boolean {
            val table = sound?.let { track -> boxes.inside(track, "mdia", "minf", "stbl", "stts") }
            return table?.let { box -> boxes.number(box = box, place = Mp4Boxes.WORD) } == 0L
        }

        private fun known(count: Long?): Long? = count?.takeIf { ticks -> ticks > 0L && ticks != UNKNOWN }
    }
}
