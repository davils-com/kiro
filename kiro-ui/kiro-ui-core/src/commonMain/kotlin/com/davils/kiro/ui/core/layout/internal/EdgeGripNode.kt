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

package com.davils.kiro.ui.core.layout.internal

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import com.davils.kiro.ui.core.layout.EdgeGrips

internal class EdgeGripNode(private var grips: EdgeGrips) :
    Modifier.Node(),
    GlobalPositionAwareModifierNode {
    var root: LayoutCoordinates? = null
        private set

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        root = coordinates.findRootCoordinates()
        grips.place(grip = this, bounds = coordinates.boundsInRoot())
    }

    override fun onDetach() {
        grips.remove(this)
        root = null
    }

    fun follow(grips: EdgeGrips) {
        val bounds = this.grips.remove(this)
        this.grips = grips
        bounds?.let { known -> grips.place(grip = this, bounds = known) }
    }
}
