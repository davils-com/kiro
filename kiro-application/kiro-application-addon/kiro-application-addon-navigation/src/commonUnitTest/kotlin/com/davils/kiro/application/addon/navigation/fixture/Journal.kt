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

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.addon.navigation.stack.internal.NavigationObserver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class Journal : NavigationObserver {
    val settled: MutableStateFlow<List<NavigationResult>> = MutableStateFlow(emptyList())
    val closed: MutableStateFlow<List<Pair<Entry, LeaveReason>>> = MutableStateFlow(emptyList())
    val failures: MutableStateFlow<List<Throwable?>> = MutableStateFlow(emptyList())
    val revoked: MutableStateFlow<List<Entry>> = MutableStateFlow(emptyList())
    val entered: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val left: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val contained: MutableStateFlow<List<Pair<ForeignCall, Throwable?>>> = MutableStateFlow(emptyList())
    val broken: MutableStateFlow<List<Throwable>> = MutableStateFlow(emptyList())

    override fun contained(call: ForeignCall, destination: Destination<*, *>?, cause: Throwable?) {
        contained.update { found -> found + (call to cause) }
    }

    override fun conditionEntered(destination: Destination<*, *>) {
        entered.update { found -> found + destination.id }
    }

    override fun conditionLeft(destination: Destination<*, *>) {
        left.update { found -> found + destination.id }
    }

    override fun conditionFailed(cause: Throwable) {
        broken.update { found -> found + cause }
    }

    override fun revoked(entries: List<Entry>) {
        revoked.update { found -> found + entries }
    }

    override fun settled(request: NavigationRequest, result: NavigationResult) {
        settled.update { found -> found + result }
    }

    override fun closed(entry: Entry, reason: LeaveReason) {
        closed.update { found -> found + (entry to reason) }
    }

    override fun closeFailed(entry: Entry, cause: Throwable?) {
        failures.update { found -> found + cause }
    }
}
