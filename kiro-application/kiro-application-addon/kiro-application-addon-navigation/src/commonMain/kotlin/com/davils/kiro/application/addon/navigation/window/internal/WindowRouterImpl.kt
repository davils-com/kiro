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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.stack.internal.Wish
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRequest
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

private val SINGLE_TOP: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal class WindowRouterImpl(private val environment: WindowEnvironment) : WindowRouter {
    private val opened: MutableStateFlow<List<OpenWindow>> = MutableStateFlow(emptyList())
    private val focus: MutableStateFlow<OpenWindow?> = MutableStateFlow(null)
    private val parts: PartWindows = PartWindows(environment = environment, opened = opened, focus = focus)
    private val opening: OpeningQueue = OpeningQueue(isSerial = { !environment.platform.isMultiWindow })

    override val windows: StateFlow<List<WindowHandle>> = opened.asStateFlow()

    override val focused: StateFlow<WindowHandle?> = focus.asStateFlow()

    val places: WindowPlaces = WindowPlaces(environment)

    val all: List<OpenWindow> get() = opened.value

    val handles: List<WindowHandleImpl> get() = all.filterIsInstance<WindowHandleImpl>()

    override suspend fun open(kind: WindowKind<*>, route: Route?): WindowOpenResult =
        open(kind = kind, route = route, navigation = NavigationKind.Navigate)

    suspend fun open(kind: WindowKind<*>, route: Route?, navigation: NavigationKind): WindowOpenResult {
        if (!environment.kinds.isKnown(kind)) return WindowOpenResult.Denied(Denial.UNKNOWN_WINDOW)
        return opening.run(kind) {
            val single = singleOf(kind)
            single?.let { found -> focusedOn(window = found, route = route, navigation = navigation) }
                ?: fresh(kind = kind, route = route, navigation = navigation)
        }
    }

    suspend fun openWith(
        kind: WindowKind<*>,
        targets: List<Target>,
        navigation: NavigationKind,
        geometry: WindowGeometry? = null,
    ): WindowOpenResult {
        if (!environment.kinds.isKnown(kind)) return WindowOpenResult.Denied(Denial.UNKNOWN_WINDOW)
        return opening.run(kind) {
            val single = singleOf(kind)
            val opening = Opening(kind = kind, targets = targets, navigation = navigation, geometry = geometry)
            single?.let { found -> replacedIn(window = found, targets = targets, navigation = navigation) }
                ?: pipelined(opening)
        }
    }

    override suspend fun close(window: WindowHandle): WindowCloseResult {
        val found = handleOf(window)?.takeIf { handle -> handle.beginClosing() } ?: return WindowCloseResult.NotOpen
        return (found as? PartWindow)?.let { part -> parts.close(part) } ?: closedWithCompanions(found)
    }

    override suspend fun closeAll(reason: LeaveReason): WindowCloseResult {
        val [closing, asked] = opened.value.partition { window -> window.beginClosing() }
        val farewell = Farewell(reason = reason, open = { all }, onQuestion = ::focused)
        if (asked.isEmpty()) return closed(windows = closing, farewell = farewell, reason = reason)
        closing.forEach { window -> window.stayOpen() }
        return WindowCloseResult.Refused(NavigationResult.Busy)
    }

    suspend fun closeByForce(windows: List<WindowHandleImpl>, reason: LeaveReason) {
        val gone = withParts(windows = windows, open = all)
        removed(windows = gone, reason = reason, isGuarded = false)
    }

    override fun focus(window: WindowHandle): Boolean {
        val found = handleOf(window) ?: return false
        focused(found)
        return true
    }

    override fun reportGeometry(window: WindowHandle, geometry: WindowGeometry): Boolean {
        val found = handleOf(window)?.takeIf { handle -> handle.isKept } ?: return false
        found.place(geometry)
        if (found is WindowHandleImpl) places.record(kind = found.kind.id, geometry = geometry)
        return true
    }

    override fun toString(): String = "WindowRouter(windows=${opened.value.size})"

    private fun focused(window: OpenWindow) {
        focus.value = window
        window.requestFocus()
    }

    private suspend fun closedWithCompanions(window: OpenWindow): WindowCloseResult {
        val farewell = Farewell(
            reason = LeaveReason.CloseWindow,
            open = { companionsOf(window = window, windows = all) },
            onQuestion = ::focused,
        )
        return closed(windows = listOf(window), farewell = farewell, reason = LeaveReason.CloseWindow)
    }

    private suspend fun closed(windows: List<OpenWindow>, farewell: Farewell, reason: LeaveReason): WindowCloseResult {
        var isLeft = false
        val refusal = try {
            val found = farewell.refusalOf(windows)
            isLeft = found == null
            found
        } finally {
            if (!isLeft) farewell.windows.forEach { window -> window.stayOpen() }
        }
        if (refusal != null) return WindowCloseResult.Refused(refusal)
        val companions = farewell.windows - windows.toSet()
        removed(windows = companions + windows, reason = reason, isGuarded = true)
        return WindowCloseResult.Closed
    }

    private suspend fun focusedOn(
        window: WindowHandleImpl,
        route: Route?,
        navigation: NavigationKind,
    ): WindowOpenResult {
        val _ = focus(window)
        val result = route?.let { found -> navigated(window = window, route = found, navigation = navigation) }
        return WindowOpenResult.Focused(window = window, navigation = result)
    }

    private suspend fun replacedIn(
        window: WindowHandleImpl,
        targets: List<Target>,
        navigation: NavigationKind,
    ): WindowOpenResult {
        val _ = focus(window)
        val result = window.front.replace(targets = targets, kind = navigation)
        return WindowOpenResult.Focused(window = window, navigation = result)
    }

    private suspend fun navigated(
        window: WindowHandleImpl,
        route: Route,
        navigation: NavigationKind,
    ): NavigationResult {
        val target = environment.targetOf(kind = window.kind, route = route) ?: return NavigationResult.NotFound
        return window.front.navigateTo(target = target, options = SINGLE_TOP, kind = navigation)
    }

    private suspend fun fresh(kind: WindowKind<*>, route: Route?, navigation: NavigationKind): WindowOpenResult {
        val targets = targetsOf(kind = kind, route = route)
        if (targets.isEmpty()) return WindowOpenResult.Refused(NavigationResult.NotFound)
        return pipelined(Opening(kind = kind, targets = targets, navigation = navigation))
    }

    private fun targetsOf(kind: WindowKind<*>, route: Route?): List<Target> {
        val start = kind.startTarget()
        val top = route?.let { found -> environment.targetOf(kind = kind, route = found) }
            ?: return listOfNotNull(start.takeIf { route == null })
        val isStart = top.destination === kind.start
        return listOf(top).takeIf { isStart } ?: listOfNotNull(start, top)
    }

    private suspend fun pipelined(opening: Opening): WindowOpenResult {
        val request = WindowRequest(
            kind = opening.kind,
            destination = opening.targets.last().destination,
            navigation = opening.navigation,
        )
        val first = MutableStateFlow<WindowOpenResult?>(null)
        val proceed: suspend () -> WindowOpenResult = {
            first.value ?: openedOrRefused(opening).also { result -> first.value = result }
        }
        val executed = attempted { environment.pipeline.execute(request, proceed) }
        val failure = executed.exceptionOrNull()?.let { cause ->
            WindowOpenResult.Refused(NavigationResult.Failed(stage = NavigationStage.Pipeline, cause = cause))
        }
        return first.value ?: failure ?: executed.getOrDefault(WindowOpenResult.Refused(NavigationResult.Cancelled))
    }

    private suspend fun openedOrRefused(opening: Opening): WindowOpenResult {
        val others = parts.creating.getAndUpdate { count -> count + 1 }
        return try {
            openedBeside(others = others, opening = opening)
        } finally {
            parts.creating.update { count -> count - 1 }
        }
    }

    private suspend fun openedBeside(others: Int, opening: Opening): WindowOpenResult {
        if (opened.value.size + others >= Limits.MAX_WINDOWS) return WindowOpenResult.LimitReached
        val isElsewhere = !environment.platform.isMultiWindow && opened.value.isNotEmpty()
        return when (isElsewhere) {
            true -> external(opening.targets.last())
            false -> created(opening)
        }
    }

    private suspend fun created(opening: Opening): WindowOpenResult {
        val parent = parentOf(windows = all, focused = focus.value, navigation = opening.navigation)
        val kept = opening.geometry.takeIf { environment.isKept(opening.kind) }
        val window = WindowHandleImpl(
            kind = opening.kind,
            environment = environment,
            windows = parts,
            geometry = kept ?: places.placeOf(kind = opening.kind, open = handles),
            over = parent.takeIf { environment.isOverParent(opening.kind) },
        )
        var isKept = false
        try {
            val result = window.begin(navigation = opening.navigation, wishes = opening.wishes)
            isKept = result.isSuccess
            if (!isKept) return WindowOpenResult.Refused(result)
            isKept = false
            window.watcher.settle()
            isKept = true
        } finally {
            if (!isKept) withContext(NonCancellable) { window.dispose(LeaveReason.Abandoned) }
        }
        opened.update { found -> found + window }
        window.start()
        val _ = focus(window)
        environment.observer.opened(window = window, count = opened.value.size)
        return WindowOpenResult.Opened(window)
    }

    private suspend fun external(target: Target): WindowOpenResult {
        val link = target.linkOf() ?: return WindowOpenResult.Unsupported
        val opened = attempted { environment.platform.openExternal(link) }
        opened.onFailure { cause ->
            environment.observer.externalFailed(destination = target.destination, cause = cause)
        }
        val isOpened = opened.getOrDefault(false)
        return WindowOpenResult.External(link).takeIf { isOpened } ?: WindowOpenResult.Unsupported
    }

    private suspend fun removed(windows: List<OpenWindow>, reason: LeaveReason, isGuarded: Boolean) {
        if (windows.isEmpty()) return
        withContext(NonCancellable) {
            val isLast = isGuarded && opened.value.all { window -> window in windows || window.isClosing }
            if (isLast) environment.closingLast()
            opened.update { found -> found - windows.toSet() }
            focus.update { current -> current.takeUnless { window -> window in windows } ?: handles.lastOrNull() }
            windows.forEach { window ->
                window.dispose(reason)
                environment.observer.closed(window = window, reason = reason, count = opened.value.size)
            }
        }
        val last = windows.last()
        val isExit = isGuarded && opened.value.isEmpty() && last.kind.onLastClosed == LastWindowPolicy.Exit
        if (isExit) environment.exit()
    }

    private suspend fun singleOf(kind: WindowKind<*>): WindowHandleImpl? {
        val isSingle = kind.instances == WindowInstances.Single
        val found = handles.firstOrNull { window -> window.kind === kind && isSingle } ?: return null
        if (found.isClosing) {
            val _ = focus(found)
        }
        val settled = found.state.first { state -> state != WindowState.Closing }
        return found.takeIf { settled == WindowState.Open }
    }

    fun handleOf(window: WindowHandle): OpenWindow? = opened.value.firstOrNull { found -> found === window }

    private class Opening(
        val kind: WindowKind<*>,
        val targets: List<Target>,
        val navigation: NavigationKind,
        val geometry: WindowGeometry? = null,
    ) {
        val wishes: List<Wish> = targets.mapIndexed { index, target ->
            val isStart = index == 0 && target.destination === kind.start
            Wish(target = target, isExempt = isStart || navigation == NavigationKind.Restore)
        }
    }
}
