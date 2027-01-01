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

@file:OptIn(ExperimentalComposeUiApi::class)

package com.davils.kiro.ui.terminal.writing.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextEditorState
import com.davils.kiro.ui.terminal.view.TerminalViewState

internal class WritingDraft(private val state: TerminalViewState) : TextEditorState {
    override val text: String get() = state.draft

    override val length: Int get() = state.draft.length

    override val selection: TextRange get() = TextRange(length)

    override val composition: TextRange? get() = TextRange(start = 0, end = length).takeIf { length > 0 }

    override fun get(index: Int): Char = state.draft[index]

    override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
        state.draft.subSequence(startIndex, endIndex)

    override fun toString(): String = state.draft
}
