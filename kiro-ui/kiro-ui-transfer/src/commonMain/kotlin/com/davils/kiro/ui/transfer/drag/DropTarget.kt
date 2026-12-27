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

import androidx.compose.ui.Modifier
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.drag.internal.DropSpec
import com.davils.kiro.ui.transfer.drag.internal.DropTargetElement
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * Takes what a person drops on this element, from this window, from another window of the application or from another
 * program.
 *
 * In a browser an image comes as a file, because the page cannot read it otherwise while it is dropped.
 *
 * @param accepts what the target takes; while anything else is dragged, the target stays as it is and the system shows
 * that it cannot be dropped.
 * @param state what the target shows meanwhile.
 * @param actions what may become of the content; a drop with another action is refused.
 * @param isEnabled whether the target takes anything now.
 * @param onRefuse called when the content was dropped but not taken over, because it is too large or its source did
 * not hand over anything the target takes.
 * @param onDrop called with the content on the thread of the user interface; it returns whether the target takes it,
 * which the source learns. Work that takes time, such as reading files, belongs in a coroutine.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.dropTarget(
    accepts: DropFilter,
    state: DropTargetState,
    actions: Set<TransferAction> = TransferAction.entries.toSet(),
    isEnabled: Boolean = true,
    onRefuse: (TransferRefusal) -> Unit = {},
    onDrop: (Drop) -> Boolean,
): Modifier {
    val spec = DropSpec(
        filter = accepts,
        state = state,
        actions = actions.immutableList(),
        isEnabled = isEnabled,
        onRefuse = onRefuse,
        onDrop = onDrop,
    )
    return this then DropTargetElement(spec)
}
