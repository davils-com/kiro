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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class WorkspaceViews(
    private val board: WorkspaceBoard,
    private val source: ViewSource,
    private val settings: WorkspaceSettings<*>,
    private val events: ViewEvents,
) {
    private val scope: CoroutineScope get() = source.routing.scope
    private val opening: Mutex = Mutex()
    private val waiting: MutableStateFlow<Int> = MutableStateFlow(0)
    private val numbers: MutableStateFlow<Int> = MutableStateFlow(0)

    fun restore(snapshot: WorkspaceSnapshot, windows: Int) {
        val layout = fitted(layout = snapshot.layout, windows = windows)
        val declared = snapshot.views.filter { view -> view.id in layout.views }
        val known = declared.map { view -> view.id }
        val tools = (layout.views - known.toSet()).map { id -> ViewSnapshot(id = id) }
        val views = (declared + tools).map { view -> held(view) }
        numbers.value = known.mapNotNull { id -> id.removePrefix(HeldView.PAGE).toIntOrNull() }.maxOrNull() ?: 0
        board.restore(layout = layout, views = views)
    }

    suspend fun open(targets: List<Target>, kind: NavigationKind, place: OpenPlace): NavigationResult {
        val top = targets.last()
        if (!source.isKnown(top.destination)) return NavigationResult.NotFound
        try {
            val isBusy = waiting.updateAndGet { count -> count + 1 } > Limits.MAX_PENDING
            return when (isBusy) {
                true -> NavigationResult.Busy
                false -> opening.withLock { opened(targets = targets, kind = kind, place = place) }
            }
        } finally {
            waiting.update { count -> count - 1 }
        }
    }

    suspend fun leave(views: List<String>, reason: LeaveReason): NavigationResult? {
        val [tools, pages] = views.mapNotNull(board::viewOf).partition { view -> view.isTool }
        val refusal = refusalOf(views = pages, reason = reason)
        if (refusal == null) withContext(NonCancellable) { left(tools = tools, pages = pages, reason = reason) }
        return refusal
    }

    suspend fun asked(reason: LeaveReason): NavigationResult? = refusalOf(views = board.held.toList(), reason = reason)

    suspend fun close(reason: LeaveReason) {
        board.held.toList().forEach { view -> view.close(reason) }
    }

    suspend fun refresh() {
        board.held.toList().forEach { view -> view.withdraw() }
        settle()
        board.held.toList().forEach { view -> view.revive(isRefusalRetried = true) }
        events.arranged()
    }

    fun settle() {
        val tools = source.tools
        tools.forEach(::settled)
        val offered = tools.map { destination -> destination.id }.toSet()
        val panels = board.whole.panels.map { panel -> panel.view }
        board.hide(panels.toSet() - offered)
    }

    fun wake() {
        val shown = board.layout.shown
        val [front, behind] = board.held.filter { view -> view.isWaiting }.partition { view -> view.id in shown }
        behind.forEach { view -> view.foretell() }
        front.forEach(::wake)
    }

    override fun toString(): String = "WorkspaceViews($board)"

    private suspend fun opened(targets: List<Target>, kind: NavigationKind, place: OpenPlace): NavigationResult {
        val top = targets.last()
        val isTool = top.destination.tool != null
        val name = top.destination.id.takeIf { isTool }
        val tool = name?.let(::toolOf)
        val found = tool ?: pageOf(target = top, part = place.part)
        return found?.let { view -> shown(view = view, target = top) }
            ?: NavigationResult.NotFound.takeIf { isTool }
            ?: fullFor(top)
            ?: fresh(targets = targets, kind = kind, place = place)
    }

    private fun toolOf(id: String): HeldView? {
        if (id !in board.layout.views) settle()
        return board.viewOf(id)
    }

    private fun fullFor(target: Target): NavigationResult? {
        if (board.pages < Limits.MAX_VIEWS) return null
        events.denied(destination = target.destination.id, denial = Denial.WORKSPACE_FULL)
        return NavigationResult.Denied(Denial.WORKSPACE_FULL)
    }

    private fun pageOf(target: Target, part: Int?): HeldView? {
        val front = board.viewIn(part)
        val pages = (listOfNotNull(front) + board.held).filterNot { view -> view.isTool }
        return pages.firstOrNull { view -> view.shows(target) } ?: pages.firstOrNull { view -> view.startsWith(target) }
    }

    private suspend fun fresh(targets: List<Target>, kind: NavigationKind, place: OpenPlace): NavigationResult {
        val number = numbers.updateAndGet { last -> last + 1 }
        val view = held(ViewSnapshot(id = HeldView.PAGE + number))
        val result = view.open(targets = targets, kind = kind)
        if (!result.isSuccess) return result
        board.put(view) { layout -> layout.entered(view = view.id, place = place) }
        events.shown(view.id)
        return result
    }

    private suspend fun shown(view: HeldView, target: Target): NavigationResult {
        val isInFront = view.id in board.layout.shown
        val base = view.entries.firstOrNull()?.takeIf { isInFront && !view.shows(target) }
        val back = base?.let { entry -> view.router?.backTo(entry.id) }
        val _ = board.change { layout -> layout.open(view.id) }
        events.shown(view.id)
        view.revive(isRefusalRetried = true)
        return back ?: resultOf(view)
    }

    private suspend fun resultOf(view: HeldView): NavigationResult {
        if (view.isWaiting) wake(view)
        val settled = view.state.first { state -> state !is WorkspaceViewState.Waiting }
        val top = view.entries.lastOrNull()?.let { entry -> NavigationResult.Navigated(entry) }
        return top ?: (settled as? WorkspaceViewState.Refused)?.result ?: NavigationResult.NotFound
    }

    private suspend fun refusalOf(views: List<HeldView>, reason: LeaveReason): NavigationResult? {
        val confirmed = mutableSetOf<HeldView>()
        do {
            val before = confirmed.size
            val undecided = views.filterNot { view -> view in confirmed }
            val refusal = undecided.firstNotNullOfOrNull { view ->
                val questions = events.questions
                view.asked(reason).also { if (events.questions > questions) confirmed += view }
            }
            if (refusal != null) return refusal
        } while (confirmed.size > before)
        return null
    }

    private suspend fun left(tools: List<HeldView>, pages: List<HeldView>, reason: LeaveReason) {
        val _ = board.change { layout -> tools.fold(layout) { rest, view -> rest.close(view.id) } }
        board.remove(pages.map { view -> view.id })
        events.arranged()
        pages.forEach { view -> view.close(reason) }
    }

    private fun wake(view: HeldView) {
        val _ = scope.launch { val _ = view.open() }
    }

    private fun settled(destination: Destination<*, *>) {
        val id = destination.id
        val view = board.viewOf(id) ?: held(ViewSnapshot(id = id))
        view.describe(destination)
        val tool = destination.tool ?: return
        val edges = settings.edgesOf(tool)
        val edge = tool.edge.takeIf { found -> found in edges } ?: edges.first()
        board.put(view) { layout -> layout.settle(view = id, edge = edge, isOpen = tool.isOpen, edges = edges) }
        val kept = board.viewOf(id)
        if (kept !== view) kept?.describe(destination)
    }

    private fun held(start: ViewSnapshot): HeldView = HeldView(source = source, start = start, events = events)

    private fun fitted(layout: DockLayout, windows: Int): DockLayout {
        val attached = layout.windows.drop(windows).fold(layout) { rest, window -> rest.attach(window.id) }
        val lost = attached.panels.filter { panel -> panel.edge !in settings.edges }
        return lost.fold(attached) { rest, panel ->
            rest.move(view = panel.view, target = DockTarget.Stripe(settings.edgeOf(panel.edge)))
        }
    }
}
