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

package com.davils.kiro.application.addon.shortcut.keymap.internal

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.internal.BindingProblem
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.keymap.BindingSource
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides

internal class BindingReader(private val platform: KeyPlatform, private val overrides: ShortcutOverrides) {
    fun read(action: ShortcutAction, findings: MutableList<KeymapFinding>): BoundAction {
        val defaults = BoundAction(bindings = action.defaultsOn(platform), source = BindingSource.Default)
        val texts = overrides.bindings[action.id] ?: return defaults
        val read = texts.take(Limits.MAX_BINDINGS).map { text -> usableOf(text = text, action = action) }
        val usable = read.filterNotNull().distinct()
        val source = overrides.sourceOf(action.id)
        val isLost = usable.isEmpty() && (action.isProtected || texts.isNotEmpty())
        val remarks = mapOf(
            FindingKind.Invalid to (texts.size > Limits.MAX_BINDINGS || read.any { binding -> binding == null }),
            FindingKind.Protected to (isLost && action.isProtected),
        )
        remarks.filterValues { isFound -> isFound }.keys.forEach { kind ->
            findings += KeymapFinding(kind = kind, action = action.id, context = action.context?.id, source = source)
        }
        return defaults.takeIf { isLost } ?: BoundAction(bindings = usable, source = source)
    }

    private fun usableOf(text: String, action: ShortcutAction): KeySequence? {
        val binding = KeySequence.parse(text) ?: return null
        val isGlobal = action.context == null
        val problem = BindingProblem.of(sequence = binding, isGlobal = isGlobal, isPreemptive = action.isPreemptive)
        return binding.takeIf { problem == null }
    }
}

internal fun ShortcutOverrides.sourceOf(action: String): BindingSource =
    BindingSource.Enforced.takeIf { action in enforced } ?: BindingSource.Changed
