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

package com.davils.kiro.application.testing.fixture

import com.davils.kiro.application.addon.navigation.guard.LeaveGuard
import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import kotlinx.coroutines.DisposableHandle

internal val Home: Destination<HomeRoute, Unit> = destination(id = "home", path = "") {
    content { _ -> }
    decode { HomeRoute }
}

internal val ServerPage: Destination<ServerRoute, Unit> = destination(id = "servers.detail", path = "servers/{id}") {
    content { _ -> }
    val id = parameter(name = "id", type = ParameterTypes.Long)
    encode { server -> set(id, server.id) }
    decode { ServerRoute(id = get(id)) }
    title { server -> "Server ${server.id}" }
}

internal val Picker: Destination<PickerRoute, Unit> = destination(id = "picker", path = "picker") {
    content { _ -> }
    decode { PickerRoute }
    presentation = Presentation.Dialog
}

internal val MainWindow: WindowKind = windowKind(id = "main") { start(Home) }

internal val ServerWindow: WindowKind = windowKind(id = "server") { start(ServerPage, ServerRoute(id = 1)) }

internal fun guardedServers(guard: RouteGuard): Destination<ServerRoute, Unit> =
    destination(id = "servers.detail", path = "servers/{id}") {
        content { _ -> }
        val id = parameter(name = "id", type = ParameterTypes.Long)
        encode { server -> set(id, server.id) }
        decode { ServerRoute(id = get(id)) }
        guard(guard)
    }

internal fun editor(guard: LeaveGuard): Destination<EditorRoute, DisposableHandle> =
    destination(id = "editor", path = "editor") {
        content { _ -> }
        decode { EditorRoute }
        controller { context -> context.leaveGuard(guard) }
    }

internal fun PageRouter.routes(): List<Route> {
    val entries = stack.value.entries
    return entries.map { entry -> entry.route }
}

internal fun WindowHandle.routes(): List<Route> = pages.routes()
