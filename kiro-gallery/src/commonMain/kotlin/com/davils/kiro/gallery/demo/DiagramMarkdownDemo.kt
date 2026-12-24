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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.diagram.markdown.markdownDiagrams
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.view.Markdown
import com.davils.kiro.ui.markdown.view.rememberMarkdownState

private val handover: String = listOf(
    "## Handover",
    "",
    "The night shift follows these steps:",
    "",
    "```mermaid",
    "flowchart LR",
    "read[Read the log] --> walk[Walk the plant] --> sign[Sign the log]",
    "```",
    "",
    "A diagram that cannot be read shows its source:",
    "",
    "```mermaid",
    "flowchart LR",
    "read[Read the log",
    "```",
).joinToString(separator = "\n")

@Composable
internal fun DiagramMarkdownDemo() {
    val parser = remember { MarkdownParser(extensions = listOf(markdownDiagrams())) }
    Markdown(state = rememberMarkdownState(text = handover, parser = parser), modifier = Modifier.width(560.dp))
}
