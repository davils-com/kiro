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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.transcription.TranscriptSegment
import com.davils.kiro.ui.ai.transcription.Transcription
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun TranscriptionDemo() {
    var time by remember { mutableStateOf(Duration.ZERO) }
    var isPlaying by remember { mutableStateOf(false) }
    val segments = listOf(
        TranscriptSegment(start = 0.seconds, end = 4.seconds, text = "Thanks for joining the onboarding call."),
        TranscriptSegment(start = 4.seconds, end = 9.seconds, text = "Today we set up your workspace together."),
        TranscriptSegment(start = 9.seconds, end = 15.seconds, text = "First, invite your team from the settings."),
        TranscriptSegment(start = 15.seconds, end = 21.seconds, text = "Then connect the calendar you already use."),
        TranscriptSegment(start = 21.seconds, end = 26.seconds, text = "That is all it takes to get started."),
    )
    LaunchedEffect(isPlaying) {
        while (isPlaying && time < 26.seconds) {
            delay(250.milliseconds)
            time += 250.milliseconds
        }
        isPlaying = false
    }
    Column(modifier = Modifier.width(440.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { isPlaying = !isPlaying }, variant = ButtonVariant.Outline) {
                Text("Pause".takeIf { isPlaying } ?: "Play")
            }
            Text("At ${time.inWholeSeconds} s")
        }
        Transcription(segments = segments, currentTime = time, onSeek = { start -> time = start })
    }
}
