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

package com.davils.kiro.application.addon.shortcut

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction

/**
 * An action of the whole application together with what it does, made with [shortcutHandling] for
 * [ShortcutHandlings].
 *
 * @property action the action.
 * @param onTrigger does it.
 * @since 1.0.0
 */
public class ShortcutHandling internal constructor(
    public val action: ShortcutAction,
    internal val onTrigger: suspend () -> Unit,
) {
    /**
     * Shows the id of the action.
     *
     * @return the handling as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShortcutHandling(${action.id})"
}

/**
 * Says what an action of the whole application does, for an addon that contributes it.
 *
 * @param action the action, without a context.
 * @param onTrigger does it, contained in the scope of the addon [Shortcuts].
 * @return the handling.
 * @throws IllegalArgumentException if the action belongs to a context, whose handler is a `ShortcutHandler`.
 * @since 1.0.0
 */
public fun shortcutHandling(action: ShortcutAction, onTrigger: suspend () -> Unit): ShortcutHandling {
    require(action.context == null) { "The action ${action.id} belongs to a context" }
    return ShortcutHandling(action = action, onTrigger = onTrigger)
}
