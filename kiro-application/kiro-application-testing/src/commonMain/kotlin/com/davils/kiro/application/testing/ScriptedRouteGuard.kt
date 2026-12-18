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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.guard.GuardDecision
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.testing.internal.Log
import com.davils.kiro.application.testing.internal.Script
import com.davils.kiro.application.testing.internal.Step
import kotlinx.coroutines.flow.StateFlow

/**
 * A [RouteGuard] that answers from a script and records every request it was asked about.
 *
 * Each check takes the next step of the script: a decision queued with [answer], a check that never returns queued with
 * [hang], or a failure queued with [fail]. Once the script is used up, every check answers [default].
 *
 * ```
 * val guard = ScriptedRouteGuard()
 * guard.answer(GuardDecision.Deny(Denial("servers.locked")))
 * guard.hang()
 * ```
 *
 * Thread-safe.
 *
 * @param default the decision once the script is used up.
 * @since 1.0.0
 */
public class ScriptedRouteGuard(default: GuardDecision = GuardDecision.Allow) : RouteGuard {
    private val script: Script<GuardDecision> = Script(default)
    private val log: Log<NavigationRequest> = Log()

    /**
     * The requests this guard was asked about, in the order they came.
     *
     * @since 1.0.0
     */
    public val requests: StateFlow<List<NavigationRequest>> = log.all

    /**
     * How many steps of the script are not taken yet.
     *
     * @since 1.0.0
     */
    public val pending: Int get() = script.pending

    /**
     * Queues [decisions], one for each of the next checks, in order.
     *
     * @param decisions the decisions.
     * @since 1.0.0
     */
    public fun answer(vararg decisions: GuardDecision) {
        decisions.forEach { decision -> script.add(Step.Answer(decision)) }
    }

    /**
     * Queues a check that suspends until it is cancelled, such as by the guard timeout of the router.
     *
     * @since 1.0.0
     */
    public fun hang() {
        script.add(Step.Hang)
    }

    /**
     * Queues a check that throws [cause].
     *
     * @param cause the failure.
     * @since 1.0.0
     */
    public fun fail(cause: Throwable) {
        script.add(Step.Fail(cause))
    }

    override suspend fun check(request: NavigationRequest): GuardDecision {
        log.add(request)
        return script.next()
    }

    override fun toString(): String = "ScriptedRouteGuard(requests=${requests.value.size}, pending=$pending)"
}
