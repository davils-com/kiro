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
import androidx.compose.runtime.remember
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.internal.KeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalKeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalShortcutLevel
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ShortcutLevel

/**
 * Runs the actions of a window without their keys, such as from a command palette.
 *
 * It acts for the place that had the focus when it was created, so an action of a [ShortcutScope] still reaches the
 * element the user worked in while a dialog on top of it lists the actions.
 *
 * Not thread-safe; it is used on the thread that draws.
 *
 * @since 1.0.0
 */
public class ShortcutRunner internal constructor(
    private val dispatcher: KeyDispatcher,
    private val level: ShortcutLevel,
) {
    /**
     * The actions that can be started from that place now, those of the innermost scope first, also the ones without
     * a key.
     *
     * @since 1.0.0
     */
    public val actions: List<ShortcutAction> get() = level.layerPath.flatMap(dispatcher::startableAt)

    /**
     * Starts [action] as its keys would, contained in the scope of its handler and only for a principal with its
     * roles.
     *
     * @param action the action.
     * @return whether something handles it there.
     * @since 1.0.0
     */
    public fun run(action: ShortcutAction): Boolean {
        val nearest = level.layerPath.firstOrNull { found -> found.context == action.context }
        val place = level.host.takeIf { action.context == null } ?: nearest
        return place?.let { found -> dispatcher.start(action = action, level = found, event = null) } == true
    }

    /**
     * Returns the number of actions, for the log.
     *
     * @return the runner as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShortcutRunner(actions=${actions.size})"
}

/**
 * Creates and remembers what runs the actions of this window for the place that has the focus right now. Call it where
 * the list of the actions appears, before that list takes the focus.
 *
 * @return the runner, or `null` outside of a [ShortcutHost].
 * @since 1.0.0
 */
@Composable
public fun rememberShortcutRunner(): ShortcutRunner? {
    val dispatcher = LocalKeyDispatcher.current
    val host = LocalShortcutLevel.current?.host
    if (dispatcher == null || host == null) return null
    return remember(dispatcher, host) { ShortcutRunner(dispatcher = dispatcher, level = host.focused()) }
}
