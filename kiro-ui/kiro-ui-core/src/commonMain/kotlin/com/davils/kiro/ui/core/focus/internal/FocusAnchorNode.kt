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

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusRequesterModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.node.traverseAncestors

internal class FocusAnchorNode(key: String) : Modifier.Node(), FocusEventModifierNode, FocusRequesterModifierNode {
    private val scopes: MutableList<FocusScopeNode> = mutableListOf()

    var key: String = key
        private set

    var input: TextInputNode? = null
        private set

    private var isMarked: Boolean = false

    override fun onAttach() {
        traverseAncestors(FocusScopeNode) { ancestor ->
            (ancestor as? FocusScopeNode)?.let { scope -> scopes += scope }
            true
        }
        traverseAncestors(TextInputNode) { ancestor ->
            input = ancestor as? TextInputNode
            false
        }
        scopes.forEach { scope -> scope.add(this) }
    }

    override fun onDetach() {
        scopes.forEach { scope -> scope.remove(this) }
        scopes.clear()
        input = null
        isMarked = false
    }

    override fun onFocusEvent(focusState: FocusState) {
        val isGained = focusState.hasFocus && !isMarked
        isMarked = focusState.hasFocus
        if (isGained) scopes.forEach { scope -> scope.mark(this) }
    }

    fun rename(key: String) {
        if (key == this.key) return
        scopes.forEach { scope -> scope.remove(this) }
        this.key = key
        scopes.forEach { scope -> scope.add(this) }
        if (isMarked) scopes.forEach { scope -> scope.mark(this) }
    }
}
