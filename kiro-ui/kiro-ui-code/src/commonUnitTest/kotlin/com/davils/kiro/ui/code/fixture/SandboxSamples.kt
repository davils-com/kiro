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

package com.davils.kiro.ui.code.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.codeeditor.CodeEditorStyles
import com.davils.kiro.ui.code.console.ConsoleLevel
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.sandbox.SandboxStyles
import com.davils.kiro.ui.code.sandboxrun.SandboxRunStyles
import com.davils.kiro.ui.code.webpreview.WebPreviewStyles
import com.davils.kiro.ui.core.Theme

internal fun sandboxSamples(theme: Theme): List<ValueSample> {
    val style = SandboxStyles.Default.resolve(theme)
    val line = ConsoleLine(text = "ready")
    val run = SandboxRunStyles.Default.resolve(theme)
    val console = run.console
    val preview = WebPreviewStyles.Default.resolve(theme)
    val editor = CodeEditorStyles.Default.resolve(theme)
    return listOf(
        ValueSample(name = "SandboxStyle", value = style, copy = style.copy(), changed = style.copy(gap = 1.dp)),
        ValueSample(
            name = "ConsoleLine",
            value = line,
            copy = line.copy(),
            changed = line.copy(level = ConsoleLevel.Error),
        ),
        ValueSample(name = "SandboxRunStyle", value = run, copy = run.copy(), changed = run.copy(gap = 1.dp)),
        ValueSample(
            name = "ConsoleStyle",
            value = console,
            copy = console.copy(),
            changed = console.copy(height = 1.dp),
        ),
        ValueSample(
            name = "WebPreviewStyle",
            value = preview,
            copy = preview.copy(),
            changed = preview.copy(contentHeight = 1.dp),
        ),
        ValueSample(
            name = "CodeEditorStyle",
            value = editor,
            copy = editor.copy(),
            changed = editor.copy(indent = "\t"),
        ),
    )
}
