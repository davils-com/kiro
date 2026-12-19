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

import com.davils.kiro.application.addon.shortcut.key.internal.Stroke

internal class RivalIndex(candidates: List<Candidate>) {
    private val exact: Map<List<Stroke>, Rivals>
    private val longer: Map<List<Stroke>, Rivals>

    init {
        val same = mutableMapOf<List<Stroke>, Rivals>()
        val continued = mutableMapOf<List<Stroke>, Rivals>()
        candidates.forEach { candidate ->
            same.getOrPut(candidate.strokes) { Rivals() }.add(candidate)
            beginningsOf(candidate.strokes).forEach { beginning ->
                continued.getOrPut(beginning) { Rivals() }.add(candidate)
            }
        }
        exact = same
        longer = continued
    }

    fun strongestAgainst(candidate: Candidate): Candidate? {
        val shorter = beginningsOf(candidate.strokes).map { beginning -> exact[beginning] }
        val rivals = shorter + exact[candidate.strokes] + longer[candidate.strokes]
        val found = rivals.mapNotNull { rival -> rival?.of(candidate) }
        return found.maxByOrNull { rival -> rival.weight }
    }

    override fun toString(): String = "RivalIndex(bindings=${exact.size})"

    private fun beginningsOf(strokes: List<Stroke>): List<List<Stroke>> =
        (1 until strokes.size).map { length -> strokes.take(length) }
}
