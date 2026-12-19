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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.transfer.drag

import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.drag.internal.DragSession
import com.davils.kiro.ui.transfer.drag.internal.transferDataOf
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * Lets a person drag this element, within the window, into another window of the application and into other programs,
 * with the mouse or after a long press with the finger.
 *
 * Other programs see the texts, links, images and files of the content, the objects of the application never leave it.
 * In a browser only texts and links leave the page. Dragging needs a steady hand, so offer another way to the same
 * result, such as a menu entry or the clipboard.
 *
 * @param content returns what is dragged at the moment the person starts, or `null` when nothing can be dragged now.
 * @param actions what the source allows; the system picks from them by the keys the person holds. It must not be
 * empty.
 * @param decoration draws what follows the pointer, in the size of this element; the element itself by default.
 * @param onFinish called when the drag ended, with what became of the content or `null` when nobody took it. After a
 * [TransferAction.Move] the source removes the content.
 * @return the modifier.
 * @throws IllegalArgumentException if [actions] is empty.
 * @since 1.0.0
 */
public fun Modifier.dragSource(
    content: () -> TransferContent?,
    actions: Set<TransferAction> = setOf(TransferAction.Copy),
    decoration: (DrawScope.() -> Unit)? = null,
    onFinish: (TransferAction?) -> Unit = {},
): Modifier {
    require(actions.isNotEmpty()) { "A drag source must allow at least one action." }
    val allowed = actions.immutableList()
    val begin = { grip: Offset ->
        val session = content()?.let { dragged ->
            DragSession(content = dragged, actions = allowed, onFinish = onFinish)
        }
        session?.let { begun -> transferDataOf(session = begun, grip = grip) }
    }
    if (decoration == null) return dragAndDropSource(begin)
    return dragAndDropSource(drawDragDecoration = decoration, transferData = begin)
}
