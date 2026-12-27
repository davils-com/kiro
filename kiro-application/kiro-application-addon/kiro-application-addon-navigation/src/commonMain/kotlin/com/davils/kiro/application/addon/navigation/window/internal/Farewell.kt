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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal class Farewell(
    private val reason: LeaveReason,
    private val open: () -> List<WindowHandleImpl>,
    private val onQuestion: (WindowHandleImpl) -> Unit,
) {
    private val begun: LinkedHashSet<WindowHandleImpl> = LinkedHashSet()
    private val confirmed: MutableSet<WindowHandleImpl> = mutableSetOf()

    val windows: List<WindowHandleImpl> get() = begun.toList()

    suspend fun refusalOf(windows: List<WindowHandleImpl>): NavigationResult? {
        begun += windows
        var refusal: NavigationResult?
        do {
            val before = confirmed.size
            refusal = joined() ?: asked()
            val isChanged = confirmed.size > before || !begun.containsAll(open())
        } while (refusal == null && isChanged)
        return refusal
    }

    override fun toString(): String = "Farewell(windows=${begun.size}, confirmed=${confirmed.size})"

    private fun joined(): NavigationResult? {
        val fresh = open().filterNot { window -> window in begun }
        val [closing, busy] = fresh.partition { window -> window.beginClosing() }
        begun += closing
        return NavigationResult.Busy.takeIf { busy.isNotEmpty() }
    }

    private suspend fun asked(): NavigationResult? {
        val undecided = begun.filterNot { window -> window in confirmed }
        return undecided.firstNotNullOfOrNull { window -> asked(window) }
    }

    private suspend fun asked(window: WindowHandleImpl): NavigationResult? = coroutineScope {
        val before = window.questions
        val question = launch(start = CoroutineStart.UNDISPATCHED) {
            val confirmation = window.pages.confirmation
            val _ = confirmation.pending.first { request -> request != null }
            onQuestion(window)
        }
        val refusal = window.router.asked(reason)
        question.cancel()
        if (window.questions > before) confirmed += window
        refusal
    }
}
