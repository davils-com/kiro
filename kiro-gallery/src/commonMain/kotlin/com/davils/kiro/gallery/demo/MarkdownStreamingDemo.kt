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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.markdown.view.Markdown
import com.davils.kiro.ui.markdown.view.rememberMarkdownState
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private const val PIECE: Int = 4
private val step: Duration = 40.milliseconds

private val answer: String = listOf(
    "## Why the pump stopped",
    "",
    "The inlet pressure rose above the limit of **4 bar**, so the controller closed the valve:",
    "",
    "1. Pressure at 02:14: `4.3 bar`",
    "2. Valve B closed at 02:14",
    "3. The pump stopped after *12 seconds*",
    "",
    "```sql",
    "SELECT time, pressure FROM inlet WHERE pressure > 4.0;",
    "```",
).joinToString(separator = "\n")

@Composable
internal fun MarkdownStreamingDemo() {
    var run by remember { mutableIntStateOf(0) }
    val state = rememberMarkdownState(text = "")
    LaunchedEffect(run) {
        state.update("")
        answer.chunked(PIECE).forEach { piece ->
            delay(step)
            state.append(piece)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Button(onClick = { run += 1 }) { Text("Answer again") }
        Markdown(state = state, modifier = Modifier.width(560.dp).heightIn(min = 360.dp))
    }
}
