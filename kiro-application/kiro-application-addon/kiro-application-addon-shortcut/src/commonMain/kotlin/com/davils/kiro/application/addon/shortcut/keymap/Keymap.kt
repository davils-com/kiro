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

package com.davils.kiro.application.addon.shortcut.keymap

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import kotlinx.coroutines.flow.StateFlow

/**
 * The actions of an application and the keys that start them now, the instance of the addon
 * [com.davils.kiro.application.addon.shortcut.Shortcuts] or a keymap of its own made with `keymap`.
 *
 * It holds everything a settings page needs and draws nothing: [actions] with [bindingsOf] and [sourceOf] for the list,
 * [findings] for the conflicts, [check] for a conflict before it happens, and [rebind] and `reset` for the change.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public sealed interface Keymap {
    /**
     * The platform whose keys the keymap uses.
     *
     * @since 1.0.0
     */
    public val platform: KeyPlatform

    /**
     * The actions, without a second one of the same id.
     *
     * @since 1.0.0
     */
    public val actions: StateFlow<List<ShortcutAction>>

    /**
     * The conflicts and remarks of the keymap as it is now; a new one is also logged and published.
     *
     * @since 1.0.0
     */
    public val findings: StateFlow<List<KeymapFinding>>

    /**
     * Counts the changes of the bindings, so that what shows them can follow.
     *
     * @since 1.0.0
     */
    public val revision: StateFlow<Long>

    /**
     * Whether every shortcut rests, because a settings page records keys. A menu of the operating system, which carries
     * its keys out itself, leaves them away meanwhile.
     *
     * @since 1.0.0
     */
    public val paused: StateFlow<Boolean>

    /**
     * Returns the bindings that start [action] now, without those that lost a conflict.
     *
     * @param action the action.
     * @return the bindings, the first of them the one to show; empty when no key starts the action.
     * @since 1.0.0
     */
    public fun bindingsOf(action: ShortcutAction): List<KeySequence>

    /**
     * Returns where the bindings of [action] come from.
     *
     * @param action the action.
     * @return the source.
     * @since 1.0.0
     */
    public fun sourceOf(action: ShortcutAction): BindingSource

    /**
     * Returns what would be found if [action] had [bindings], without changing anything: every finding that is not
     * there now and is more than an information.
     *
     * @param action the action.
     * @param bindings the bindings to try.
     * @return the new findings; empty when nothing speaks against it.
     * @since 1.0.0
     */
    public fun check(action: ShortcutAction, bindings: List<KeySequence>): List<KeymapFinding>

    /**
     * Binds [action] to [bindings] and keeps them in the store.
     *
     * @param action the action.
     * @param bindings the bindings; empty takes the action off the keyboard.
     * @param isForced whether the change is made although [check] finds something. A protected action and a policy win
     *   even then, and a protected action that would take the keys of another one is refused.
     * @return how it ended.
     * @since 1.0.0
     */
    public suspend fun rebind(
        action: ShortcutAction,
        bindings: List<KeySequence>,
        isForced: Boolean = false,
    ): RebindResult

    /**
     * Adds [actions] for as long as the registration is open, such as those of a menu that is shown. The same action
     * may be registered several times.
     *
     * @param actions the actions.
     * @return the registration.
     * @since 1.0.0
     */
    public fun register(actions: List<ShortcutAction>): KeymapRegistration
}
