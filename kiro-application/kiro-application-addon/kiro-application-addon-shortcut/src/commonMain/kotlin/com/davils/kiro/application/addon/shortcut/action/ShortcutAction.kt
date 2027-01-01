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

package com.davils.kiro.application.addon.shortcut.action

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.ViolationCodes
import com.davils.kiro.application.addon.shortcut.action.internal.ActionTraits
import com.davils.kiro.application.addon.shortcut.action.internal.DefaultBindings
import com.davils.kiro.application.addon.shortcut.internal.Names
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * Something the keyboard can start, with a stable id, its default bindings and where it applies. A top-level value made
 * with [shortcutAction]; what it does is said apart from it, by a handler.
 *
 * Two actions are equal when their ids are. Immutable and thread-safe.
 *
 * @property id the id, a dotted name in lower case, under which the configuration changes its bindings.
 * @property title the title the overview shows, which follows the language of the application.
 * @property context where it applies, or null for the whole application.
 * @since 1.0.0
 */
public class ShortcutAction internal constructor(
    public val id: String,
    public val title: Message,
    public val context: ShortcutContext?,
    private val defaults: DefaultBindings,
    private val traits: ActionTraits,
) : Validatable {
    /**
     * The roles a principal needs to start the action; empty for none.
     *
     * @since 1.0.0
     */
    public val roles: Set<String> get() = traits.roles

    /**
     * Whether the action gets its keys before the element with the focus.
     *
     * @since 1.0.0
     */
    public val isPreemptive: Boolean get() = traits.isPreemptive

    /**
     * Whether a key that is held starts the action again and again.
     *
     * @since 1.0.0
     */
    public val isRepeatable: Boolean get() = traits.isRepeatable

    /**
     * Whether the action must always have a binding.
     *
     * @since 1.0.0
     */
    public val isProtected: Boolean get() = traits.isProtected

    /**
     * Whether the action of the whole application also applies while a dialog is open.
     *
     * @since 1.0.0
     */
    public val isAvailableInDialogs: Boolean get() = traits.isAvailableInDialogs

    /**
     * Returns the default bindings on [platform].
     *
     * @param platform the platform.
     * @return the bindings, the first of them the one that is shown; empty when the action has none.
     * @since 1.0.0
     */
    public fun defaultsOn(platform: KeyPlatform = KeyPlatform.current()): List<KeySequence> =
        defaults.of(platform).immutableList()

    override fun ValidationScope.validate() {
        if (!Names.ID.matches(id)) fail(::id, "must be a dotted name in lower case", ViolationCodes.INVALID_ID)
        if (!Names.isTitle(title)) {
            fail(::title, "must hold 1 to ${Limits.MAX_TITLE_LENGTH} characters", ViolationCodes.INVALID_TITLE)
        }
        validateContext()
        with(traits) { validate(isGlobal = context == null) }
        with(defaults) { validate(isGlobal = context == null, isPreemptive = isPreemptive) }
        val isBound = !isProtected || KeyPlatform.entries.all { platform -> defaults.of(platform).isNotEmpty() }
        if (!isBound) fail("must have a default binding when it is protected", ViolationCodes.INVALID_OPTION)
    }

    /**
     * Compares the ids.
     *
     * @param other the other value.
     * @return whether [other] is an action with the same id.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is ShortcutAction && other.id == id

    /**
     * Hashes the id.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = id.hashCode()

    /**
     * Shows the id.
     *
     * @return the action as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShortcutAction($id)"

    internal fun isDescribedLike(other: ShortcutAction): Boolean = description() == other.description()

    private fun description(): List<Any?> = listOf(id, title, context, defaults, traits)

    private fun ValidationScope.validateContext() {
        val found = context ?: return
        if (!Names.ID.matches(found.id)) fail(::context, "must have a dotted name as its id", ViolationCodes.INVALID_ID)
        if (!Names.isTitle(found.title)) {
            fail(::context, "must have a title of 1 to ${Limits.MAX_TITLE_LENGTH}", ViolationCodes.INVALID_TITLE)
        }
    }
}
