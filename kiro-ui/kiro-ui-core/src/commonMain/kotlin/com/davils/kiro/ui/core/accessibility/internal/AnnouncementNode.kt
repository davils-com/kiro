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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.liveRegion
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency

internal class AnnouncementNode(private var text: String, private var urgency: Urgency) :
    Modifier.Node(),
    SemanticsModifierNode,
    CompositionLocalConsumerModifierNode {
    override fun onAttach() {
        announce()
    }

    override fun SemanticsPropertyReceiver.applySemantics() {
        if (!isLiveRegionSpoken) liveRegion = modeOf(urgency)
    }

    fun follow(text: String, urgency: Urgency) {
        val isChanged = text != this.text
        this.text = text
        this.urgency = urgency
        invalidateSemantics()
        if (isChanged) announce()
    }

    private fun announce() {
        if (text.isBlank()) return
        currentValueOf(LocalAnnouncer).announce(text = text, urgency = urgency)
    }
}

private fun modeOf(urgency: Urgency): LiveRegionMode = when (urgency) {
    Urgency.Polite -> LiveRegionMode.Polite
    Urgency.Assertive -> LiveRegionMode.Assertive
}
