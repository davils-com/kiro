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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import com.davils.kiro.application.addon.navigation.window.internal.WindowHandleImpl
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceBuilder
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.layout.DockTarget
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.TestCoroutineScheduler

internal val Notices: Destination<OverviewRoute, NoController> = screen(id = "notices", sample = OverviewRoute) {
    tool()
}

internal val Problems: Destination<FilesRoute, NoController> = screen(id = "problems", sample = FilesRoute) {
    tool {
        edge = DockEdge.Bottom
        isOpen = true
    }
}

internal val FREE: DockRules = DockRules(isToolTabbed = true, isWindowShared = true)

internal class Office(val desk: Desk, val window: WindowHandleImpl, val scheduler: TestCoroutineScheduler) {
    val workspace: WorkspaceImpl = checkNotNull(window.workspace)
    val layout: DockLayout get() = workspace.state.value.layout
    val views: List<WorkspaceView> get() = workspace.state.value.views
    val groups: List<List<String>> get() = layout.groups.map { group -> group.views }
    val parts: List<WindowHandle> get() = desk.windows.filter { found -> found.part != null }
    val front: DockGroup get() = layout.groups.first { group -> group.id == layout.current }

    fun viewOf(id: String): WorkspaceView = checkNotNull(workspace.state.value.viewOf(id))

    suspend fun server(id: Long): NavigationResult = window.pages.navigate(ServerPage, ServerRoute(id = id))

    fun depthOf(id: String): Int {
        val state = viewOf(id).state.value as WorkspaceViewState.Open
        val stack = state.pages.stack.value
        return stack.entries.size
    }

    fun popOut(view: String): WindowHandle {
        check(workspace.change { layout -> layout.move(view = view, target = DockTarget.Window()) })
        val part = checkNotNull(layout.windowOf(view)).id
        return parts.first { found -> found.part == part }
    }

    fun settle() {
        scheduler.advanceUntilIdle()
    }
}

internal val PageRouter.page: Entry? get() = stack.value.page

internal val WindowHandle.page: Entry? get() = pages.page

internal val WindowHandle.name: String? get() = title.value.literal

internal val WorkspaceView.name: String? get() = title.value.literal

internal suspend fun office(
    vararg destinations: Destination<*, *>,
    options: DeskOptions = DeskOptions(),
    kind: WindowKind<NoController> = officeKind(),
    block: suspend Office.() -> Unit,
) {
    val scheduler = checkNotNull(currentCoroutineContext()[TestCoroutineScheduler])
    desk(*destinations, options = options) {
        val opened = router.open(kind) as WindowOpenResult.Opened
        val window = handleOf(opened.window)
        val office = Office(desk = this, window = window, scheduler = scheduler)
        office.settle()
        office.block()
    }
}

internal fun officeKind(
    id: String = "main",
    block: WorkspaceBuilder<NoController>.() -> Unit = {},
): WindowKind<NoController> = kindOf(id) { workspace(block) }
