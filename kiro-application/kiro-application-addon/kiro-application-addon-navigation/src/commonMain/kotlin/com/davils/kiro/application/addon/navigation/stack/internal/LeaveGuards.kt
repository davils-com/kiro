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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveGuard
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal

internal class LeaveGuards(private val environment: RouterEnvironment) {
    suspend fun leave(entries: List<Entry>, reason: LeaveReason): NavigationResult? =
        entries.firstNotNullOfOrNull { entry -> refusalOf(entry = entry, reason = reason) }

    suspend fun cover(page: Entry, target: Target): NavigationResult? {
        val isCovering = target.destination.presentation == Presentation.Page
        if (!isCovering) return null
        return leave(entries = listOf(page), reason = LeaveReason.Cover)
    }

    private suspend fun refusalOf(entry: Entry, reason: LeaveReason): NavigationResult? {
        val sections = entry.state.sections.value
        val nested = sections?.entriesTopDown().orEmpty()
        val refusal = nested.firstNotNullOfOrNull { found -> refusalOf(entry = found, reason = reason) }
        val request = LeaveRequest(entry = entry, reason = reason)
        return refusal ?: guardsOf(request).firstNotNullOfOrNull { guard -> checked(guard = guard, request = request) }
    }

    private suspend fun checked(guard: LeaveGuard, request: LeaveRequest): NavigationResult? {
        val stage = NavigationStage.LeaveGuard
        val result = Patience().wait(environment.timing.timeouts.leave) { guard.check(request) }
        if (result?.isSuccess != true) {
            environment.observer.contained(
                call = ForeignCall.LeaveGuard,
                destination = request.entry.destination,
                cause = result?.exceptionOrNull(),
            )
        }
        return result?.fold(
            onSuccess = { decision ->
                NavigationResult.Blocked(request.entry).takeIf { decision == LeaveDecision.Stay }
            },
            onFailure = { cause -> NavigationResult.Failed(stage = stage, cause = cause) },
        ) ?: NavigationResult.TimedOut(stage).takeIf { result == null }
    }

    private fun guardsOf(request: LeaveRequest): List<LeaveGuard> {
        val entry = request.entry
        if (request.reason == LeaveReason.Cover) return entry.state.coverGuards.value
        val controller = entry.state.controller.value as? LeaveGuard
        return listOfNotNull(controller) + entry.state.leaveGuards.value
    }
}
