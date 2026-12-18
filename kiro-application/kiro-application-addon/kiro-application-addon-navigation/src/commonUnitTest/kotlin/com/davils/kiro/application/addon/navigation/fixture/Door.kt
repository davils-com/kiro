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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveGuard
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration

internal class Door(decision: LeaveDecision = LeaveDecision.Leave) : LeaveGuard {
    val decision: MutableStateFlow<LeaveDecision> = MutableStateFlow(decision)
    val requests: MutableStateFlow<List<LeaveRequest>> = MutableStateFlow(emptyList())
    val pause: MutableStateFlow<Duration> = MutableStateFlow(Duration.ZERO)
    val failure: MutableStateFlow<Throwable?> = MutableStateFlow(null)
    val confirmation: MutableStateFlow<LeaveConfirmation?> = MutableStateFlow(null)

    val reasons: List<LeaveReason> get() = requests.value.map { request -> request.reason }

    override suspend fun check(request: LeaveRequest): LeaveDecision {
        requests.update { found -> found + request }
        delay(pause.value)
        failure.value?.let { cause -> throw cause }
        return confirmation.value?.ask(request) ?: decision.value
    }
}
