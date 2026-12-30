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

package com.davils.kiro.application.addon.navigation.link.internal

import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.link.Links
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.internal.OpenWindow
import com.davils.kiro.application.addon.navigation.window.internal.WindowRouterImpl
import com.davils.kore.core.outcome.fold

internal class LinksImpl(
    private val resolver: () -> LinkResolver,
    private val windows: WindowRouterImpl,
    private val kinds: () -> List<WindowKind<*>>,
    private val fallback: Target?,
    private val observer: LinkObserver = LinkObserver.NONE,
) : Links {
    override suspend fun open(text: String, target: LinkTarget): LinkResult = RouteLink.parse(text).fold(
        onSuccess = { link -> open(link = link, target = target) },
        onFailure = { refusal ->
            observer.rejected(refusal)
            LinkResult.Rejected(refusal)
        },
    )

    override suspend fun open(link: RouteLink, target: LinkTarget): LinkResult {
        val stack = resolver().stackOf(link)
        if (stack.isEmpty()) observer.unknown()
        val targets = stack.ifEmpty { listOfNotNull(fallback) }
        if (targets.isEmpty()) return LinkResult.NotFound
        return when (target) {
            LinkTarget.Focused -> focused(targets)
            LinkTarget.NewWindow -> opened(targets)
            is LinkTarget.Window -> windowed(window = handleOf(target), targets = targets)
        }
    }

    override fun linkOf(window: WindowHandle): RouteLink? {
        val handle = windows.handleOf(window) ?: return null
        val front = handle.front
        val stack = front.stack.value
        val covering = front.holding.engaged
        val origin = covering.firstOrNull()?.origin
        val shown = stack.entries.firstOrNull { entry -> entry.id == origin } ?: stack.page
        return shown?.run { target.linkOf() }
    }

    override fun toString(): String = "Links(windows=${windows.all.size})"

    private suspend fun focused(targets: List<Target>): LinkResult {
        val window = windows.all.firstOrNull { found -> found === windows.focused.value }
        val isAllowed = window != null && window.kind.allows(targets.last().destination)
        return when (isAllowed) {
            true -> windowed(window = window, targets = targets)
            false -> opened(targets)
        }
    }

    private suspend fun windowed(window: OpenWindow?, targets: List<Target>): LinkResult {
        val found = window ?: return LinkResult.NotOpen
        val isAllowed = found.kind.allows(targets.last().destination)
        return when (isAllowed) {
            true -> navigated(window = found, targets = targets)
            false -> LinkResult.NotFound
        }
    }

    private suspend fun navigated(window: OpenWindow, targets: List<Target>): LinkResult {
        val _ = windows.focus(window)
        val stack = stackFor(kind = window.kind, targets = targets)
        val result = window.front.replace(targets = stack, kind = KIND)
        return LinkResult.Navigated(window = window, navigation = result)
    }

    private suspend fun opened(targets: List<Target>): LinkResult {
        val top = targets.last().destination
        val kind = kinds().firstOrNull { found -> found.allows(top) } ?: return LinkResult.NotFound
        val stack = stackFor(kind = kind, targets = targets)
        return LinkResult.Opened(windows.openWith(kind = kind, targets = stack, navigation = KIND))
    }

    private fun handleOf(target: LinkTarget.Window): OpenWindow? =
        windows.all.firstOrNull { found -> found.id == target.id }

    private fun stackFor(kind: WindowKind<*>, targets: List<Target>): List<Target> {
        val allowed = targets.filter { target -> kind.allows(target.destination) }
        val isStart = allowed.first().destination === kind.start
        val started = listOfNotNull(kind.startTarget()) + allowed
        return allowed.takeIf { isStart } ?: started
    }

    private companion object {
        val KIND: NavigationKind = NavigationKind.Link
    }
}
