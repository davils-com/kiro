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
import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding
import kotlin.time.Duration

internal class ResolvedKeymap(
    val actions: List<ShortcutAction>,
    candidates: List<Candidate>,
    val sources: Map<String, BindingSource>,
    val findings: List<KeymapFinding>,
    val sequenceTimeout: Duration,
) {
    private val shown: Map<String, List<KeySequence>> =
        candidates.groupBy({ candidate -> candidate.action.id }, { candidate -> candidate.binding })
    private val tables: Map<String?, KeyTable> = tablesOf(candidates)

    fun bindingsOf(action: String): List<KeySequence> = shown[action].orEmpty()

    fun matchOf(context: String?, strokes: List<Stroke>): KeyMatch = tables[context]?.matchOf(strokes) ?: KeyMatch.None

    override fun toString(): String = "ResolvedKeymap(actions=${actions.size}, findings=${findings.size})"

    private companion object {
        fun tablesOf(candidates: List<Candidate>): Map<String?, KeyTable> {
            val groups = candidates.groupBy { candidate -> candidate.action.context?.id }
            return groups.mapValues { [_, found] -> KeyTable(found) }
        }
    }
}
