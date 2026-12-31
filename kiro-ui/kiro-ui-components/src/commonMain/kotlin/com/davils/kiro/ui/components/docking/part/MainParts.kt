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

package com.davils.kiro.ui.components.docking.part

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.content.lastWhile
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.panel.DockPanels

private const val WHOLE: Float = 100f
private const val MOST: Float = 80f
private const val MAIN: String = "main"

@Composable
internal fun MainParts(scene: DockScene, main: @Composable () -> Unit) {
    EdgedParts(edges = listOf(null, DockEdge.Bottom), orientation = Orientation.Vertical, scene = scene) {
        val row = listOf(DockEdge.Start, null, DockEdge.End)
        EdgedParts(edges = row, orientation = Orientation.Horizontal, scene = scene, main = main)
    }
}

@Composable
private fun EdgedParts(
    edges: List<DockEdge?>,
    orientation: Orientation,
    scene: DockScene,
    main: @Composable () -> Unit,
) {
    val offered = edges.filterNotNull()
    val open = offered.associateWith { edge -> openAt(edge = edge, scene = scene) }
    val drawn = offered.associateWith { edge ->
        val views = open.getValue(edge)
        key(edge) { lastWhile(isKept = views.isEmpty(), value = views) }
    }
    val reveals = revealsOf(
        parts = offered,
        open = offered.filter { edge -> open.getValue(edge).isNotEmpty() },
        animation = scene.style.panels.openAnimation,
        isBesideOthers = true,
        canLeave = { edge -> isResting(edge = edge, views = drawn.getValue(edge), scene = scene) },
    )
    val shown = edges.filter { edge -> edge == null || edge in reveals }
    val sizes = sharesOf(edges = shown, scene = scene)
    SizedParts(
        parts = shown.zip(sizes) { edge, size ->
            SizedPart(value = edge, key = edge ?: MAIN, size = size, reveal = reveals[edge])
        },
        orientation = orientation,
        style = scene.style,
        onResize = { changed -> resized(edges = shown, sizes = changed, scene = scene) },
    ) { part -> part?.let { edge -> DockPanels(edge = edge, open = drawn.getValue(edge), scene = scene) } ?: main() }
}

private fun openAt(edge: DockEdge, scene: DockScene): List<String> {
    val open = scene.layout.panels.filter { panel -> panel.edge == edge && panel.isOpen && scene.window == null }
    return open.map { panel -> panel.view }
}

private fun isResting(edge: DockEdge, views: List<String>, scene: DockScene): Boolean {
    val resting = scene.layout.panels.filter { panel -> panel.edge == edge && !panel.isOpen }
    return resting.map { panel -> panel.view }.containsAll(views)
}

private fun sharesOf(edges: List<DockEdge?>, scene: DockScene): List<Float> {
    val wanted = edges.filterNotNull().associateWith { edge -> scene.layout.edgeSizes.getValue(edge) }
    val total = wanted.values.sum()
    val factor = minOf(a = 1f, b = MOST / maxOf(a = total, b = 1f))
    return edges.map { edge -> wanted[edge]?.times(factor) ?: (WHOLE - total * factor) }
}

private fun resized(edges: List<DockEdge?>, sizes: List<Float>, scene: DockScene) {
    val changed = edges.zip(sizes).filter { [edge, _] -> edge != null }
    scene.state.change { layout ->
        changed.fold(layout) { found, [edge, size] ->
            edge?.let { side -> found.resize(edge = side, size = size) } ?: found
        }
    }
}
