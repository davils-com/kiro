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

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke
import com.davils.kiro.application.addon.shortcut.keymap.BindingSource
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding

internal class Candidate(
    val action: ShortcutAction,
    val binding: KeySequence,
    val strokes: List<Stroke>,
    val source: BindingSource,
) {
    val weight: Int
        get() {
            val protection = (PROTECTED - source.ordinal).takeIf { action.isProtected } ?: 0
            return maxOf(a = source.ordinal * STEP, b = protection)
        }

    val isFirm: Boolean get() = action.isProtected || source == BindingSource.Enforced

    fun finding(kind: FindingKind, rival: Candidate? = null): KeymapFinding = KeymapFinding(
        kind = kind,
        action = action.id,
        rival = rival?.run { action.id },
        context = action.context?.id,
        binding = binding,
        source = source,
    )

    override fun toString(): String = "Candidate(${action.id}, $source)"

    private companion object {
        const val STEP: Int = 3

        const val PROTECTED: Int = 5
    }
}
