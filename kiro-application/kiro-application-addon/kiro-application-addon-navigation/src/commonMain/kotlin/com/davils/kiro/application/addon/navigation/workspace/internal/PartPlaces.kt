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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.ui.components.docking.layout.DockPlace

private val POSITIONS: IntRange = -Limits.MAX_WINDOW_EXTENT..Limits.MAX_WINDOW_EXTENT
private val SIZES: IntRange = 1..Limits.MAX_WINDOW_EXTENT

internal class PartPlaces(private val settings: WorkspaceSettings<*>, private val board: WorkspaceBoard) {
    fun geometryOf(part: Int): WindowGeometry? {
        val window = board.whole.windows.firstOrNull { found -> found.id == part }
        return window?.place?.let(::geometryOf)
    }

    fun record(part: Int, geometry: WindowGeometry): Boolean {
        val place = DockPlace(
            x = geometry.x,
            y = geometry.y,
            width = geometry.width,
            height = geometry.height,
            isMaximized = geometry.mode == WindowMode.Maximized,
        )
        return board.change { layout -> layout.place(window = part, place = place) }
    }

    override fun toString(): String = "PartPlaces($board)"

    private fun geometryOf(place: DockPlace): WindowGeometry = WindowGeometry(
        x = place.x.coerceIn(POSITIONS),
        y = place.y.coerceIn(POSITIONS),
        width = (place.width ?: settings.windowWidth).coerceIn(SIZES),
        height = (place.height ?: settings.windowHeight).coerceIn(SIZES),
        mode = WindowMode.Maximized.takeIf { place.isMaximized } ?: WindowMode.Floating,
    )
}
