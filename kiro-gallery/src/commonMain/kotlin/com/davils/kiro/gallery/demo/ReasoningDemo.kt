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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.reasoning.Reasoning
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val WORD_MILLIS: Long = 90L
private const val THOUGHT: String = "The question is about rate limits. The gateway allows 100 requests per minute " +
    "per key, so a burst of 300 requests needs three minutes or three keys. A queue with a token bucket keeps the " +
    "client below the limit without dropping requests."

@Composable
internal fun ReasoningDemo() {
    val words = remember { THOUGHT.split(" ") }
    var shown by remember { mutableIntStateOf(words.size) }
    var runs by remember { mutableIntStateOf(0) }
    var isStreaming by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(runs) {
        if (runs > 0) {
            isStreaming = true
            shown = 0
            while (shown < words.size) {
                delay(WORD_MILLIS)
                shown += 1
            }
            isStreaming = false
        }
    }
    Column(modifier = Modifier.width(440.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = { runs += 1 }, variant = ButtonVariant.Outline, enabled = !isStreaming) { Text("Think again") }
        Reasoning(
            text = words.take(shown).joinToString(separator = " "),
            isStreaming = isStreaming,
            expanded = isExpanded,
            onExpandedChange = { open -> isExpanded = open },
            duration = (WORD_MILLIS * words.size).milliseconds,
        )
    }
}
