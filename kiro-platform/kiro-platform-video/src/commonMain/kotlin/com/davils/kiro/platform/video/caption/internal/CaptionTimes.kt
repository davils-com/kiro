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

package com.davils.kiro.platform.video.caption.internal

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

internal class CaptionTimes private constructor(val start: Duration, val end: Duration, val settings: String) {
    companion object {
        const val ARROW: String = "-->"
        private const val SIXTY: Int = 60
        private const val HOURS: Int = 3
        private const val LONGEST: Int = 6
        private const val PARTS: Int = 3

        fun of(line: String): CaptionTimes? {
            val start = timeOf(line.substringBefore(ARROW).trim())
            val rest = line.substringAfter(ARROW).trim()
            val end = timeOf(rest.takeWhile { letter -> !letter.isWhitespace() })
            val settings = rest.dropWhile { letter -> !letter.isWhitespace() }
            val times = listOfNotNull(start, end)
            val isWhole = times.size == 2
            return times.takeIf { isWhole }?.let { [from, to] ->
                CaptionTimes(start = from, end = to, settings = settings)
            }
        }

        private fun timeOf(text: String): Duration? {
            val point = text.indexOfAny(charArrayOf('.', ','))
            val fraction = text.drop(point + 1)
            val clock = text.take(maxOf(a = point, b = 0)).split(':')
            val numbers = (clock + fraction).map(::numberOf)
            val isWritten = clock.size in 2..HOURS && fraction.length == PARTS
            val known = numbers.filterNotNull()
            if (!isWritten || known.size != numbers.size) return null
            val [hours, minutes, seconds, parts] = List(HOURS - clock.size) { 0 } + known
            val isClock = minutes < SIXTY && seconds < SIXTY
            return (hours.hours + minutes.minutes + seconds.seconds + parts.milliseconds).takeIf { isClock }
        }

        private fun numberOf(text: String): Int? {
            val isNumber = text.length in 1..LONGEST && text.all { letter -> letter in '0'..'9' }
            return text.takeIf { isNumber }?.toInt()
        }
    }
}
