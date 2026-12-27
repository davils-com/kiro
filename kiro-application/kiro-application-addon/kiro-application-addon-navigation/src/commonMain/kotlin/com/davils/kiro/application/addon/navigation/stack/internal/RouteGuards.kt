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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome

internal class RouteGuards(private val environment: RouterEnvironment) {
    suspend fun admit(wish: Wish, kind: NavigationKind, from: Entry?): Outcome<Admitted, NavigationResult> {
        val attempt = Attempt(target = wish.target, kind = kind, from = from, hops = 0, origin = null)
        return when (val outcome = admitted(attempt)) {
            is Outcome.Failure -> outcome
            is Outcome.Success -> Outcome.Success(startedOf(admitted = outcome.value, wish = wish, kind = kind))
        }
    }

    suspend fun admitAll(
        wishes: List<Wish>,
        from: Entry?,
        kind: NavigationKind,
    ): Outcome<List<Admitted>, NavigationResult> {
        val admitted = ArrayList<Admitted>(wishes.size)
        wishes.forEach { wish ->
            when (val outcome = admit(wish = wish, kind = kind, from = from)) {
                is Outcome.Failure -> return outcome
                is Outcome.Success -> admitted += outcome.value
            }
        }
        return Outcome.Success(admitted)
    }

    suspend fun admitPrefix(
        wishes: List<Wish>,
        from: Entry?,
        kind: NavigationKind,
    ): Outcome<List<Admitted>, NavigationResult> {
        val admitted = ArrayList<Admitted>(wishes.size)
        wishes.forEach { wish ->
            when (val outcome = admit(wish = wish, kind = kind, from = from)) {
                is Outcome.Failure -> return outcome.takeIf { admitted.isEmpty() } ?: Outcome.Success(admitted)
                is Outcome.Success -> admitted += outcome.value
            }
        }
        return Outcome.Success(admitted)
    }

    private suspend fun startedOf(admitted: Admitted, wish: Wish, kind: NavigationKind): Admitted {
        val target = admitted.target
        val starts = target.destination.sections.map { section ->
            startOf(wish = Wish(target = section.target, isExempt = wish.isExempt), kind = kind)
        }
        return Admitted(
            target = target,
            redirectedFrom = admitted.redirectedFrom,
            isExempt = wish.isExempt,
            starts = starts,
        )
    }

    private suspend fun startOf(wish: Wish, kind: NavigationKind): Target? {
        val attempt = Attempt(target = wish.target, kind = kind, from = null, hops = 0, origin = null)
        return when (val outcome = admitted(attempt)) {
            is Outcome.Failure -> {
                environment.observer.settled(request = attempt.request, result = outcome.failure)
                null
            }

            is Outcome.Success -> {
                outcome.value.target.takeIf { found -> isStart(target = found, wish = wish) }
            }
        }
    }

    private fun isStart(target: Target, wish: Wish): Boolean {
        val destination = target.destination
        val isPlainPage = destination.presentation == Presentation.Page && destination.sections.isEmpty()
        val isHeld = environment.holding.current?.allows(destination) == false
        return target === wish.target || (isPlainPage && (wish.isExempt || !isHeld))
    }

    private suspend fun admitted(attempt: Attempt): Outcome<Admitted, NavigationResult> =
        when (val decision = decisionOf(attempt.request)) {
            is Outcome.Failure -> decision
            is Outcome.Success -> followed(attempt = attempt, decision = decision.value)
        }

    private suspend fun followed(attempt: Attempt, decision: GuardDecision): Outcome<Admitted, NavigationResult> =
        when (decision) {
            GuardDecision.Allow -> Outcome.Success(Admitted(target = attempt.target, redirectedFrom = attempt.origin))
            is GuardDecision.Deny -> Outcome.Failure(NavigationResult.Denied(decision.denial))
            is GuardDecision.Redirect -> redirected(attempt = attempt, route = decision.route)
        }

    private suspend fun redirected(attempt: Attempt, route: Route): Outcome<Admitted, NavigationResult> {
        val target = environment.destinations.targetOf(route) ?: return Outcome.Failure(NavigationResult.NotFound)
        val isWithinLimit = attempt.hops < Limits.MAX_REDIRECTS
        val next = Attempt(
            target = target,
            kind = NavigationKind.Redirect,
            from = attempt.from,
            hops = attempt.hops + 1,
            origin = attempt.origin ?: attempt.target.destination,
        )
        return when (isWithinLimit) {
            true -> admitted(next)
            false -> Outcome.Failure(NavigationResult.Denied(Denial.TOO_MANY_REDIRECTS))
        }
    }

    private suspend fun decisionOf(request: NavigationRequest): Outcome<GuardDecision, NavigationResult> {
        val isPermitted = request.destination.isPermittedFor(environment.principal.value)
        val denied = Outcome.Success(GuardDecision.Deny(Denial.ROLE_REQUIRED)).takeUnless { isPermitted }
        return denied ?: guardedDecisionOf(request)
    }

    private suspend fun guardedDecisionOf(request: NavigationRequest): Outcome<GuardDecision, NavigationResult> {
        request.destination.guards.forEach { guard ->
            val decision = checked(guard = guard, request = request)
            val isAllowed = decision is Outcome.Success && decision.value == GuardDecision.Allow
            if (!isAllowed) return decision
        }
        return Outcome.Success(GuardDecision.Allow)
    }

    private suspend fun checked(
        guard: RouteGuard,
        request: NavigationRequest,
    ): Outcome<GuardDecision, NavigationResult> {
        val mark = environment.timing.source.markNow()
        val result = Patience().wait(environment.timing.timeouts.guard) { guard.check(request) }
        environment.observer.guarded(destination = request.destination, elapsed = mark.elapsedNow())
        val stage = NavigationStage.RouteGuard
        if (result?.isSuccess != true) {
            environment.observer.contained(
                call = ForeignCall.RouteGuard,
                destination = request.destination,
                cause = result?.exceptionOrNull(),
            )
        }
        return result?.fold(
            onSuccess = { decision -> Outcome.Success(decision) },
            onFailure = { cause -> Outcome.Failure(NavigationResult.Failed(stage = stage, cause = cause)) },
        ) ?: Outcome.Failure(NavigationResult.TimedOut(stage))
    }

    private class Attempt(
        val target: Target,
        val kind: NavigationKind,
        val from: Entry?,
        val hops: Int,
        val origin: Destination<*, *>?,
    ) {
        val request: NavigationRequest get() = NavigationRequest(
            from = from,
            to = target.route,
            destination = target.destination,
            kind = kind,
        )
    }
}
