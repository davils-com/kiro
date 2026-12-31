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

package com.davils.kiro.application.addon.navigation.workspace.fixture

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.bench.Editor
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.Picker
import com.davils.kiro.application.addon.navigation.bench.Reports
import com.davils.kiro.application.addon.navigation.bench.Server
import com.davils.kiro.application.addon.navigation.bench.ServerRoute
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceBuilder
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceArea
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.sidebar.SidebarProvider
import com.davils.kiro.ui.components.sidebar.SidebarState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.initialFocus
import kotlinx.coroutines.flow.MutableStateFlow

internal const val PRESS: String = "press"
internal const val CLEARED: String = "Cleared"

internal val Side: MenuKey = menuKey("side")

internal val Page: Destination<ServerRoute, Server> = destination(id = "servers", path = "servers/{id}") {
    content { server ->
        var count by rememberSaveable { mutableIntStateOf(0) }
        Column {
            Text("Server page ${server.id}")
            Button(onClick = { count += 1 }, Modifier.testTag("$PRESS ${server.id}").initialFocus()) {
                Text("Pressed $count of ${server.id}")
            }
        }
    }
    val id = parameter(name = "id", type = ParameterTypes.Long)
    encode { server -> set(id, server.id) }
    decode { ServerRoute(id = get(id)) }
    title { server -> "Server ${server.id}" }
    controller { context -> Server(id = context.route.id) }
}

internal val Messages: Destination<MessagesRoute, Server> = destination(id = "messages", path = "messages") {
    content { server -> Text("Messages of ${server.id}") }
    decode { MessagesRoute }
    title { _ -> "Messages" }
    controller { _ -> Server(id = 7) }
    tool {
        icon = IconKey("bell")
        badge = MutableStateFlow(Badge.Count(value = 4))
        actions { server ->
            var isCleared by rememberSaveable { mutableStateOf(false) }
            val text = CLEARED.takeIf { isCleared } ?: "Clear ${server.id}"
            Text(text = text, modifier = Modifier.clickable { isCleared = true })
        }
    }
}

internal val Console: Destination<ConsoleRoute, NoController> = destination(id = "console", path = "console") {
    content { _ -> Text("Console page") }
    decode { ConsoleRoute }
    title { _ -> "Console" }
    tool { edge = DockEdge.Bottom }
}

internal fun studioKind(
    store: WorkspaceStore? = null,
    settings: WorkspaceBuilder<NoController>.() -> Unit = {},
): WindowKind<NoController> = windowKind(id = "studio") {
    start(Home)
    menus(Side)
    workspace {
        store { _ -> store }
        settings()
    }
}

internal fun studio(
    kind: WindowKind<NoController>,
    more: NavigationBuilder.() -> Unit = {},
): NavigationBuilder.() -> Unit = {
    windows(kind)
    destinations(Home, Page, Picker, Editor, Reports, Messages, Console)
    menu(Side) {
        item(ServerRoute(id = 1), label = "Open one")
        item(ServerRoute(id = 2), label = "Open two")
        item(Editor, label = "Open editor")
    }
    more()
}

internal val StudioShell: Shell = Shell {
    SidebarProvider(state = remember { SidebarState() }) {
        WorkspaceArea(sidebar = { menu(Side)?.let { tree -> MenuSidebar(tree) } })
    }
}

@Composable
internal fun StudioWindows(router: Router, shell: Shell = StudioShell) {
    val windows by router.windows.windows.collectAsState()
    Column {
        windows.forEach { window ->
            key(window.id) {
                val place = Modifier.weight(1f).fillMaxWidth()
                WindowContent(
                    router = router,
                    window = window,
                    shell = shell,
                    modifier = place.testTag(tagOf(window.part)),
                )
            }
        }
    }
}

internal fun tagOf(part: Int?): String = "window ${part ?: "null"}"
