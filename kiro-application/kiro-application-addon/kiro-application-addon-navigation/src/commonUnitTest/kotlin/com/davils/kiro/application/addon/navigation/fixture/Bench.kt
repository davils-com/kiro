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

import com.davils.kiro.application.addon.navigation.Timeouts
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.addon.navigation.stack.internal.Homes
import com.davils.kiro.application.addon.navigation.stack.internal.NavigationPipeline
import com.davils.kiro.application.addon.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Timing
import com.davils.kiro.application.addon.navigation.stack.internal.rootRouterOf
import com.davils.kiro.application.core.controller.Controller
import com.davils.kore.core.principal.principal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

internal class Bench(val scope: CoroutineScope, val environment: RouterEnvironment, val journal: Journal) {
    val router: PageRouterImpl = rootRouterOf(environment)

    val stack: BackStack get() = router.stack.value

    val top: Entry get() = checkNotNull(stack.top)

    val depth: Int get() = stack.entries.size

    val pending: LeaveRequest? get() = router.confirmation.pending.value

    fun routes(): List<Route> = stack.entries.map { entry -> entry.route }

    fun <C : Controller<*>> controllerOf(destination: Destination<*, C>): C =
        checkNotNull(top.controllerOf(destination))

    suspend fun asked(): LeaveRequest {
        val questions = router.confirmation.pending
        return questions.filterNotNull().first()
    }
}

internal suspend fun bench(
    vararg destinations: Destination<*, *>,
    pipeline: NavigationPipeline = NavigationPipeline.DIRECT,
    timeouts: Timeouts = Timeouts.DEFAULT,
    access: Access = Access(),
    overflow: StackOverflow = StackOverflow.Refuse,
    gone: StateFlow<Set<Destination<*, *>>> = MutableStateFlow(emptySet()),
    block: suspend Bench.() -> Unit,
) {
    val scope = CoroutineScope(currentCoroutineContext().minusKey(Job) + SupervisorJob())
    try {
        val journal = Journal()
        val environment = RouterEnvironment(
            scope = scope,
            destinations = Directory(index = DestinationIndex(listOf(Home, ServerPage) + destinations), gone = gone),
            timing = Timing(timeouts = timeouts),
            observer = journal,
            pipeline = pipeline,
            principal = access.principal,
            homes = Homes(fallback = access.fallback),
            overflow = overflow,
        )
        Bench(scope = scope, environment = environment, journal = journal).block()
    } finally {
        scope.cancel()
    }
}
