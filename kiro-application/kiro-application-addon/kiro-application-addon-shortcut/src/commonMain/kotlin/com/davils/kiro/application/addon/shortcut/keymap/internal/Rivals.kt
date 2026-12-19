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

internal class Rivals {
    private var first: Candidate? = null
    private var second: Candidate? = null

    fun add(candidate: Candidate) {
        val leader = first
        val isLeading = leader == null || candidate.weight > leader.weight
        val isSame = leader?.action == candidate.action
        if (isLeading) {
            if (!isSame) second = leader
            first = candidate
            return
        }
        val runnerUp = second
        val isRunnerUp = !isSame && (runnerUp == null || candidate.weight > runnerUp.weight)
        if (isRunnerUp) second = candidate
    }

    fun of(candidate: Candidate): Candidate? = first?.takeIf { found -> found.action != candidate.action } ?: second

    override fun toString(): String = "Rivals(${listOfNotNull(first, second).size})"
}
