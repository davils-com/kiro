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
package com.davils.kiro.ui.components.docking.drag

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.primitive.interaction.detectHeldDrags

@Composable
internal fun Modifier.dragHandle(view: String, item: DockItem, drag: DockDrag): Modifier {
    val latest by rememberUpdatedState(item)
    var place by remember { mutableStateOf<LayoutCoordinates?>(value = null) }
    val dragged = Modifier.pointerInput(view, drag) {
        val screenOf = { position: Offset ->
            val attached = place?.takeIf { found -> found.isAttached }
            attached?.run { localToScreen(position) / density } ?: Offset.Unspecified
        }
        try {
            detectHeldDrags(
                onStart = { drag.begin(view = view, item = latest) },
                onEnd = drag::end,
                onDrag = { change, _ -> drag.moveTo(screenOf(change.position)) },
            )
        } finally {
            if (drag.held?.view == view) drag.cancel()
        }
    }
    return onGloballyPositioned { coordinates -> place = coordinates }.then(dragged)
}

internal fun Modifier.dropMark(area: DropArea, kind: DropKind, id: Any = Unit): Modifier =
    onGloballyPositioned { coordinates -> area.place(mark = DropMark(kind = kind, id = id), coordinates = coordinates) }
