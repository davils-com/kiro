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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.ui.markdown.editor.MarkdownEditorState
import com.davils.kiro.ui.markdown.editor.MarkdownFormat

private val Plain: Map<Key, MarkdownFormat> = mapOf(
    Key.B to MarkdownFormat.Bold,
    Key.I to MarkdownFormat.Italic,
    Key.E to MarkdownFormat.Code,
    Key.K to MarkdownFormat.Link,
)

private val Shifted: Map<Key, MarkdownFormat> = mapOf(
    Key.H to MarkdownFormat.Heading,
    Key.X to MarkdownFormat.Strikethrough,
    Key.E to MarkdownFormat.CodeBlock,
    Key.Seven to MarkdownFormat.NumberedList,
    Key.Eight to MarkdownFormat.BulletList,
    Key.Nine to MarkdownFormat.TaskList,
    Key.Period to MarkdownFormat.Quote,
)

private val enterKeys: Set<Key> = setOf(Key.Enter, Key.NumPadEnter)

internal fun MarkdownEditorState.handled(event: KeyEvent): Boolean {
    if (event.type != KeyEventType.KeyDown || event.isAltPressed) return false
    val isShortcut = event.isCtrlPressed || event.isMetaPressed
    val formats = Shifted.takeIf { event.isShiftPressed } ?: Plain
    val format = formats[event.key].takeIf { isShortcut }
    val isEnter = event.key in enterKeys && !isShortcut && !event.isShiftPressed
    format?.let(::apply)
    val isContinued = isEnter && continueList()
    return format != null || isContinued
}
