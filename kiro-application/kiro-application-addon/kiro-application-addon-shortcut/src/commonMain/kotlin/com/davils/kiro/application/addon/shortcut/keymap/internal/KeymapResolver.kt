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
import com.davils.kiro.application.addon.shortcut.internal.Names
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides

internal class KeymapResolver(private val platform: KeyPlatform) {
    fun resolve(actions: List<ShortcutAction>, overrides: ShortcutOverrides): ResolvedKeymap {
        val distinct = actions.distinctBy { action -> action.id }
        val known = distinct.take(Limits.MAX_ACTIONS)
        val findings = mutableListOf<KeymapFinding>()
        val beyond = distinct.getOrNull(Limits.MAX_ACTIONS)
        beyond?.let { action -> findings += KeymapFinding(kind = FindingKind.TooMany, action = action.id) }
        findings += repeatedIn(actions)
        findings += unknownIn(known, overrides)
        val reader = BindingReader(platform = platform, overrides = overrides)
        val bound = known.associateWith { action -> reader.read(action = action, findings = findings) }
        val candidates = bound.flatMap { [action, binding] -> candidatesOf(action = action, binding = binding) }
        val groups = candidates.groupBy { candidate -> candidate.action.context }
        val kept = groups.flatMap { [_, found] -> settled(candidates = found, findings = findings) }
        val global = RivalIndex(kept.filter { candidate -> candidate.action.context == null })
        kept.forEach { candidate -> findings += remarksOn(candidate = candidate, global = global) }
        return ResolvedKeymap(
            actions = known,
            candidates = kept,
            sources = bound.entries.associate { [action, binding] -> action.id to binding.source },
            findings = findings.distinct(),
            sequenceTimeout = overrides.sequenceTimeout,
        )
    }

    private fun repeatedIn(actions: List<ShortcutAction>): List<KeymapFinding> {
        val counts = actions.groupingBy { action -> action.id }.eachCount()
        val repeated = counts.filterValues { count -> count > 1 }
        return repeated.keys.map { id -> KeymapFinding(kind = FindingKind.DuplicateAction, action = id) }
    }

    private fun unknownIn(actions: List<ShortcutAction>, overrides: ShortcutOverrides): List<KeymapFinding> {
        val ids = actions.mapTo(HashSet()) { action -> action.id }
        val unknown = overrides.bindings.keys.filterNot { id -> id in ids }
        return unknown.map { id ->
            KeymapFinding(
                kind = FindingKind.UnknownAction,
                action = id.takeIf { name -> Names.ID.matches(name) },
                source = overrides.sourceOf(id),
            )
        }
    }

    private fun candidatesOf(action: ShortcutAction, binding: BoundAction): List<Candidate> =
        binding.bindings.map { sequence ->
            Candidate(
                action = action,
                binding = sequence,
                strokes = Stroke.of(sequence = sequence, platform = platform),
                source = binding.source,
            )
        }

    private fun settled(candidates: List<Candidate>, findings: MutableList<KeymapFinding>): List<Candidate> {
        val index = RivalIndex(candidates)
        return candidates.filter { candidate ->
            val rival = index.strongestAgainst(candidate)
            val isBeaten = rival != null && rival.weight >= candidate.weight
            val kind = FindingKind.Ambiguous.takeIf { rival?.weight == candidate.weight } ?: FindingKind.Overridden
            if (isBeaten) findings += candidate.finding(kind = kind, rival = rival)
            !isBeaten
        }
    }

    private fun remarksOn(candidate: Candidate, global: RivalIndex): List<KeymapFinding> {
        val shadowed = global.strongestAgainst(candidate).takeIf { candidate.action.context != null }
        val strokes = candidate.strokes
        val remarks = listOf(
            FindingKind.Reserved to strokes.any { stroke -> ReservedStrokes.isReserved(stroke, platform) },
            FindingKind.Unavailable to strokes.any { stroke -> ReservedStrokes.isUnavailable(stroke, platform) },
            FindingKind.TypesCharacter to strokes.any { stroke -> stroke.mayType(platform) },
        )
        val found = remarks.filter { [_, isFound] -> isFound }.map { [kind, _] -> candidate.finding(kind) }
        return found + listOfNotNull(shadowed?.let { rival -> candidate.finding(FindingKind.Shadowed, rival) })
    }
}
