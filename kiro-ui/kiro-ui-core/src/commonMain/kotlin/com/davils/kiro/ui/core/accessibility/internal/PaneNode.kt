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

package com.davils.kiro.ui.core.accessibility.internal

import androidx.compose.ui.Modifier
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateSemantics
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency

internal class PaneNode(private var pane: PaneElement) :
    Modifier.Node(),
    SemanticsModifierNode,
    CompositionLocalConsumerModifierNode {
    override fun onAttach() {
        announce()
    }

    override fun SemanticsPropertyReceiver.applySemantics() {
        isTraversalGroup = true
        if (pane.isModal) dialog()
        pane.title?.let { title ->
            paneTitle = title
            contentDescription = title
        }
    }

    fun follow(pane: PaneElement) {
        val isChanged = pane != this.pane
        this.pane = pane
        if (!isChanged) return
        invalidateSemantics()
        announce()
    }

    private fun announce() {
        val isSpoken = pane.isModal && isLiveRegionSpoken
        val text = listOfNotNull(pane.title, pane.description).joinToString(separator = ". ")
        if (isSpoken || text.isEmpty()) return
        currentValueOf(LocalAnnouncer).announce(text = text, urgency = Urgency.Polite)
    }
}
