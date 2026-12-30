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

package com.davils.kiro.ui.components.docking.layout.internal

import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockPanel

internal fun DockLayout.homesAsShown(): Map<String, DockEdge> {
    val shown = panels.map { panel -> panel.view }.filter { view -> view in homes }
    val next = shown.iterator()
    val order = homes.keys.map { view -> view.takeIf { view !in shown } ?: next.next() }
    return order.associateWith { view -> homes.getValue(view) }
}

internal fun DockLayout.settledAtHome(view: String): DockLayout {
    val edge = homes.getValue(view)
    val later = homesAsShown().keys.dropWhile { found -> found != view }
    val next = panels.indexOfFirst { panel -> panel.edge == edge && panel.view in later }
    val index = next.takeIf { found -> found >= 0 } ?: panels.size
    val panel = DockPanel(view = view, edge = edge)
    return copy(panels = panels.take(index) + panel + panels.drop(index))
}
