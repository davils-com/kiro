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

package com.davils.kiro.application.addon.shortcut.action.internal

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke

internal enum class BindingProblem(val reason: String) {
    Length("must press 1 to ${Limits.MAX_STROKES} shortcuts in a row"),
    UnknownKey("must use known keys"),
    Traversal("must leave the Tab key to the focus"),
    Typing("must have a modifier or a function key, because the key types text in the whole application"),
    Preemptive("must be one shortcut that types nothing to go before the focused element"),
    ;

    companion object {
        fun of(sequence: KeySequence, isGlobal: Boolean, isPreemptive: Boolean): BindingProblem? {
            val shortcuts = sequence.shortcuts
            val strokes = Stroke.of(sequence = sequence, platform = KeyPlatform.Desktop)
            val first = strokes.firstOrNull()
            val problems = listOf(
                Length to (shortcuts.size !in 1..Limits.MAX_STROKES),
                UnknownKey to shortcuts.any { shortcut -> !shortcut.isValid },
                Traversal to strokes.any { stroke -> stroke.isTraversal },
                Typing to (isGlobal && first?.isTyping == true),
                Preemptive to (isPreemptive && !mayGoFirst(shortcuts)),
            )
            return problems.firstOrNull { [_, isBroken] -> isBroken }?.first
        }

        private fun mayGoFirst(shortcuts: List<Shortcut>): Boolean {
            val single = shortcuts.singleOrNull() ?: return false
            return KeyPlatform.entries.none { platform ->
                val stroke = Stroke.of(shortcut = single, platform = platform)
                stroke.isBare || stroke.mayType(platform)
            }
        }
    }
}
