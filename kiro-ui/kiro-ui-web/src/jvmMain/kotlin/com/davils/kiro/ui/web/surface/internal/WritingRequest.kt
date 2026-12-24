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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.EditCommand
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.ImeOptions
import androidx.compose.ui.text.input.TextEditingScope
import androidx.compose.ui.text.input.TextEditorState
import androidx.compose.ui.text.input.TextFieldValue
import com.davils.kiro.platform.web.view.ViewInput

internal class WritingRequest(input: ViewInput, caret: () -> Rect?) :
    PlatformTextInputMethodRequest {
    private val draft = WritingDraft()

    override val value: () -> TextFieldValue = { TextFieldValue(text = draft.text, selection = draft.selection) }

    override val state: TextEditorState = draft

    override val imeOptions: ImeOptions = ImeOptions.Default

    override val onEditCommand: (List<EditCommand>) -> Unit = {}

    override val onImeAction: ((ImeAction) -> Unit)? = null

    override val textLayoutResult: () -> TextLayoutResult? = { null }

    override val focusedRectInRoot: () -> Rect? = caret

    override val textFieldRectInRoot: () -> Rect? = caret

    override val textClippingRectInRoot: () -> Rect? = caret

    override val unclippedTextOffsetInRoot: () -> Offset? = { caret()?.topLeft }

    override val editText: (TextEditingScope.() -> Unit) -> Unit = { edit ->
        val scope = WritingScope(draft.text)
        scope.edit()
        val isEnded = draft.text.isNotEmpty() && scope.committed.isEmpty()
        draft.text = scope.composing
        if (scope.committed.isNotEmpty()) input.write(scope.committed)
        val isChanged = scope.composing.isNotEmpty() || isEnded
        if (isChanged) input.compose(text = scope.composing, cursor = scope.composing.length)
    }
}
