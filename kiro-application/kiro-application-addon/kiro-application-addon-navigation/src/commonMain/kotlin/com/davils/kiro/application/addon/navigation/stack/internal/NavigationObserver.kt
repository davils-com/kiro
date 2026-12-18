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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import kotlin.time.Duration

internal interface NavigationObserver {
    fun settled(request: NavigationRequest, result: NavigationResult)

    fun closed(entry: Entry, reason: LeaveReason)

    fun closeFailed(entry: Entry, cause: Throwable?)

    fun revoked(entries: List<Entry>)

    fun contained(call: ForeignCall, destination: Destination<*, *>?, cause: Throwable?) = Unit

    fun withdrawn(entries: List<Entry>) = Unit

    fun guarded(destination: Destination<*, *>, elapsed: Duration) = Unit

    fun conditionEntered(destination: Destination<*, *>) = Unit

    fun conditionLeft(destination: Destination<*, *>) = Unit

    fun conditionFailed(cause: Throwable) = Unit

    companion object {
        val NONE: NavigationObserver = object : NavigationObserver {
            override fun settled(request: NavigationRequest, result: NavigationResult) = Unit

            override fun closed(entry: Entry, reason: LeaveReason) = Unit

            override fun closeFailed(entry: Entry, cause: Throwable?) = Unit

            override fun revoked(entries: List<Entry>) = Unit
        }
    }
}
