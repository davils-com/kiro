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

package com.davils.kiro.ui.components.primitive.textfield

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.text.TextRange

@Stable
internal class ValueField(
    initial: String,
    private val maxLength: State<Int>,
    private val onValueChange: State<(String) -> Unit>,
) : InputTransformation {
    val state: TextFieldState = TextFieldState(initialText = initial)
    private var beforeEdit: Pair<String, TextRange>? = null

    override fun TextFieldBuffer.transformInput() {
        val limit = maxLength.value
        if (length > limit) replace(start = limit, end = length, text = "")
        val proposed = toString()
        val original = originalText.toString()
        if (proposed == original) return
        beforeEdit = original to originalSelection
        onValueChange.value(proposed)
    }

    fun isShowing(value: String): Boolean = state.text.contentEquals(value)

    fun show(value: String) {
        val restored = beforeEdit?.takeIf { (text, _) -> text == value }?.second
        beforeEdit = null
        state.edit {
            val kept = selectionOf(previous = selection, previousLength = length, value = value)
            replace(start = 0, end = length, text = value)
            selection = restored ?: kept
        }
    }
}

@Composable
internal fun rememberValueField(
    value: String,
    onValueChange: (String) -> Unit,
    maxLength: Int = Int.MAX_VALUE,
): ValueField {
    val currentMaxLength = rememberUpdatedState(maxLength)
    val currentOnValueChange = rememberUpdatedState(onValueChange)
    val field = remember {
        ValueField(initial = value, maxLength = currentMaxLength, onValueChange = currentOnValueChange)
    }
    if (!field.isShowing(value)) SideEffect { field.show(value) }
    return field
}

private fun selectionOf(previous: TextRange, previousLength: Int, value: String): TextRange {
    if (previous.collapsed && previous.end == previousLength) return TextRange(value.length)
    return TextRange(start = previous.start.coerceAtMost(value.length), end = previous.end.coerceAtMost(value.length))
}
