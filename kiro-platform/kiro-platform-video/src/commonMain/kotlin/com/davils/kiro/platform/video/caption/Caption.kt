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

import kotlin.time.Duration

/**
 * One caption of a video.
 *
 * @property start when it appears, from the start of the video.
 * @property end when it disappears.
 * @property spans its text.
 * @property place where it is shown.
 * @throws IllegalArgumentException if it ends before it starts.
 * @since 1.0.0
 */
public class Caption(
    public val start: Duration,
    public val end: Duration,
    public val spans: List<CaptionSpan>,
    public val place: CaptionPlace = CaptionPlace(),
) {
    init {
        require(end >= start) { "A caption ends at $end before it starts at $start" }
    }

    /**
     * Its text without any look.
     *
     * @since 1.0.0
     */
    public val text: String get() = spans.joinToString(separator = "") { span -> span.text }

    /**
     * Returns a copy of this [Caption] with the given values replaced and every other value kept.
     *
     * @param start the new value of [start].
     * @param end the new value of [end].
     * @param spans the new value of [spans].
     * @param place the new value of [place].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        start: Duration = this.start,
        end: Duration = this.end,
        spans: List<CaptionSpan> = this.spans,
        place: CaptionPlace = this.place,
    ): Caption = Caption(start = start, end = end, spans = spans, place = place)

    override fun equals(other: Any?): Boolean = other is Caption && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Caption(start=$start, end=$end, spans=$spans, place=$place)"

    private fun values(): List<Any?> = listOf(start, end, spans, place)
}
