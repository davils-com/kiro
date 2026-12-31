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

package com.davils.kiro.ui.components.menubar

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.davils.kiro.ui.components.menubar.internal.MenubarStateKeys

/**
 * Opens the [Menubar] of [state] with the keys that go to this element or to one inside it, as [MenubarOptions] says:
 * Alt on its own, F10, and Alt with the letter of a menu.
 *
 * The element with the focus and every element between it and this one get a key first, so a shortcut such as Alt+1
 * that one of them handles never opens the menubar. Alt counts as pressed on its own only while no other key and no
 * button of the mouse is pressed before it is released. Set it on the content of the window and on what lies beside
 * it, such as the title bar.
 *
 * @param state the state of the menubar.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.menubarKeys(state: MenubarState): Modifier {
    val keys = MenubarStateKeys(state)
    val watched = onPreviewKeyEvent { event ->
        keys.watch(event)
        false
    }
    return watched.onKeyEvent(keys::handle).pointerInput(state) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Press) state.alt.disturb()
            }
        }
    }
}
