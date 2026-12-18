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
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.WindowRequest
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val SINGLE_TOP: NavigationOptions = NavigationOptions(launch = Launch.SingleTop)

internal class WindowRouterImpl(private val environment: WindowEnvironment) : WindowRouter {
    private val opened: MutableStateFlow<List<WindowHandleImpl>> = MutableStateFlow(emptyList())
    private val focus: MutableStateFlow<WindowHandleImpl?> = MutableStateFlow(null)
    private val lock: Mutex = Mutex()

    override val windows: StateFlow<List<WindowHandle>> = opened.asStateFlow()

    override val focused: StateFlow<WindowHandle?> = focus.asStateFlow()

    val handles: List<WindowHandleImpl> get() = opened.value

    override suspend fun open(kind: WindowKind, route: Route?): WindowOpenResult =
        open(kind = kind, route = route, navigation = NavigationKind.Navigate)

    suspend fun open(kind: WindowKind, route: Route?, navigation: NavigationKind): WindowOpenResult {
        if (!environment.kinds.isKnown(kind)) return WindowOpenResult.Denied(Denial.UNKNOWN_WINDOW)
        return lock.withLock {
            val single = singleOf(kind)
            single?.let { found -> focusedOn(window = found, route = route, navigation = navigation) }
                ?: fresh(kind = kind, route = route, navigation = navigation)
        }
    }

    suspend fun openWith(
        kind: WindowKind,
        targets: List<Target>,
        navigation: NavigationKind,
        geometry: WindowGeometry? = null,
    ): WindowOpenResult {
        if (!environment.kinds.isKnown(kind)) return WindowOpenResult.Denied(Denial.UNKNOWN_WINDOW)
        return lock.withLock {
            val single = singleOf(kind)
            val opening = Opening(kind = kind, targets = targets, navigation = navigation, geometry = geometry)
            single?.let { found -> replacedIn(window = found, targets = targets, navigation = navigation) }
                ?: pipelined(opening)
        }
    }

    override suspend fun close(window: WindowHandle): WindowCloseResult {
        val found = handleOf(window)?.takeIf { handle -> handle.beginClosing() } ?: return WindowCloseResult.NotOpen
        val refusal = found.router.asked(LeaveReason.CloseWindow)
        if (refusal == null) removed(windows = listOf(found), reason = LeaveReason.CloseWindow, isGuarded = true)
        if (refusal != null) found.stayOpen()
        return refusal?.let { found -> WindowCloseResult.Refused(found) } ?: WindowCloseResult.Closed
    }

    override suspend fun closeAll(reason: LeaveReason): WindowCloseResult {
        val closing = opened.value.filter { window -> window.beginClosing() }
        closing.forEach { window ->
            val refusal = window.router.asked(reason)
            if (refusal != null) {
                closing.forEach { found -> found.stayOpen() }
                return WindowCloseResult.Refused(refusal)
            }
        }
        removed(windows = closing, reason = reason, isGuarded = true)
        return WindowCloseResult.Closed
    }

    suspend fun closeByForce(windows: List<WindowHandleImpl>, reason: LeaveReason) {
        removed(windows = windows, reason = reason, isGuarded = false)
    }

    override fun focus(window: WindowHandle): Boolean {
        val found = handleOf(window) ?: return false
        focus.value = found
        found.requestFocus()
        return true
    }

    override fun reportGeometry(window: WindowHandle, geometry: WindowGeometry): Boolean {
        val found = handleOf(window) ?: return false
        found.place(geometry)
        return true
    }

    override fun toString(): String = "WindowRouter(windows=${opened.value.size})"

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
        val result = window.router.replace(targets = targets, kind = navigation)
        return WindowOpenResult.Focused(window = window, navigation = result)
    }

    private suspend fun navigated(
        window: WindowHandleImpl,
        route: Route,
        navigation: NavigationKind,
    ): NavigationResult {
        val target = targetOf(kind = window.kind, route = route) ?: return NavigationResult.NotFound
        return window.router.navigateTo(target = target, options = SINGLE_TOP, kind = navigation)
    }

    private suspend fun fresh(kind: WindowKind, route: Route?, navigation: NavigationKind): WindowOpenResult {
        val targets = targetsOf(kind = kind, route = route)
        if (targets.isEmpty()) return WindowOpenResult.Refused(NavigationResult.NotFound)
        return pipelined(Opening(kind = kind, targets = targets, navigation = navigation))
    }

    private fun targetsOf(kind: WindowKind, route: Route?): List<Target> {
        val start = kind.startTarget()
        val top = route?.let { found -> targetOf(kind = kind, route = found) }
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
        if (opened.value.size >= Limits.MAX_WINDOWS) return WindowOpenResult.LimitReached
        val isElsewhere = !environment.platform.isMultiWindow && opened.value.isNotEmpty()
        return when (isElsewhere) {
            true -> external(opening.targets.last())
            false -> created(opening)
        }
    }

    private suspend fun created(opening: Opening): WindowOpenResult {
        val window = WindowHandleImpl(kind = opening.kind, environment = environment, geometry = opening.geometry)
        val result = window.router.replace(targets = opening.targets, kind = opening.navigation)
        if (!result.isSuccess) {
            withContext(NonCancellable) { window.dispose(LeaveReason.Abandoned) }
            return WindowOpenResult.Refused(result)
        }
        opened.update { found -> found + window }
        window.watcher.start()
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

    private suspend fun removed(windows: List<WindowHandleImpl>, reason: LeaveReason, isGuarded: Boolean) {
        if (windows.isEmpty()) return
        withContext(NonCancellable) {
            val isLast = isGuarded && opened.value.all { window -> window in windows }
            if (isLast) environment.closingLast()
            lock.withLock {
                opened.update { found -> found - windows.toSet() }
                focus.update { current -> current.takeUnless { window -> window in windows } ?: handles.lastOrNull() }
            }
            windows.forEach { window ->
                window.dispose(reason)
                environment.observer.closed(window = window, reason = reason, count = opened.value.size)
            }
        }
        val last = windows.last()
        val isExit = isGuarded && opened.value.isEmpty() && last.kind.onLastClosed == LastWindowPolicy.Exit
        if (isExit) environment.exit()
    }

    private fun singleOf(kind: WindowKind): WindowHandleImpl? {
        val isSingle = kind.instances == WindowInstances.Single
        return opened.value.firstOrNull { window -> window.kind === kind }?.takeIf { isSingle }
    }

    fun handleOf(window: WindowHandle): WindowHandleImpl? = opened.value.firstOrNull { found -> found === window }

    private fun targetOf(kind: WindowKind, route: Route): Target? {
        val lookup = WindowDestinations(base = environment.pages.destinations, kind = kind)
        return lookup.targetOf(route)
    }

    private class Opening(
        val kind: WindowKind,
        val targets: List<Target>,
        val navigation: NavigationKind,
        val geometry: WindowGeometry? = null,
    )
}
