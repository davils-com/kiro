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

package com.davils.kiro.application.addon.navigation.widget.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.LocalKeyClaims
import com.davils.kiro.application.addon.shortcut.dispatch.LocalKeymap
import com.davils.kiro.application.addon.shortcut.edit.EditActions
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.keymap.Keymap

@Composable
internal fun rememberBindings(isNative: Boolean): (ShortcutAction) -> KeySequence? {
    val keymap = LocalKeymap.current ?: return { action -> action.defaultsOn().firstOrNull() }
    val revision by keymap.revision.collectAsState()
    val isPaused by keymap.paused.collectAsState()
    val isHeld = isNative && isPaused
    val isCovered = isNative && LocalKeyClaims.current?.isCovered == true
    return remember(keymap, revision, isHeld, isCovered) {
        { action -> keymap.firstOf(action).takeIf { !isHeld && isLeftTo(action, isNative, isCovered) } }
    }
}

private fun isLeftTo(action: ShortcutAction, isNative: Boolean, isCovered: Boolean): Boolean {
    val isTakenByField = isNative && action in EditActions
    return !isTakenByField && (!isCovered || action.isAvailableInDialogs)
}

private fun Keymap.firstOf(action: ShortcutAction): KeySequence? {
    val bindings = bindingsOf(action)
    return bindings.firstOrNull()
}
