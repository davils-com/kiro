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

import androidx.compose.runtime.snapshots.Snapshot
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.internal.Wish
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.internal.WindowEnvironment
import com.davils.kiro.application.addon.navigation.window.internal.WindowHandleImpl
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceState
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.ui.components.docking.DockState
import com.davils.kiro.ui.components.docking.layout.DockLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

internal class WorkspaceImpl(
    val settings: WorkspaceSettings<*>,
    private val host: WindowHandleImpl,
    private val environment: WindowEnvironment,
    private val windows: WorkspaceWindows,
) : Workspace {
    private val scope: CoroutineScope get() = host.scope
    private val events: ViewEvents = Events()
    private val board: WorkspaceBoard = WorkspaceBoard(rules = settings.rules, hasRoomFor = ::hasRoomFor)
    private val views: WorkspaceViews = WorkspaceViews(
        board = board,
        source = ViewSource(routing = host.routing, directory = environment.directory),
        settings = settings,
        events = events,
    )
    private val keeper: WorkspaceKeeper = WorkspaceKeeper(
        timeout = host.routing.timing.timeouts.store,
        capture = { WorkspaceCapture.recordOf(board.state.value) },
        observer = environment.observer,
    )
    val trace: ViewTrace = ViewTrace()
    private val started: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val fronts: WorkspaceFronts = WorkspaceFronts(host = host, views = views, board = board)
    val places: PartPlaces = PartPlaces(settings = settings, board = board)
    val front: WorkspacePages = fronts.of(null)
    private val room: Int get() = windows.room.takeIf { settings.isDetachable } ?: 0
    override val owner: WindowHandle get() = host
    override val home: PageRouter get() = host.router
    override val covered: StateFlow<Boolean> get() = fronts.covered
    override val state: StateFlow<WorkspaceState> get() = board.state
    override val dock: DockState = Snapshot.withMutableSnapshot {
        DockState(
            onChange = { change -> val _ = change(change) },
            isDetachable = settings.isDetachable && environment.platform.isMultiWindow,
            edges = settings.edges,
            onClose = { ids -> val _ = scope.launch { val _ = close(ids) } },
        )
    }

    override suspend fun open(route: Route, isBeside: Boolean): NavigationResult {
        val target = fronts.targetOf(route) ?: return NavigationResult.NotFound
        val front = fronts.of(board.layout.partInUse())
        val options = NavigationOptions.DEFAULT
        return when (isBeside) {
            true -> front.navigateBeside(target = target, options = options, kind = NavigationKind.Navigate)
            false -> front.navigateTo(target = target, options = options, kind = NavigationKind.Navigate)
        }
    }

    override suspend fun close(views: List<String>): Boolean =
        leave(views = views, reason = LeaveReason.CloseView) == null

    override fun change(change: (layout: DockLayout) -> DockLayout): Boolean {
        val before = board.layout.partInUse()
        val isTaken = board.change(change)
        if (!isTaken) return false
        events.arranged()
        val part = board.layout.partInUse()
        if (part != before) windows.show(host = host, part = part)
        return true
    }

    fun failedBy(failure: Throwable): String? = trace.culpritOf(failure)?.takeIf { view -> board.viewOf(view) != null }

    override fun fail(view: String): Boolean = board.viewOf(view)?.fail() == true

    override suspend fun reload(view: String): NavigationResult =
        board.viewOf(view)?.reload() ?: NavigationResult.NotFound

    suspend fun begin(store: WorkspaceStore?, navigation: NavigationKind, wishes: List<Wish>): NavigationResult {
        val snapshot = store?.let { found -> keeper.load(found) }
        snapshot?.let { found -> views.restore(snapshot = found, windows = room) }
        views.settle()
        val result = host.router.replace(kind = navigation, wishes = wishes.take(1))
        val targets = wishes.drop(1).map { wish -> wish.target }
        if (!result.isSuccess || targets.isEmpty()) return result
        return views.open(targets = targets, kind = navigation, place = OpenPlace(part = null))
    }

    fun start() {
        started.value = true
        events.arranged()
        keeper.start(scope)
        followed(host.router.stack) { _ -> events.arranged() }
        followed(host.router.hold) { _ -> events.arranged() }
        val questions = host.router.confirmation.pending
        followed(questions.filterNotNull()) { request -> reveal(request.entry) }
        followed(host.routing.principal.drop(1)) { _ -> views.refresh() }
    }

    suspend fun refresh() {
        views.refresh()
    }

    suspend fun leave(views: List<String>, reason: LeaveReason): NavigationResult? =
        this.views.leave(views = views, reason = reason)

    suspend fun asked(reason: LeaveReason): NavigationResult? = views.asked(reason)

    suspend fun finish(reason: LeaveReason) {
        if (started.value) keeper.finish()
        views.close(reason)
    }

    fun retitled() {
        fronts.refresh()
    }

    fun hides(entry: Entry): Boolean? {
        val view = board.held.firstOrNull { found -> found.holds(entry) } ?: return null
        return host.router.holding.current != null || view.hides(entry) == true
    }

    fun partOf(entry: Entry): Int? {
        val view = board.held.firstOrNull { found -> found.holds(entry) }
        return view?.let { found -> board.whole.windowOf(found.id)?.id }
    }

    fun place(part: Int, geometry: WindowGeometry) {
        if (places.record(part = part, geometry = geometry)) keeper.touch()
    }

    fun viewsIn(part: Int): List<String> = board.whole.viewsIn(part)

    override fun toString(): String = "Workspace($board)"

    private fun reveal(entry: Entry) {
        val view = board.held.firstOrNull { found -> found.holds(entry) } ?: return
        val _ = change { layout -> layout.open(view.id) }
        windows.show(host = host, part = partOf(entry))
    }

    private fun hasRoomFor(count: Int): Boolean {
        val isRoomy = count <= room
        if (!isRoomy) events.denied(destination = host.kind.start.id, denial = Denial.TOO_MANY_WINDOWS)
        return isRoomy
    }

    private fun <T> followed(flow: Flow<T>, block: suspend (T) -> Unit) {
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) { flow.collect { value -> block(value) } }
    }

    private inner class Events : ViewEvents {
        override val questions: Int get() = host.questions

        override fun changed(view: HeldView) {
            fronts.refresh()
            keeper.touch()
        }

        override fun moved(view: HeldView) {
            environment.observer.viewChanged(window = host, view = view.summary)
            changed(view)
            if (view.isWaiting) wake()
        }

        override fun arranged() {
            windows.follow(host)
            val parts = board.whole.windows.map { window -> window.id }
            fronts.retain(parts.toSet())
            fronts.refresh()
            keeper.touch()
            wake()
        }

        override fun shown(view: String) {
            arranged()
            dock.focus(view)
            windows.show(host = host, part = board.whole.windowOf(view)?.id)
        }

        override fun denied(destination: String, denial: Denial) {
            environment.observer.viewDenied(window = host, destination = destination, denial = denial)
        }

        override fun toString(): String = "Events(${this@WorkspaceImpl})"

        private fun wake() {
            val isOpening = started.value && host.router.holding.current == null
            if (isOpening) views.wake()
        }
    }
}
