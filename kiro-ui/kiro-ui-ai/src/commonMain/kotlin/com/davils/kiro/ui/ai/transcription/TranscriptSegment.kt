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

package com.davils.kiro.ui.ai.transcription

import androidx.compose.runtime.Immutable
import kotlin.time.Duration

/**
 * A part of a transcript: what was said between two times, and by whom if known.
 *
 * @property start when the segment starts, counted from the start of the recording.
 * @property end when the segment ends, counted from the start of the recording.
 * @property text what was said.
 * @property speaker who said it, or an empty text when unknown.
 * @since 1.0.0
 */
@Immutable
public class TranscriptSegment(
    public val start: Duration,
    public val end: Duration,
    public val text: String,
    public val speaker: String = "",
) {
    /**
     * Returns a copy of this [TranscriptSegment] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        start: Duration = this.start,
        end: Duration = this.end,
        text: String = this.text,
        speaker: String = this.speaker,
    ): TranscriptSegment = TranscriptSegment(
        start = start,
        end = end,
        text = text,
        speaker = speaker,
    )

    override fun equals(other: Any?): Boolean = other is TranscriptSegment && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TranscriptSegment(" +
        "start=$start, " +
        "end=$end, " +
        "text=$text, " +
        "speaker=$speaker)"

    private fun values(): List<Any?> = listOf(
        start,
        end,
        text,
        speaker,
    )
}
