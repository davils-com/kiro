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
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceWindows
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class PartWindows(
    private val environment: WindowEnvironment,
    private val opened: MutableStateFlow<List<OpenWindow>>,
    private val focus: MutableStateFlow<OpenWindow?>,
) : WorkspaceWindows {
    val creating: MutableStateFlow<Int> = MutableStateFlow(0)

    override val room: Int
        get() {
            val free = Limits.MAX_WINDOWS - opened.value.size - creating.value
            return free.takeIf { environment.platform.isMultiWindow } ?: 0
        }

    override fun follow(host: WindowHandleImpl) {
        val workspace = host.workspace ?: return
        do {
            val state = workspace.state.value
            val ids = state.layout.windows.map { window -> window.id }
            arrange(host = host, workspace = workspace, ids = ids)
        } while (workspace.state.value !== state)
    }

    override fun show(host: WindowHandleImpl, part: Int?) {
        val window = opened.value.firstOrNull { found -> found.host === host && found.part == part } ?: return
        if (focus.value === window) return
        focus.value = window
        window.requestFocus()
    }

    suspend fun close(window: PartWindow): WindowCloseResult {
        val views = window.workspace.viewsIn(window.part)
        val refusal = try {
            window.workspace.leave(views = views, reason = LeaveReason.CloseWindow)
        } finally {
            window.stayOpen()
        }
        return refusal?.let { result -> WindowCloseResult.Refused(result) } ?: WindowCloseResult.Closed
    }

    override fun toString(): String = "PartWindows(room=$room)"

    private fun arrange(host: WindowHandleImpl, workspace: WorkspaceImpl, ids: List<Int>) {
        val made = mutableMapOf<Int, PartWindow>()
        var gone = emptyList<PartWindow>()
        var fresh = emptyList<PartWindow>()
        opened.update { found ->
            val wanted = ids.takeIf { host in found }.orEmpty()
            val parts = found.filterIsInstance<PartWindow>().filter { window -> window.host === host }
            val known = parts.map { window -> window.part }
            gone = parts.filterNot { window -> window.part in wanted }
            fresh = (wanted - known.toSet()).map { id ->
                made.getOrPut(id) { PartWindow(host = host, workspace = workspace, part = id) }
            }
            found - gone.toSet() + fresh
        }
        (made.values - fresh.toSet()).forEach { window -> window.leave() }
        fresh.forEach { window -> environment.observer.opened(window = window, count = opened.value.size) }
        gone.forEach { window -> left(window) }
    }

    private fun left(window: PartWindow) {
        focus.update { current -> window.host.takeIf { current === window } ?: current }
        window.leave()
        environment.observer.closed(window = window, reason = LeaveReason.CloseWindow, count = opened.value.size)
    }
}
