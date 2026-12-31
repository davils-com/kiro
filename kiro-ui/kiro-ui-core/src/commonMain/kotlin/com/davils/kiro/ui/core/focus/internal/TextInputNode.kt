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

package com.davils.kiro.ui.core.focus.internal

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.getOrNull
import com.davils.kiro.ui.core.focus.LocalInputModality
import com.davils.kiro.ui.core.focus.TextEdit

internal class TextInputNode(state: TextFieldState?) :
    Modifier.Node(),
    KeyInputModifierNode,
    CompositionLocalConsumerModifierNode,
    SemanticsModifierNode,
    TraversableNode {
    var state: TextFieldState? by mutableStateOf(state)
    private var held: HeldText by mutableStateOf(HeldText.None)

    override val traverseKey: Any get() = Key

    override fun onAttach() {
        holdLastLine()
    }

    override fun onDetach() {
        held = HeldText.None
    }

    override fun onPreKeyEvent(event: KeyEvent): Boolean {
        currentValueOf(LocalInputModality)?.onTextKey(event)
        return false
    }

    override fun onKeyEvent(event: KeyEvent): Boolean = false

    override fun SemanticsPropertyReceiver.applySemantics() {
        val field = this as? SemanticsConfiguration ?: return
        val isFocused = field.getOrNull(SemanticsProperties.Focused) == true
        if (isFocused) held = HeldText.of(field)
    }

    fun can(edit: TextEdit): Boolean = when (edit) {
        TextEdit.Undo -> held.isEditable && state?.run { undoState.canUndo } == true
        TextEdit.Redo -> held.isEditable && state?.run { undoState.canRedo } == true
        TextEdit.Cut, TextEdit.Copy, TextEdit.Paste, TextEdit.SelectAll -> edit in held.possible
    }

    fun perform(edit: TextEdit, enter: () -> Boolean): Boolean {
        val left = held
        if (!enter()) return false
        val history = state?.run { undoState }
        return when (edit) {
            TextEdit.Undo -> history?.undo() != null
            TextEdit.Redo -> history?.redo() != null
            TextEdit.Cut, TextEdit.Copy, TextEdit.Paste, TextEdit.SelectAll -> left.perform(edit)
        }
    }

    companion object Key
}
