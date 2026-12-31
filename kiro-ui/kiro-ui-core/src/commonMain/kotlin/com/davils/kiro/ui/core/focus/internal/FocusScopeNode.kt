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

import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.FocusTargetModifierNode
import androidx.compose.ui.focus.Focusability
import androidx.compose.ui.focus.requestFocus
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.TraversableNode.Companion.TraverseDescendantsAction
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateSemantics
import androidx.compose.ui.node.traverseAncestors
import androidx.compose.ui.node.traverseDescendants
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.focused
import com.davils.kiro.ui.core.focus.FocusScopeState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val RESTORE_FRAMES: Int = 10

internal class FocusScopeNode(
    private var state: FocusScopeState,
    private var isEnabled: Boolean,
    private val isEntered: Boolean,
) : DelegatingNode(), TraversableNode, CompositionLocalConsumerModifierNode, SemanticsModifierNode {
    private val target: FocusTargetModifierNode =
        delegate(FocusTargetModifierNode(focusability = Focusability.Never, onFocusChange = ::changed))
    private val anchors: MutableMap<String, MutableList<FocusAnchorNode>> = mutableMapOf()
    private val initials: MutableList<InitialFocusNode> = mutableListOf()
    private var settling: Job? = null
    private var isReleasing: Boolean = false

    override val traverseKey: Any get() = Key

    private val hasFocus: Boolean get() = target.focusState.hasFocus

    private val isSelfFocused: Boolean get() = target.focusState.isFocused

    override fun onAttach() {
        state.node = this
        val isEntering = isEntered && isEnabled
        if (isEntering) {
            val _ = coroutineScope.launch { if (!hasFocus) enter() }
        }
    }

    override fun onDetach() {
        forget()
        settling = null
        anchors.clear()
        initials.clear()
    }

    override fun SemanticsPropertyReceiver.applySemantics() {
        if (isSelfFocused) focused = true
    }

    fun update(state: FocusScopeState, isEnabled: Boolean) {
        if (this.state !== state) {
            forget()
            this.state = state
            state.node = this
            show(target.focusState)
        }
        this.isEnabled = isEnabled
    }

    private fun forget() {
        if (state.node !== this) return
        state.node = null
        state.hasFocus = false
        state.isElementFocused = false
    }

    fun enter(): Boolean {
        if (!isEnabled || !isAttached) return false
        return settle() || await()
    }

    fun release() {
        if (!isAttached || !hasFocus) return
        isReleasing = true
        currentValueOf(LocalFocusManager).clearFocus(force = true)
        isReleasing = false
    }

    fun add(anchor: FocusAnchorNode) {
        anchors.getOrPut(anchor.key) { mutableListOf() } += anchor
    }

    fun remove(anchor: FocusAnchorNode) {
        val same = anchors[anchor.key] ?: return
        same -= anchor
        val isInputLost = anchor.input != null && state.input === anchor.input
        if (isInputLost) state.input = null
        if (same.isEmpty()) anchors -= anchor.key
    }

    fun mark(anchor: FocusAnchorNode) {
        val same = anchors[anchor.key] ?: return
        if (!isEnabled) return
        state.mark = FocusMark(key = anchor.key, index = same.indexOf(anchor), count = same.size)
        state.input = anchor.input
    }

    fun add(initial: InitialFocusNode) {
        initials += initial
        val isWaiting = isSelfFocused && state.mark == null
        if (isWaiting) {
            val _ = coroutineScope.launch { if (isSelfFocused) settle() }
        }
    }

    fun remove(initial: InitialFocusNode) {
        initials -= initial
    }

    private fun settle(): Boolean = settleHere() || settleWithin()

    private fun settleHere(): Boolean {
        val mark = state.mark ?: return begin()
        return restore(mark)
    }

    private fun settleWithin(): Boolean {
        var isSettled = false
        traverseDescendants(Key) { node ->
            val inner = (node as? FocusScopeNode)?.takeIf { found -> found.isEnabled }
            isSettled = inner?.settle() == true
            val next = TraverseDescendantsAction.SkipSubtreeAndContinueTraversal
            TraverseDescendantsAction.CancelTraversal.takeIf { isSettled } ?: next
        }
        return isSettled
    }

    private fun restore(mark: FocusMark): Boolean {
        val same = anchors[mark.key].orEmpty()
        return same.size == mark.count && same[mark.index].requestFocus()
    }

    private fun begin(): Boolean = initials.firstOrNull()?.requestFocus() ?: false

    private fun await(): Boolean {
        val isHeld = hold()
        if (isHeld) {
            settling?.cancel()
            settling = coroutineScope.launch { awaitElement() }
        }
        return isHeld
    }

    private fun hold(): Boolean {
        target.focusability = Focusability.Always
        val isHeld = target.requestFocus()
        if (!isHeld) target.focusability = Focusability.Never
        return isHeld
    }

    private suspend fun awaitElement() {
        repeat(RESTORE_FRAMES) {
            withFrameNanos { _ -> }
            if (!isSelfFocused || settle()) return
        }
        val _ = begin()
    }

    private fun changed(previous: FocusState, current: FocusState) {
        if (state.node === this) show(current)
        if (previous.isFocused != current.isFocused) invalidateSemantics()
        if (!current.isFocused) target.focusability = Focusability.Never
        val isElementLost = previous.hasFocus && !previous.isFocused && !current.hasFocus
        val isLost = isElementLost && isEnabled && !isReleasing
        if (isLost) {
            val _ = coroutineScope.launch { keep() }
        }
    }

    private fun show(focus: FocusState) {
        state.hasFocus = focus.hasFocus
        state.isElementFocused = focus.hasFocus && !focus.isFocused
    }

    private suspend fun keep() {
        withFrameNanos { _ -> }
        val window = currentValueOf(LocalWindowInfo)
        val _ = snapshotFlow { window.isWindowFocused }.first { isFocused -> isFocused }
        val isAbandoned = isEnabled && !isLayerFocused() && !isFocusEmbedded()
        if (isAbandoned) {
            val _ = hold()
        }
    }

    private fun isLayerFocused(): Boolean {
        var isFocused = hasFocus
        traverseAncestors(Key) { ancestor ->
            isFocused = isFocused || (ancestor as? FocusScopeNode)?.hasFocus == true
            !isFocused
        }
        return isFocused
    }

    companion object Key
}
