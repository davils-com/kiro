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

package com.davils.kiro.ui.components.menu

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import com.davils.kiro.ui.components.primitive.overlay.LocalOverlayRoom
import com.davils.kiro.ui.components.primitive.overlay.hoverTracking

@Composable
internal fun Modifier.highlightedBy(controller: MenuController, index: Int, isEnabled: Boolean): Modifier {
    val view = remember { BringIntoViewRequester() }
    val isSought = controller.highlighted == index && !controller.isPointed
    val room = LocalOverlayRoom.current
    LaunchedEffect(key1 = isSought, key2 = index, key3 = room.height) {
        if (isSought) {
            withFrameNanos {}
            view.bringIntoView()
        }
    }
    val hovering = Modifier.hoverTracking(
        onHover = { isOver ->
            if (!isOver) controller.leave(index)
            if (isOver && isEnabled) controller.hover(index)
        },
    )
    val reach = Modifier.bringIntoViewRequester(view).focusProperties { canFocus = false }
    return this.then(hovering).then(reach)
}
