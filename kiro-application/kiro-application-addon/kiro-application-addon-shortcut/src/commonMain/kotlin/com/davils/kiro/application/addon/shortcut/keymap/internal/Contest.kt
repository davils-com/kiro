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
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke
import com.davils.kiro.application.addon.shortcut.keymap.BindingSource
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding

internal class Contest(private val bound: Map<ShortcutAction, BoundAction>, private val platform: KeyPlatform) {
    private val found: MutableList<KeymapFinding> = mutableListOf()
    private val contestants: List<Candidate> =
        bound.flatMap { [action, binding] -> candidatesOf(action = action, binding = binding) }
    private val application: List<Candidate> =
        settled(contestants.filter { candidate -> candidate.action.context == null })

    val global: RivalIndex = RivalIndex(application)
    val kept: List<Candidate> = application + settledInContexts()
    val findings: List<KeymapFinding> get() = found
    val deprived: Set<ShortcutAction> = deprivedActions()

    override fun toString(): String = "Contest(kept=${kept.size}, deprived=${deprived.size})"

    private fun candidatesOf(action: ShortcutAction, binding: BoundAction): List<Candidate> =
        binding.bindings.map { sequence ->
            Candidate(
                action = action,
                binding = sequence,
                strokes = Stroke.of(sequence = sequence, platform = platform),
                source = binding.source,
            )
        }

    private fun settledInContexts(): List<Candidate> {
        val local = contestants.filter { candidate -> candidate.action.context != null }
        val groups = local.filterNot(::isYielding).groupBy { candidate -> candidate.action.context }
        return groups.values.flatMap { candidates -> settled(candidates) }
    }

    private fun isYielding(candidate: Candidate): Boolean {
        val rival = global.strongestAgainst(candidate)
        val isBeaten = rival != null && rival.isFirm && rival.weight > candidate.weight
        if (isBeaten) found += candidate.finding(kind = FindingKind.Overridden, rival = rival)
        return isBeaten
    }

    private fun settled(candidates: List<Candidate>): List<Candidate> {
        val index = RivalIndex(candidates)
        return candidates.filter { candidate ->
            val rival = index.strongestAgainst(candidate)
            val isBeaten = rival != null && rival.weight >= candidate.weight
            val kind = FindingKind.Ambiguous.takeIf { rival?.weight == candidate.weight } ?: FindingKind.Overridden
            if (isBeaten) found += candidate.finding(kind = kind, rival = rival)
            !isBeaten
        }
    }

    private fun deprivedActions(): Set<ShortcutAction> {
        val bearing = kept.mapTo(HashSet()) { candidate -> candidate.action }
        val changed = bound.filterValues { binding -> binding.source != BindingSource.Default }
        return changed.keys.filterTo(LinkedHashSet()) { action -> action.isProtected && action !in bearing }
    }
}
