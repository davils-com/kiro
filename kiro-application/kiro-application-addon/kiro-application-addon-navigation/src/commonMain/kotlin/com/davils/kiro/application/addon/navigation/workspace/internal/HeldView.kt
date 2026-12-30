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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.route.internal.routeWithoutParameters
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.stack.internal.isWithdrawnFrom
import com.davils.kiro.application.addon.navigation.stack.internal.links
import com.davils.kiro.application.addon.navigation.workspace.Tool
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class HeldView(
    private val source: ViewSource,
    start: ViewSnapshot,
    private val events: ViewEvents,
) : WorkspaceView {
    private val states: MutableStateFlow<WorkspaceViewState> = MutableStateFlow(WorkspaceViewState.Waiting())
    private val names: MutableStateFlow<String?> = MutableStateFlow(start.name)
    private val titles: MutableStateFlow<Message> = MutableStateFlow(Message.of(start.name ?: start.id))
    private val kept: MutableStateFlow<List<RouteLink>> = MutableStateFlow(start.links)
    private val described: MutableStateFlow<Target?> = MutableStateFlow(null)
    private val retried: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val id: String = start.id
    val isTool: Boolean = !start.id.startsWith(PAGE)
    override val title: StateFlow<Message> = titles.asStateFlow()
    override val state: StateFlow<WorkspaceViewState> = states.asStateFlow()
    override val links: List<RouteLink> get() = kept.value
    override val tool: Tool<*>? get() = described.value?.run { destination.tool }
    val name: String? get() = titles.value.literal ?: names.value
    val isWaiting: Boolean
        get() {
            val found = states.value
            return found is WorkspaceViewState.Waiting && found.live == null
        }

    val router: PageRouterImpl? get() = (states.value as? WorkspaceViewState.Open)?.run { live.router }

    private val live: LiveView?
        get() {
            val found = states.value
            return (found as? WorkspaceViewState.Open)?.live ?: (found as? WorkspaceViewState.Failed)?.live
        }

    val entries: List<Entry> get() = live?.entries.orEmpty()

    val summary: ViewSummary
        get() {
            val target = entries.firstOrNull()?.target ?: described.value
            val destination = target?.run { destination.id } ?: id
            return ViewSummary(id = id, destination = destination, change = states.value.change)
        }

    private val isFound: Boolean
        get() {
            val isDescribed = described.value?.let { target -> source.isKnown(target.destination) } == true
            return isDescribed || source.targetsOf(links).isNotEmpty()
        }

    fun shows(target: Target): Boolean = isAt(target = target, entry = entries.lastOrNull(), link = links.lastOrNull())

    fun startsWith(target: Target): Boolean =
        isAt(target = target, entry = entries.firstOrNull(), link = links.firstOrNull())

    fun hides(entry: Entry): Boolean? = live?.hides(entry)

    fun holds(entry: Entry): Boolean = live?.holds(entry) == true

    fun rename(text: String) {
        names.value = text
    }

    fun describe(destination: Destination<*, *>) {
        val target = destination.routeWithoutParameters()?.let(destination::targetOf)
        described.value = target
        if (entries.isEmpty()) target?.run { titled().onSuccess { message -> titles.value = message } }
    }

    fun foretell() {
        val isUnread = isWaiting && titles.value.literal == (names.value ?: id)
        if (!isUnread) return
        val target = source.targetsOf(links).lastOrNull() ?: return
        target.titled().onSuccess { message -> titles.value = message }
    }

    suspend fun open(): NavigationResult {
        val targets = source.targetsOf(links).ifEmpty { listOfNotNull(described.value) }
        if (targets.isNotEmpty()) return open(targets = targets, kind = NavigationKind.Restore)
        val found = states.value
        if (isWaiting) moved(from = found, to = WorkspaceViewState.Missing)
        return NavigationResult.NotFound
    }

    suspend fun open(targets: List<Target>, kind: NavigationKind): NavigationResult {
        val live = LiveView(source.routing)
        val before = states.value
        val opening = WorkspaceViewState.Waiting(live)
        var result: NavigationResult = NavigationResult.Busy
        try {
            val isBegun = isWaiting && states.compareAndSet(expect = before, update = opening)
            if (isBegun) result = NavigationResult.Cancelled
            if (isBegun) result = live.open(targets = targets, kind = kind)
        } finally {
            withContext(NonCancellable) { settle(opening = opening, live = live, result = result) }
        }
        return result
    }

    suspend fun withdraw() {
        val found = states.value
        val live = live
        val base = live?.run { entries.firstOrNull() }
        val isGone = base?.isWithdrawnFrom(source.routing.destinations) ?: !isFound
        val isSettled = live != null || isWaiting || found is WorkspaceViewState.Refused
        when (isGone && isSettled) {
            true -> lost(found = found, live = live)
            false -> live?.run { router.withdraw() }
        }
    }

    fun revive(isRefusalRetried: Boolean) {
        val found = states.value
        val isBack = found is WorkspaceViewState.Missing && isFound
        val isRetried = found is WorkspaceViewState.Refused && isRefusalRetried
        if (isBack || isRetried) moved(from = found, to = WorkspaceViewState.Waiting())
    }

    fun fail(): Boolean {
        val found = states.value as? WorkspaceViewState.Open
        return found != null && moved(from = found, to = WorkspaceViewState.Failed(found.live))
    }

    suspend fun reload(): NavigationResult = when (val found = states.value) {
        is WorkspaceViewState.Failed -> redrawn(found) ?: reopened(found)

        is WorkspaceViewState.Refused -> reopened(found)

        is WorkspaceViewState.Waiting, is WorkspaceViewState.Open, WorkspaceViewState.Missing,
        WorkspaceViewState.Closed,
        -> NavigationResult.NotFound
    }

    suspend fun asked(reason: LeaveReason): NavigationResult? = live?.run { router.asked(reason) }

    suspend fun close(reason: LeaveReason) {
        val open = live
        val _ = states.getAndUpdate { _ -> WorkspaceViewState.Closed }
        events.moved(this)
        open?.close(reason)
    }

    override fun toString(): String = "HeldView($id, ${states.value})"

    private fun isAt(target: Target, entry: Entry?, link: RouteLink?): Boolean {
        val isLinked = entry == null && link != null && link == target.linkOf()
        return entry?.run { this.target.isSameAs(target) } ?: isLinked
    }

    private fun moved(from: WorkspaceViewState, to: WorkspaceViewState): Boolean {
        val isMoved = states.compareAndSet(expect = from, update = to)
        if (isMoved) events.moved(this)
        return isMoved
    }

    private suspend fun settle(opening: WorkspaceViewState, live: LiveView, result: NavigationResult) {
        val isKnown = live.entries.none { entry -> entry.isWithdrawnFrom(source.routing.destinations) }
        val isOpen = result.isSuccess && isKnown
        val isLost = result.isSuccess || result == NavigationResult.NotFound
        val shown = WorkspaceViewState.Open(live).takeIf { isOpen } ?: WorkspaceViewState.Missing.takeIf { isLost }
        val idle = WorkspaceViewState.Waiting().takeIf { result == NavigationResult.Cancelled }
        val next = shown ?: idle ?: WorkspaceViewState.Refused(result)
        if (isOpen) live.entries.lastOrNull()?.let { entry -> titles.value = entry.title.value }
        if (isOpen) live.follow(onStack = { stack -> followed(live = live, stack = stack) }, onTitle = ::retitled)
        val isMoved = moved(from = opening, to = next)
        if (!isMoved || !isOpen) live.close(LeaveReason.Abandoned)
    }

    private suspend fun lost(found: WorkspaceViewState, live: LiveView?) {
        described.value = null
        titles.value = Message.of(name ?: id)
        val isMoved = moved(from = found, to = WorkspaceViewState.Missing)
        if (isMoved) live?.close(LeaveReason.Withdrawn)
    }

    private fun retitled(message: Message) {
        titles.value = message
        events.changed(this)
    }

    private fun followed(live: LiveView, stack: BackStack) {
        val found = states.value
        val isEmptied = stack.entries.isEmpty()
        val isOwn = found is WorkspaceViewState.Open && found.live === live
        when {
            !isEmptied -> kept.value = live.router.links()
            isOwn -> emptied(live = live, found = found)
        }
        events.changed(this)
    }

    private fun emptied(live: LiveView, found: WorkspaceViewState) {
        val isMoved = moved(from = found, to = WorkspaceViewState.Waiting())
        if (isMoved) source.routing.scope.launch { live.close(LeaveReason.Revoked) }
    }

    private fun redrawn(failed: WorkspaceViewState.Failed): NavigationResult? {
        val top = failed.live.entries.lastOrNull() ?: return null
        val isFirst = retried.compareAndSet(expect = false, update = true)
        val isDrawn = isFirst && moved(from = failed, to = WorkspaceViewState.Open(failed.live))
        return NavigationResult.Navigated(top).takeIf { isDrawn }
    }

    private suspend fun reopened(found: WorkspaceViewState): NavigationResult {
        val failed = (found as? WorkspaceViewState.Failed)?.live
        if (!moved(from = found, to = WorkspaceViewState.Waiting())) return NavigationResult.Busy
        retried.value = false
        failed?.close(LeaveReason.Abandoned)
        return open()
    }

    internal companion object {
        const val PAGE: String = "#"
    }
}
