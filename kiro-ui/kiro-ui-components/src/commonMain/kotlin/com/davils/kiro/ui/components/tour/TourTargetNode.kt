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
    private var bounds: Rect? = null

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val placed = coordinates.boundsInRoot()
        bounds = placed
        state.targets[key] = placed
    }

    override fun onDetach() {
        state.targets -= key
        bounds = null
    }

    fun follow(state: TourState, key: String) {
        this.state.targets -= this.key
        this.state = state
        this.key = key
        bounds?.let { placed -> state.targets[key] = placed }
    }
}
