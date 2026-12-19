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
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Describes the actions of an application for the addon [Shortcuts].
 *
 * Two actions with the same keys in the same context refuse the start, on whichever platform they collide: the
 * description is checked for macOS, for Windows and Linux and for the browsers at once, also in a test.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ShortcutsBuilder internal constructor() : ValidatingBuilder<ShortcutsConfiguration>() {
    private val actions: MutableList<ShortcutAction> = mutableListOf()
    private val handlings: MutableList<ShortcutHandling> = mutableListOf()
    private val misplaced: MutableList<ShortcutAction> = mutableListOf()
    private var principal: StateFlow<Principal?> = MutableStateFlow(null)

    override val subject: String get() = "shortcuts"

    /**
     * Adds actions, those of the whole application as well as those of contexts.
     *
     * @param actions the actions.
     * @since 1.0.0
     */
    public fun actions(vararg actions: ShortcutAction) {
        checkOpen()
        this.actions += actions
    }

    /**
     * Adds an action of the whole application together with what it does, whatever window has the focus. A
     * `ShortcutHandler` in a window goes before it.
     *
     * @param action the action, without a context; it need not be given to [actions] as well.
     * @param onTrigger does it, contained in the scope of the addon.
     * @since 1.0.0
     */
    public fun handle(action: ShortcutAction, onTrigger: suspend () -> Unit) {
        checkOpen()
        if (action.context != null) {
            misplaced += action
            return
        }
        handlings += ShortcutHandling(action = action, onTrigger = onTrigger)
    }

    /**
     * Sets the principal whose roles decide about actions that require some; without one such an action is refused.
     *
     * @param principal the principal, usually the one of the navigation.
     * @since 1.0.0
     */
    public fun principal(principal: StateFlow<Principal?>) {
        checkOpen()
        this.principal = principal
    }

    override fun assemble(): ShortcutsConfiguration {
        val handled = handlings.map { handling -> handling.action }
        val missing = handled.filterNot { action -> actions.any { known -> known === action } }
        return ShortcutsConfiguration(
            actions = actions + missing.distinct(),
            handlings = handlings.toList(),
            misplaced = misplaced.toList(),
            principal = principal,
        )
    }
}
