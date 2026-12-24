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

package com.davils.kiro.ui.markdown.editor.internal

import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.markdown.editor.MarkdownFormat

internal object Formatting {
    fun edited(text: String, selection: TextRange, format: MarkdownFormat): TextEdit {
        val inline = InlineFormatting(text = text, selection = selection)
        val lines = LineFormatting(text = text, selection = selection)
        return when (format) {
            MarkdownFormat.Bold -> inline.marked("**")
            MarkdownFormat.Italic -> inline.marked("*")
            MarkdownFormat.Strikethrough -> inline.marked("~~")
            MarkdownFormat.Code -> inline.code()
            MarkdownFormat.Link -> inline.link()
            MarkdownFormat.Heading -> lines.heading()
            MarkdownFormat.Quote -> lines.quote()
            MarkdownFormat.BulletList -> lines.list(LineKind.Bullet)
            MarkdownFormat.NumberedList -> lines.list(LineKind.Number)
            MarkdownFormat.TaskList -> lines.list(LineKind.Task)
            MarkdownFormat.CodeBlock -> lines.codeBlock()
        }
    }
}
