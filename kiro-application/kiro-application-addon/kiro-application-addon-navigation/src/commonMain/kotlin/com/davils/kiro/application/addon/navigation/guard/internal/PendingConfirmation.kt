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

package com.davils.kiro.application.addon.navigation.guard.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.stack.Entry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class PendingConfirmation(
    private val source: TimeSource = TimeSource.Monotonic,
    private val rest: Duration = Duration.ZERO,
    private val isHidden: (Entry) -> Boolean = { false },
) : LeaveConfirmation {
    private val left: MutableStateFlow<TimeMark?> = MutableStateFlow(null)
    private val asking: Mutex = Mutex()
    private val answer: MutableStateFlow<CompletableDeferred<LeaveDecision>?> = MutableStateFlow(null)
    private val requests: MutableStateFlow<LeaveRequest?> = MutableStateFlow(null)

    private val count: MutableStateFlow<Int> = MutableStateFlow(0)

    val questions: Int get() = count.value

    override val pending: StateFlow<LeaveRequest?> = requests.asStateFlow()

    override suspend fun ask(request: LeaveRequest): LeaveDecision {
        if (isHidden(request.entry)) return LeaveDecision.Stay
        return asking.withLock { answered(request) }
    }

    private suspend fun answered(request: LeaveRequest): LeaveDecision {
        val decision = CompletableDeferred<LeaveDecision>()
        answer.value = decision
        requests.value = request
        count.update { questions -> questions + 1 }
        try {
            return decision.await()
        } finally {
            requests.value = null
            answer.value = null
        }
    }

    override fun confirm() {
        val isRepeated = left.value?.let { mark -> mark.elapsedNow() < rest } == true
        val isAnswered = !isRepeated && answer.value?.complete(LeaveDecision.Leave) == true
        if (isAnswered) left.value = source.markNow()
    }

    override fun cancel() {
        answer.value?.complete(LeaveDecision.Stay)
    }
}
