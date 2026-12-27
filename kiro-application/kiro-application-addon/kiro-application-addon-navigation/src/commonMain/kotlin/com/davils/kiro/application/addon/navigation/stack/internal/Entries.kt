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

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

internal class Entries(private val environment: RouterEnvironment) {
    suspend fun create(admitted: Admitted, pages: PageRouterImpl): Result<Entry> {
        val target = admitted.target
        val entry = Entry(target = target, scope = childScope(), pages = pages, window = environment.window)
        val opened = target.open(Contexts(entry = entry, pages = pages, window = environment.window))
        entry.titled.onFailure { cause -> contained(call = ForeignCall.Title, entry = entry, cause = cause) }
        opened.onFailure { cause -> contained(call = ForeignCall.Controller, entry = entry, cause = cause) }
        val failure = opened.fold(
            onSuccess = { controller ->
                entry.state.controller.value = controller
                sectionFailureOf(entry = entry, starts = admitted.starts)
            },
            onFailure = { cause -> cause },
        )
        if (failure == null) return Result.success(entry)
        close(entry = entry, reason = LeaveReason.Abandoned)
        return Result.failure(failure)
    }

    suspend fun opened(admitted: Admitted, pages: PageRouterImpl): Outcome<Entry, NavigationResult> {
        val created = create(admitted = admitted, pages = pages)
        return created.fold(
            onSuccess = { entry -> permitted(entry) },
            onFailure = { cause ->
                Outcome.Failure(NavigationResult.Failed(stage = NavigationStage.Controller, cause = cause))
            },
        )
    }

    suspend fun openedAll(admitted: List<Admitted>, pages: PageRouterImpl): Outcome<List<Entry>, NavigationResult> {
        val created = ArrayList<Entry>(admitted.size)
        admitted.forEach { found ->
            when (val outcome = opened(admitted = found, pages = pages)) {
                is Outcome.Failure -> {
                    abandon(created)
                    return outcome
                }

                is Outcome.Success -> {
                    created += outcome.value
                }
            }
        }
        return Outcome.Success(created)
    }

    suspend fun close(entry: Entry, reason: LeaveReason) {
        val state = entry.state
        if (!state.close()) return
        state.sections.value?.close(reason)
        val closers = state.closers.value
        closers.asReversed().forEach { closer -> runCloser(entry = entry, closer = closer, reason = reason) }
        val results = state.results.value
        state.waiters.value.forEach { waiter -> waiter.deliver(results) }
        entry.scope.cancel()
        environment.observer.closed(entry = entry, reason = reason)
    }

    private suspend fun permitted(entry: Entry): Outcome<Entry, NavigationResult> {
        val isPermitted = entry.destination.isPermittedFor(environment.principal.value)
        if (isPermitted) return Outcome.Success(entry)
        close(entry = entry, reason = LeaveReason.Abandoned)
        return Outcome.Failure(NavigationResult.Denied(Denial.ROLE_REQUIRED))
    }

    suspend fun abandon(created: List<Entry>) {
        created.asReversed().forEach { entry -> close(entry = entry, reason = LeaveReason.Abandoned) }
    }

    private suspend fun runCloser(entry: Entry, closer: suspend (LeaveReason) -> Unit, reason: LeaveReason) {
        val result = Patience().wait(environment.timing.timeouts.close) { closer(reason) }
        val failure = result?.exceptionOrNull()
        val isFailed = result == null || failure != null
        if (isFailed) environment.observer.closeFailed(entry = entry, cause = failure)
    }

    private suspend fun sectionFailureOf(entry: Entry, starts: List<Target?>): Throwable? {
        val sections = entry.destination.sections
        if (sections.isEmpty()) return null
        val sectionEnvironment = environment.within(entry.scope)
        val routers = sections.map { section -> section to PageRouterImpl(sectionEnvironment) }
        entry.state.sections.value = SectionRouterImpl(routers)
        val seeds = routers.zip(starts)
        return seeds.firstNotNullOfOrNull { [pair, target] ->
            val [section, router] = pair
            router.seed(target = target, start = section.target)
        }
    }

    private fun contained(call: ForeignCall, entry: Entry, cause: Throwable) {
        environment.observer.contained(call = call, destination = entry.destination, cause = cause)
    }

    private fun childScope(): CoroutineScope {
        val context = environment.scope.coroutineContext
        return CoroutineScope(context + SupervisorJob(context[Job]))
    }

    private class Contexts(
        private val entry: Entry,
        private val pages: PageRouter,
        private val window: WindowHandle?,
    ) : ContextSource {
        override fun <R : Route> contextOf(route: R): EntryContext<R> =
            EntryContextImpl(route = route, entry = entry, pages = pages, window = window)
    }
}
