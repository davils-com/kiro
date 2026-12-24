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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.view.LazyMarkdown
import com.davils.kiro.ui.markdown.view.MarkdownContents
import com.davils.kiro.ui.markdown.view.rememberMarkdownState

private val notes: String = listOf(
    "> Every step is logged with its time.",
    "",
    "- Who did it",
    "- What was seen",
).joinToString(separator = "\n")

private val chapters: Map<String, String> = mapOf(
    "Start" to "Open the inlet first. Wait until the pressure is steady, then start the motor.",
    "Operation" to "Read the pressure every hour and note it in the log of the shift.",
    "Alarm" to "Close valve B. Call the person on duty, then look at the last entries of the log.",
    "Maintenance" to "Replace the seal every 2,000 hours. Clean the filter whenever the seal is replaced.",
    "Shutdown" to "Stop the motor, wait for a minute and close the inlet.",
)

private val handbook: String = chapters.entries.joinToString(separator = "\n\n") { [title, text] ->
    listOf("## $title", text, notes).joinToString(separator = "\n\n")
}

@Composable
internal fun MarkdownContentsDemo() {
    val state = rememberMarkdownState(handbook)
    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        LazyMarkdown(state = state, modifier = Modifier.width(400.dp).height(320.dp))
        MarkdownContents(state = state)
    }
}
