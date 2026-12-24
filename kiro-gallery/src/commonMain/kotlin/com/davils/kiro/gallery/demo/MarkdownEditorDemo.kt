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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.markdown.editor.MarkdownEditor
import com.davils.kiro.ui.markdown.editor.rememberMarkdownEditorState
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.math.markdown.markdownFormulas

private val handover: String = listOf(
    "# Handover of the night shift",
    "",
    "Valve **B** was closed at `02:14`, the pressure fell by $0.4$ bar.",
    "",
    "- [x] Pump stopped",
    "- [ ] Seal replaced",
    "- [ ] Log signed",
    "",
    "> Start the pump only after the seal is replaced.",
    "",
    "| Sensor | Value |",
    "|---|---:|",
    "| Inlet | 3.9 bar |",
    "| Outlet | 1.1 bar |",
).joinToString(separator = "\n")

@Composable
internal fun MarkdownEditorDemo() {
    val parser = remember { MarkdownParser(extensions = listOf(markdownFormulas())) }
    MarkdownEditor(
        state = rememberMarkdownEditorState(text = handover, parser = parser),
        modifier = Modifier.fillMaxWidth(),
    )
}
