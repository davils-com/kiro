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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.requireLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.core.focus.FocusRegions
import com.davils.kiro.ui.core.focus.FocusScopeState

internal class FocusRegionNode(private var regions: FocusRegions, state: FocusScopeState) :
    Modifier.Node(),
    GlobalPositionAwareModifierNode {
    private var coordinates: LayoutCoordinates? = null

    var state: FocusScopeState = state
        private set

    val isPlaced: Boolean get() = coordinates?.isAttached == true

    private val position: Offset
        get() = coordinates?.takeIf { layout -> layout.isAttached }?.positionInWindow() ?: Offset.Zero

    private val start: Float
        get() {
            val isReversed = isAttached && requireLayoutDirection() == LayoutDirection.Rtl
            val left = position.x
            return (-left).takeIf { isReversed } ?: left
        }

    override fun onAttach() {
        regions.add(this)
    }

    override fun onDetach() {
        regions.remove(this)
        coordinates = null
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        this.coordinates = coordinates
    }

    fun update(regions: FocusRegions, state: FocusScopeState) {
        this.regions.remove(this)
        this.regions = regions
        this.state = state
        regions.add(this)
    }

    companion object {
        val ORDER: Comparator<FocusRegionNode> =
            compareBy({ region -> region.position.y }, { region -> region.start })
    }
}
