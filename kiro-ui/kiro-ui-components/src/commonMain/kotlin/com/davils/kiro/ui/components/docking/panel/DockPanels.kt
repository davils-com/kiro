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
package com.davils.kiro.ui.components.docking.panel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.part.SizedParts

private const val WHOLE: Float = 100f

@Composable
internal fun DockPanels(edge: DockEdge, scene: DockScene) {
    val open = scene.layout.panels.filter { panel -> panel.edge == edge && panel.isOpen }
    val views = open.map { panel -> panel.view }
    var sizes by remember(views) { mutableStateOf(views.map { _ -> WHOLE / views.size }) }
    SizedParts(
        parts = views,
        sizes = sizes,
        orientation = Orientation.Horizontal.takeIf { edge == DockEdge.Bottom } ?: Orientation.Vertical,
        style = scene.style,
        onResize = { changed -> sizes = changed },
    ) { index -> DockPanelView(view = views[index], scene = scene) }
}
