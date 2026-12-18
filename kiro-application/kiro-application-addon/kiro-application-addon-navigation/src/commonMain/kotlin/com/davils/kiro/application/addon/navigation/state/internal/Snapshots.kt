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

package com.davils.kiro.application.addon.navigation.state.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.link.internal.LinkResolver
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.state.NavigationSnapshot
import com.davils.kiro.application.addon.navigation.state.WindowSnapshot
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.internal.WindowHandleImpl
import com.davils.kiro.application.addon.navigation.window.internal.WindowRouterImpl

internal class Snapshots(
    private val windows: WindowRouterImpl,
    private val resolver: () -> LinkResolver,
    private val kinds: () -> List<WindowKind>,
    private val fallback: Target?,
) {
    fun capture(): NavigationSnapshot {
        val captured = windows.handles.mapNotNull { handle -> windowOf(handle)?.let { window -> handle to window } }
        val bounded = mutableListOf<Pair<WindowHandleImpl, WindowSnapshot>>()
        captured.forEach { pair ->
            val candidate = NavigationSnapshot(windows = (bounded + pair).map { found -> found.second }, focus = 0)
            if (candidate.text.length > Limits.MAX_SNAPSHOT_BYTES) return snapshotOf(bounded)
            bounded += pair
        }
        return snapshotOf(bounded)
    }

    suspend fun restore(snapshot: NavigationSnapshot): List<WindowHandle> {
        val restored = snapshot.windows.mapIndexedNotNull { index, window ->
            restored(window)?.let { handle -> index to handle }
        }
        val focused = restored.firstOrNull { pair -> pair.first == snapshot.focus }?.second
        focused?.let { window -> windows.focus(window) }
        return restored.map { pair -> pair.second }
    }

    override fun toString(): String = "Snapshots(windows=${windows.handles.size})"

    private fun snapshotOf(captured: List<Pair<WindowHandleImpl, WindowSnapshot>>): NavigationSnapshot {
        val focus = captured.indexOfFirst { pair -> pair.first === windows.focused.value }
        return NavigationSnapshot(windows = captured.map { pair -> pair.second }, focus = focus.coerceAtLeast(0))
    }

    private fun windowOf(handle: WindowHandleImpl): WindowSnapshot? {
        val entries = handle.router.stack.value.entries
        val origin = entries.indexOfFirst { entry -> entry.id == handle.watcher.origin }
        val kept = entries.take(origin + 1).takeIf { origin >= 0 } ?: entries
        val links = kept.map { entry -> entry.target.linkOf() }.takeWhileNotNull()
        return links.takeIf { found -> found.isNotEmpty() }?.let { found ->
            WindowSnapshot(
                kind = handle.kind.id,
                links = found.take(Limits.MAX_STACK_DEPTH),
                geometry = handle.geometry.value,
            )
        }
    }

    private suspend fun restored(window: WindowSnapshot): WindowHandle? {
        val kind = kinds().firstOrNull { found -> found.id == window.kind } ?: return null
        val lookup = resolver()
        val known = window.links.map(lookup::targetOf).takeWhileNotNull()
        val targets = known.takeWhile { target -> kind.allows(target.destination) }
        val attempts = listOf(targets, listOfNotNull(kind.startTarget()), listOfNotNull(fallback))
        return attempts
            .filter { attempt -> attempt.isNotEmpty() && kind.allows(attempt.last().destination) }
            .firstNotNullOfOrNull { attempt -> opened(kind = kind, targets = attempt, geometry = window.geometry) }
    }

    private suspend fun opened(kind: WindowKind, targets: List<Target>, geometry: WindowGeometry?): WindowHandle? {
        val result = windows.openWith(
            kind = kind,
            targets = targets,
            navigation = NavigationKind.Restore,
            geometry = geometry,
        )
        return when (result) {
            is WindowOpenResult.Opened -> result.window

            is WindowOpenResult.Focused -> result.window.takeIf { result.navigation?.isSuccess != false }

            is WindowOpenResult.Denied, is WindowOpenResult.Refused, WindowOpenResult.Unsupported,
            is WindowOpenResult.External, WindowOpenResult.LimitReached,
            -> null
        }
    }

    private fun <T : Any> List<T?>.takeWhileNotNull(): List<T> = takeWhile { item -> item != null }.filterNotNull()
}
