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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.transcription.TranscriptSegment
import com.davils.kiro.ui.ai.transcription.Transcription
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun TranscriptionSpeakersDemo() {
    var time by remember { mutableStateOf(14.seconds) }
    val segments = listOf(
        TranscriptSegment(
            start = 0.seconds,
            end = 6.seconds,
            text = "Can we ship the release on Friday?",
            speaker = "Maya",
        ),
        TranscriptSegment(
            start = 6.seconds,
            end = 13.seconds,
            text = "Two tests still fail on Windows.",
            speaker = "Jonas",
        ),
        TranscriptSegment(
            start = 13.seconds,
            end = 20.seconds,
            text = "Then let us move it to Monday.",
            speaker = "Maya",
        ),
        TranscriptSegment(
            start = 20.seconds,
            end = 25.seconds,
            text = "Agreed, I will tell support.",
            speaker = "Priya",
        ),
    )
    Transcription(
        segments = segments,
        currentTime = time,
        onSeek = { start -> time = start },
        modifier = Modifier.width(440.dp),
    )
}
