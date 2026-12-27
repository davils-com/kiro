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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange

@Stable
internal class ValueField(
    initial: String,
    private val maxLength: State<Int>,
    private val onValueChange: State<(String) -> Unit>,
) : InputTransformation {
    val state: TextFieldState = TextFieldState(initialText = initial)
    private var beforeEdit: Pair<String, TextRange>? = null
    private var known: String = initial
    private var shown: String = initial

    var round: Int by mutableIntStateOf(0)
        private set

    override fun TextFieldBuffer.transformInput() {
        val limit = maxLength.value
        if (length > limit) replace(start = limit, end = length, text = "")
        val proposed = toString()
        val original = originalText.toString()
        if (proposed == original) return
        beforeEdit = original to originalSelection
        known = proposed
        onValueChange.value(proposed)
    }

    fun settle(value: String) {
        val isForeign = value != shown
        shown = value
        val isShowing = state.text.contentEquals(value)
        if (isShowing) beforeEdit = null
        if (isShowing) known = value
        val isRestored = !isForeign && !state.text.contentEquals(known)
        if (isRestored) restore()
        if (!isShowing && !isRestored) show(value)
    }

    private fun restore() {
        known = state.text.toString()
        onValueChange.value(known)
        round += 1
    }

    private fun show(value: String) {
        val edited = beforeEdit
        val restored = edited?.takeIf { (text, _) -> text == value }?.second
        beforeEdit = null
        known = value
        state.edit {
            val kept = selectionOf(previous = selection, previousLength = length, value = value)
            replace(start = 0, end = length, text = value)
            selection = restored ?: kept
        }
        if (edited == null) state.undoState.clearHistory()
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
    DisposableEffect(key1 = value, key2 = field.state.text.toString(), key3 = field.round) {
        field.settle(value)
        onDispose {}
    }
    return field
}

private fun selectionOf(previous: TextRange, previousLength: Int, value: String): TextRange {
    if (previous.collapsed && previous.end == previousLength) return TextRange(value.length)
    return TextRange(start = previous.start.coerceAtMost(value.length), end = previous.end.coerceAtMost(value.length))
}
