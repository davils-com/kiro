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
import com.davils.kiro.ui.components.docking.layout.DockTarget

internal fun DockLayout.edgesOf(view: String): Collection<DockEdge> = limits[view] ?: DockEdge.entries

internal fun DockLayout.returnedWithin(view: String, edges: Set<DockEdge>): DockLayout {
    val panel = panelOf(view)?.takeIf { found -> found.edge !in edges } ?: return this
    val moved = move(view = view, target = DockTarget.Stripe(homes.getValue(view)))
    return moved.showIcon(view = view, isShown = panel.isIconShown)
}
