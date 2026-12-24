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

package com.davils.kiro.platform.video.caption

import com.davils.kiro.platform.video.Limits
import kotlin.time.Duration

/**
 * All captions of a video in one language.
 *
 * @param all the captions in any order.
 * @since 1.0.0
 */
public class Captions(all: List<Caption>) {
    /**
     * The captions in the order in which they appear.
     *
     * @since 1.0.0
     */
    public val all: List<Caption> = all.sortedBy(Caption::start)

    private val latest: List<Duration> =
        this.all.runningFold(Duration.ZERO) { last, caption -> maxOf(a = last, b = caption.end) }

    /**
     * Finds what is shown at a place of the video.
     *
     * @param position the place, from the start of the video.
     * @return the captions in the order in which they appeared, at most the last 16 of them.
     * @since 1.0.0
     */
    public fun at(position: Duration): List<Caption> {
        val found = all.binarySearch { caption -> 1.takeIf { caption.start > position } ?: -1 }
        val shown = ArrayDeque<Caption>()
        var index = found.inv()
        while (index > 0 && latest[index] > position && shown.size < Limits.SHOWN) {
            index--
            val caption = all[index]
            if (caption.end > position) shown.addFirst(caption)
        }
        return shown.toList()
    }

    override fun equals(other: Any?): Boolean = other is Captions && all == other.all

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "Captions(count=${all.size})"
}
