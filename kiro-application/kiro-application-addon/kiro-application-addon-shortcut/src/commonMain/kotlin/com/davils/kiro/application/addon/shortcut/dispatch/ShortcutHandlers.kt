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

package com.davils.kiro.application.addon.shortcut.dispatch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LevelHandler
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalKeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalShortcutLevel
import com.davils.kiro.application.addon.shortcut.key.shortcutText

/**
 * Does what [action] stands for while this call is in the composition: an action of a context in the nearest
 * [ShortcutScope] of that context, an action of the whole application in the window. Of several handlers of an action
 * the one that came last and is enabled runs; without one its keys go on to whatever else wants them.
 *
 * [onTrigger] runs contained in a scope that ends with the composition of this call: a failure is logged and reported,
 * and a second press while it still runs does nothing, though the same action in another window starts. The action is
 * added to the keymap when it is not there yet.
 *
 * Outside of a scope of its context the handler never runs, which the log tells.
 *
 * @param action the action.
 * @param isEnabled whether the action can be started now.
 * @param onTrigger does it.
 * @since 1.0.0
 */
@Composable
public fun ShortcutHandler(action: ShortcutAction, isEnabled: Boolean = true, onTrigger: suspend () -> Unit) {
    val dispatcher = LocalKeyDispatcher.current ?: return
    val level = LocalShortcutLevel.current ?: return
    val scope = rememberCoroutineScope()
    val isActive by rememberUpdatedState(isEnabled)
    val trigger by rememberUpdatedState(onTrigger)
    val handler = remember(action, scope) {
        LevelHandler(action = action, scope = scope, isEnabled = { isActive }, trigger = { trigger })
    }
    DisposableEffect(dispatcher, level, handler) {
        val registration = dispatcher.keymap.register(listOf(action))
        val nearest = level.path.firstOrNull { found -> found.context == action.context }
        val place = level.host.takeIf { action.context == null } ?: nearest
        val observer = dispatcher.keymap.runner.observer
        if (place == null) observer.misplaced(action)
        place?.add(handler)
        onDispose {
            place?.remove(handler)
            registration.close()
        }
    }
}

/**
 * Returns the text of the first binding of [action] as the platform writes it, such as for a tooltip or a menu, and
 * follows it when it changes.
 *
 * @param action the action.
 * @return the text, or null when no key starts the action or there is no [ShortcutHost].
 * @since 1.0.0
 */
@Composable
public fun shortcutTextOf(action: ShortcutAction): String? {
    val keymap = LocalKeymap.current ?: return null
    val revision by keymap.revision.collectAsState()
    return remember(keymap, action, revision) {
        val binding = keymap.bindingsOf(action).firstOrNull()
        binding?.let { found -> shortcutText(found, keymap.platform) }
    }
}
