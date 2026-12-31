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

package com.davils.kiro.application.addon.shortcut.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalShortcutLevel

/**
 * Carries out the [EditActions] in the text field of the window that has the focus, or had it before something beside
 * the content took it, such as a menu bar. An action the field cannot do now counts as not handled, so that a menu
 * shows it disabled: copying without a selection, copying a password, and every change of a field that is only read.
 *
 * Call it in a [com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHost]; the navigation does so for a window
 * whose menus hold one of the actions.
 *
 * @since 1.0.0
 */
@Composable
public fun EditShortcuts() {
    val focus = LocalShortcutLevel.current?.run { host.focus } ?: return
    EditActions.ALL.forEach { [edit, action] ->
        key(edit) {
            ShortcutHandler(action, isEnabled = focus.canEdit(edit)) { val _ = focus.edit(edit) }
        }
    }
}
