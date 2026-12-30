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

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.TargetRouter
import com.davils.kiro.application.addon.navigation.stack.internal.child
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspacePages
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow

internal class PartWindow(
    override val host: WindowHandleImpl,
    override val workspace: WorkspaceImpl,
    override val part: Int,
) : OpenWindow(geometry = workspace.places.geometryOf(part)) {
    private val shown: WorkspacePages = workspace.fronts.of(part)
    override val kind: WindowKind<*> get() = host.kind
    override val parent: WindowId get() = host.id
    override val owner: WindowId get() = host.id
    override val scope: CoroutineScope = host.scope.child()
    override val routing: RouterEnvironment = host.routing.copy(scope = scope)
    override val front: TargetRouter get() = shown
    override val title: StateFlow<Message> get() = shown.title
    override val isMain: Boolean get() = false
    override val isKept: Boolean get() = true
    override val questions: Int get() = 0

    override fun <C : Controller> controllerOf(kind: WindowKind<C>): C? = host.controllerOf(kind)

    override suspend fun asked(reason: LeaveReason): NavigationResult? = null

    override fun place(geometry: WindowGeometry) {
        super.place(geometry)
        workspace.place(part = part, geometry = geometry)
    }

    override suspend fun dispose(reason: LeaveReason) {
        leave()
    }

    fun leave() {
        end()
        scope.cancel()
    }
}
