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

package com.davils.kiro.application.addon.shortcut.action

import com.davils.kiro.application.addon.shortcut.action.internal.ActionTraits
import com.davils.kiro.application.addon.shortcut.action.internal.DefaultBindings
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes the default bindings and the options of a [ShortcutAction].
 *
 * Every binding is written for all platforms, because `KeyModifier.Primary` already is Command on Apple platforms and
 * Control elsewhere. Only where a platform has a habit of its own, [apple] and [browser] replace them there.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ShortcutActionBuilder internal constructor(
    private val id: String,
    private val title: Message,
    private val context: ShortcutContext?,
) : ValidatingBuilder<ShortcutAction>() {
    private val common: MutableList<KeySequence> = mutableListOf()
    private var onApple: List<KeySequence>? = null
    private var onBrowser: List<KeySequence>? = null
    private val required: MutableSet<String> = mutableSetOf()

    override val subject: String get() = "shortcut action"

    /**
     * Whether the action gets its keys before the element with the focus, such as an emergency stop; `false` by
     * default, so that a text field keeps its keys. Only for an action of the whole application, with bindings that
     * have a modifier or a function key. It starts also while a sequence has begun, which it ends.
     *
     * A web page that has the keyboard gives these keys up as well, on macOS, Linux and Windows. Only the frame of a
     * page in a browser takes every key, so that no action starts there until the focus leaves it. Where an action must
     * always be reachable, such as an emergency stop, give it a button beside the page as well.
     *
     * @since 1.0.0
     */
    public var isPreemptive: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether a key that is held starts the action again and again, such as zooming; `false` by default.
     *
     * @since 1.0.0
     */
    public var isRepeatable: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the action must always have a binding: it can be bound to other keys but never to none, and another
     * action never takes its keys away, not even one of a context inside that context; only a policy does. Of two
     * protected actions the one whose keys are its defaults keeps them. `false` by default.
     *
     * @since 1.0.0
     */
    public var isProtected: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Whether the action of the whole application also applies while a dialog is open; `false` by default.
     *
     * @since 1.0.0
     */
    public var isAvailableInDialogs: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Adds a default binding of one shortcut. The first binding is the one menus show.
     *
     * @param shortcut the shortcut.
     * @since 1.0.0
     */
    public fun binding(shortcut: Shortcut) {
        binding(KeySequence(listOf(shortcut)))
    }

    /**
     * Adds a default binding of shortcuts pressed one after the other.
     *
     * @param sequence the sequence.
     * @since 1.0.0
     */
    public fun binding(sequence: KeySequence) {
        checkOpen()
        common += sequence
    }

    /**
     * Replaces the default bindings on Apple platforms; without one the action has none there.
     *
     * @param shortcuts the shortcuts.
     * @since 1.0.0
     */
    public fun apple(vararg shortcuts: Shortcut) {
        checkOpen()
        onApple = shortcuts.map { shortcut -> KeySequence(listOf(shortcut)) }
    }

    /**
     * Replaces the default bindings in a browser, which keeps some keys for itself; without one the action has none
     * there. It wins over [apple].
     *
     * @param shortcuts the shortcuts.
     * @since 1.0.0
     */
    public fun browser(vararg shortcuts: Shortcut) {
        checkOpen()
        onBrowser = shortcuts.map { shortcut -> KeySequence(listOf(shortcut)) }
    }

    /**
     * Requires [roles] of the principal of the addon. Without a principal the action is refused.
     *
     * @param roles the roles, all of which are needed.
     * @since 1.0.0
     */
    public fun roles(vararg roles: String) {
        checkOpen()
        required += roles
    }

    override fun assemble(): ShortcutAction = ShortcutAction(
        id = id,
        title = title,
        context = context,
        defaults = DefaultBindings(common = common.toList(), apple = onApple, browser = onBrowser),
        traits = ActionTraits(
            roles = required.toSet(),
            isPreemptive = isPreemptive,
            isRepeatable = isRepeatable,
            isProtected = isProtected,
            isAvailableInDialogs = isAvailableInDialogs,
        ),
    )
}
