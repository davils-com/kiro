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
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.codeeditor.CodeEditor
import com.davils.kiro.ui.code.highlight.rememberCodeHighlighter

private val greeting: String = listOf(
    "fun greet(name: String): String {",
    "    val hour = 9",
    $$"    return \"Good morning, $name\"",
    "}",
).joinToString(separator = "\n")

@Composable
internal fun CodeEditorDemo() {
    CodeEditor(
        state = rememberTextFieldState(initialText = greeting),
        modifier = Modifier.width(520.dp),
        language = "Kotlin",
        highlighter = rememberCodeHighlighter("kotlin"),
    )
}
