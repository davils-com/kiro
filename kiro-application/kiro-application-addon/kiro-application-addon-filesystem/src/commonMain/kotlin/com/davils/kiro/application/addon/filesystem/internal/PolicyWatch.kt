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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class PolicyWatch(
    private val shared: SharedStorage,
    private val tolerance: ChangeablePolicy,
    private val log: FileSystemLog,
    private val interval: Duration = INTERVAL,
) {
    private val last: MutableStateFlow<PolicyState> = MutableStateFlow(PolicyState.Sound)

    val isTrusted: Boolean
        get() = when (last.value) {
            PolicyState.Sound -> true
            PolicyState.Changeable -> tolerance == ChangeablePolicy.Warn
            PolicyState.Unchecked -> false
        }

    suspend fun run() {
        while (shared !== NoSharedStorage) {
            delay(interval)
            inspect()
        }
    }

    suspend fun inspect() {
        val inspected = attempted { shared.inspect(tolerance) }
        val state = inspected.getOrDefault(PolicyState.Unchecked)
        val before = last.getAndUpdate { state }
        if (state != before) tell(state)
    }

    fun verify() {
        check(last.value != PolicyState.Unchecked) { "The policy of an administrator could not be checked" }
        check(isTrusted) { "The user of the application can change the directory of the policy" }
    }

    private fun tell(state: PolicyState) {
        when (state) {
            PolicyState.Sound -> log.trustedPolicy()
            PolicyState.Changeable -> log.changeablePolicy()
            PolicyState.Unchecked -> log.uncheckedPolicy()
        }
    }

    private companion object {
        val INTERVAL: Duration = 30.seconds
    }
}
