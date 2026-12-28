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

package com.davils.kiro.ui.transfer.drag.internal

import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTargetModifierNode
import androidx.compose.ui.node.DelegatingNode
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.drag.Drop
import com.davils.kiro.ui.transfer.drag.TransferAction
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

private val lapse: Duration = 100.milliseconds

internal class DropTargetNode(private var spec: DropSpec) : DelegatingNode() {
    private var offer: Offer = Offer(emptySet())
    private var parting: Job? = null

    private val target: DragAndDropTarget = object : DragAndDropTarget {
        override fun onStarted(event: DragAndDropEvent) {
            parting?.cancel()
            spec.state.begin(offer.kinds)
            watchEnd { spec.state.end() }
        }

        override fun onEntered(event: DragAndDropEvent) {
            parting?.cancel()
            spec.state.enter()
        }

        override fun onExited(event: DragAndDropEvent) {
            part { spec.state.leave() }
        }

        override fun onEnded(event: DragAndDropEvent) {
            part { spec.state.end() }
        }

        override fun onDrop(event: DragAndDropEvent): Boolean {
            spec.state.end()
            return take(event)
        }
    }

    init {
        delegate(DragAndDropTargetModifierNode(shouldStartDragAndDrop = ::isWanted, target = target))
    }

    fun follow(spec: DropSpec) {
        if (spec.state !== this.spec.state) this.spec.state.end()
        this.spec = spec
    }

    override fun onDetach() {
        spec.state.end()
    }

    private fun part(onGone: () -> Unit) {
        parting?.cancel()
        parting = coroutineScope.launch {
            delay(lapse)
            onGone()
        }
    }

    private fun isWanted(event: DragAndDropEvent): Boolean {
        offer = offerOf(event)
        return spec.isEnabled && spec.filter.accepts(kinds = offer.kinds, keys = offer.keys)
    }

    private fun take(event: DragAndDropEvent): Boolean {
        val action = actionOf(event = event, allowed = spec.actions)
        val drop = action?.takeIf { spec.isEnabled }?.let { chosen -> dropOf(event = event, action = chosen) }
        val isTaken = drop != null && spec.onDrop(drop)
        settle(action.takeIf { isTaken })
        return isTaken
    }

    private fun dropOf(event: DragAndDropEvent, action: TransferAction): Drop? {
        val read = contentOf(event = event, kinds = spec.filter.readable)
        val content = read.getOrNull()
        val refusal = read.failureOrNull() ?: TransferRefusal.Unreadable.takeIf { content == null }
        refusal?.let(spec.onRefuse)
        return content?.let { found -> Drop(content = found, action = action) }
    }
}
