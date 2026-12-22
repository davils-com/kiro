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

package com.davils.kiro.ui.components.tour

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.node.GlobalPositionAwareModifierNode

internal class TourTargetNode(private var state: TourState, private var key: String) :
    Modifier.Node(),
    GlobalPositionAwareModifierNode {
    var bounds: Rect? = null
        private set

    override fun onAttach() {
        state.owners.enter(node = this, key = key)
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        bounds = coordinates.boundsInRoot()
        state.owners.show(node = this, key = key)
    }

    override fun onDetach() {
        state.owners.leave(node = this, key = key)
        bounds = null
    }

    fun follow(state: TourState, key: String) {
        if (state === this.state && key == this.key) return
        this.state.owners.leave(node = this, key = this.key)
        this.state = state
        this.key = key
        state.owners.enter(node = this, key = key)
    }
}
