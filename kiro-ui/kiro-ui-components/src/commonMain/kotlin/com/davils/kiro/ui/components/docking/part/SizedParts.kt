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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.style.DockAreaStyle
import com.davils.kiro.ui.components.resizable.ResizablePanel
import com.davils.kiro.ui.components.resizable.ResizablePanels
import com.davils.kiro.ui.components.resizable.ResizableState
import kotlinx.coroutines.flow.filterNotNull
import kotlin.math.abs

private const val WHOLE: Float = 100f
private const val NEAR: Float = 0.05f

@Composable
internal fun <T> SizedParts(
    parts: List<SizedPart<T>>,
    orientation: Orientation,
    style: DockAreaStyle,
    onResize: (List<Float>) -> Unit,
    content: @Composable (value: T) -> Unit,
) {
    val sizes = parts.map { part -> part.size }
    val state = remember(parts.map { part -> part.key }) { ResizableState(sizes) }
    val known by rememberUpdatedState(sizes)
    val report by rememberUpdatedState(onResize)
    LaunchedEffect(state, sizes) { state.follow(sizes) }
    LaunchedEffect(state) {
        val settled = snapshotFlow { state.sizes.takeUnless { state.isDragging } }
        settled.filterNotNull().collect { found -> if (!isNear(first = found, second = known)) report(found) }
    }
    val least = minOf(a = style.leastShare, b = WHOLE / (parts.size + 1))
    val panels = parts.map { part ->
        ResizablePanel(
            limits = least..WHOLE,
            isCollapsible = false,
            collapsedSize = 0f,
            key = part.key,
            reveal = part.reveal,
        ) { content(part.value) }
    }
    ResizablePanels(state = state, panels = panels, orientation = orientation, style = style.dividers)
}

private fun isNear(first: List<Float>, second: List<Float>): Boolean =
    first.size == second.size && first.zip(second).all { [one, other] -> abs(one - other) < NEAR }
