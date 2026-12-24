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

import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Code
import com.davils.kiro.ui.icons.lucide.Columns2
import com.davils.kiro.ui.icons.lucide.Eye
import com.davils.kiro.ui.icons.lucide.Italic
import com.davils.kiro.ui.icons.lucide.LetterB
import com.davils.kiro.ui.icons.lucide.LetterH
import com.davils.kiro.ui.icons.lucide.Link
import com.davils.kiro.ui.icons.lucide.List
import com.davils.kiro.ui.icons.lucide.ListOrdered
import com.davils.kiro.ui.icons.lucide.ListTodo
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Pencil
import com.davils.kiro.ui.icons.lucide.SquareCode
import com.davils.kiro.ui.icons.lucide.Strikethrough
import com.davils.kiro.ui.icons.lucide.TextQuote
import com.davils.kiro.ui.markdown.editor.MarkdownEditorView
import com.davils.kiro.ui.markdown.editor.MarkdownFormat
import com.davils.kiro.ui.markdown.texts.MarkdownTexts

internal fun iconOf(format: MarkdownFormat): IconGraphic = when (format) {
    MarkdownFormat.Heading -> Lucide.LetterH
    MarkdownFormat.Bold -> Lucide.LetterB
    MarkdownFormat.Italic -> Lucide.Italic
    MarkdownFormat.Strikethrough -> Lucide.Strikethrough
    MarkdownFormat.Code -> Lucide.Code
    MarkdownFormat.Link -> Lucide.Link
    MarkdownFormat.Quote -> Lucide.TextQuote
    MarkdownFormat.BulletList -> Lucide.List
    MarkdownFormat.NumberedList -> Lucide.ListOrdered
    MarkdownFormat.TaskList -> Lucide.ListTodo
    MarkdownFormat.CodeBlock -> Lucide.SquareCode
}

internal fun labelOf(format: MarkdownFormat): Message {
    val texts = MarkdownTexts.format
    return when (format) {
        MarkdownFormat.Heading -> texts.heading
        MarkdownFormat.Bold -> texts.bold
        MarkdownFormat.Italic -> texts.italic
        MarkdownFormat.Strikethrough -> texts.strikethrough
        MarkdownFormat.Code -> texts.code
        MarkdownFormat.Link -> texts.link
        MarkdownFormat.Quote -> texts.quote
        MarkdownFormat.BulletList -> texts.bulletList
        MarkdownFormat.NumberedList -> texts.numberedList
        MarkdownFormat.TaskList -> texts.taskList
        MarkdownFormat.CodeBlock -> texts.codeBlock
    }
}

internal fun iconOf(view: MarkdownEditorView): IconGraphic = when (view) {
    MarkdownEditorView.Write -> Lucide.Pencil
    MarkdownEditorView.Split -> Lucide.Columns2
    MarkdownEditorView.Preview -> Lucide.Eye
}

internal fun labelOf(view: MarkdownEditorView): Message = when (view) {
    MarkdownEditorView.Write -> MarkdownTexts.editor.write
    MarkdownEditorView.Split -> MarkdownTexts.editor.split
    MarkdownEditorView.Preview -> MarkdownTexts.editor.preview
}
