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
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke

internal class KeyTable(candidates: List<Candidate>) {
    private val complete: Map<List<Stroke>, ShortcutAction> =
        candidates.associate { candidate -> candidate.strokes to candidate.action }
    private val begun: Map<List<Stroke>, List<ShortcutAction>> = buildMap<List<Stroke>, MutableList<ShortcutAction>> {
        candidates.forEach { candidate ->
            val strokes = candidate.strokes
            for (length in 1 until strokes.size) {
                getOrPut(strokes.take(length)) { mutableListOf() } += candidate.action
            }
        }
    }

    fun matchOf(strokes: List<Stroke>): KeyMatch {
        val found = complete[strokes]?.let { action -> KeyMatch.Found(action) }
        val started = begun[strokes]?.let { actions -> KeyMatch.Begun(actions) }
        return found ?: started ?: KeyMatch.None
    }

    override fun toString(): String = "KeyTable(bindings=${complete.size})"
}
