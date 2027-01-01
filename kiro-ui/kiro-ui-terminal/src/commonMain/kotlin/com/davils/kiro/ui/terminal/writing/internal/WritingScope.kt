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
import androidx.compose.ui.text.input.TextEditingScope

internal class WritingScope(composing: String) : TextEditingScope {
    var composing: String = composing
        private set

    var committed: String = ""
        private set

    override fun deleteSurroundingTextInCodePoints(lengthBeforeCursor: Int, lengthAfterCursor: Int): Unit = Unit

    override fun setSelection(start: Int, end: Int): Unit = Unit

    override fun commitText(text: CharSequence, newCursorPosition: Int) {
        committed += text
        composing = ""
    }

    override fun setComposingRegion(start: Int, end: Int): Unit = Unit

    override fun setComposingText(text: CharSequence, newCursorPosition: Int) {
        composing = text.toString()
    }

    override fun finishComposingText() {
        commitText(text = composing, newCursorPosition = 1)
    }
}
