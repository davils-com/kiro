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

package com.davils.kiro.application.addon.shortcut

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides
import com.davils.kiro.application.addon.shortcut.keymap.internal.KeymapResolver
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.duplicatesBy
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.principal.Principal
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlinx.coroutines.flow.StateFlow

/**
 * The validated description of the addon [Shortcuts], as [ShortcutsBuilder] describes it.
 *
 * Immutable and thread-safe.
 *
 * @param actions the actions.
 * @param handlings the actions the description handles.
 * @param misplaced the actions of a context that the description was to handle.
 * @property principal the principal whose roles the actions ask for.
 * @since 1.0.0
 */
public class ShortcutsConfiguration internal constructor(
    actions: List<ShortcutAction>,
    internal val handlings: List<ShortcutHandling>,
    private val misplaced: List<ShortcutAction>,
    public val principal: StateFlow<Principal?>,
) : Validatable {
    /**
     * The actions.
     *
     * @since 1.0.0
     */
    public val actions: List<ShortcutAction> = actions.immutableList()

    override fun ValidationScope.validate() {
        if (actions.size > Limits.MAX_ACTIONS) {
            fail(::actions, "must hold at most ${Limits.MAX_ACTIONS}", ViolationCodes.TOO_MANY)
            return
        }
        val repeated = actions.duplicatesBy { action -> action.id }
        if (repeated.isNotEmpty()) fail(::actions, "must describe every id once", ViolationCodes.DUPLICATE_ACTION)
        val handled = handlings.duplicatesBy { handling -> handling.action.id }
        val areHandled = misplaced.isEmpty() && handled.isEmpty()
        if (!areHandled) {
            fail("must handle an action of the whole application once", ViolationCodes.INVALID_HANDLER)
        }
        KeyPlatform.entries.forEach { platform -> validateOn(platform) }
    }

    /**
     * Shows the counts.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShortcutsConfiguration(actions=${actions.size}, handlings=${handlings.size})"

    private fun ValidationScope.validateOn(platform: KeyPlatform) {
        val resolved = KeymapResolver(platform).resolve(actions = actions, overrides = ShortcutOverrides())
        val ambiguous = resolved.findings.filter { finding ->
            finding.kind == FindingKind.Ambiguous || finding.kind == FindingKind.Overridden
        }
        ambiguous.forEach { finding ->
            val names = listOfNotNull(finding.action, finding.rival).joinToString(separator = " and ")
            val binding = finding.binding?.text.orEmpty()
            fail("must not bind $names to $binding on $platform", ViolationCodes.CONFLICT)
        }
    }
}
