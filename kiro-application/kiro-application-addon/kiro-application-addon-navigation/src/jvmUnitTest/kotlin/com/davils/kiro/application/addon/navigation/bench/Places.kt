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

package com.davils.kiro.application.addon.navigation.bench

import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.outlet.LeaveGuard
import com.davils.kiro.application.addon.navigation.outlet.currentEntry
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.SheetSide
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.widget.SectionTabs
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.shortcut
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.text.Text

internal val Primary: MenuKey = menuKey("primary")

internal val Secondary: MenuKey = menuKey("secondary")

internal val Home: Destination<HomeRoute, NoController> = destination(id = "home", path = "") {
    content { _ ->
        var count by rememberSaveable { mutableIntStateOf(0) }
        Text(text = "Count $count", modifier = Modifier.clickable { count += 1 })
    }
    decode { HomeRoute }
    title { _ -> "Home" }
}

internal val ServerPage: Destination<ServerRoute, Server> = destination(id = "servers.detail", path = "servers/{id}") {
    content { server -> Text("Server page ${server.id}") }
    val id = parameter(name = "id", type = ParameterTypes.Long)
    encode { server -> set(id, server.id) }
    decode { ServerRoute(id = get(id)) }
    title { server -> "Server ${server.id}" }
    controller { context -> Server(id = context.route.id) }
}

internal val Picker: Destination<PickerRoute, NoController> = destination(id = "picker", path = "picker") {
    content { _ -> Text(PICKER_PAGE) }
    decode { PickerRoute }
    title { _ -> "Picker" }
    presentation = Presentation.Dialog
}

internal val Drawer: Destination<DrawerRoute, NoController> = destination(id = "drawer", path = "drawer") {
    content { _ -> Text("Drawer page") }
    decode { DrawerRoute }
    title { _ -> "Drawer" }
    presentation = Presentation.Sheet(side = SheetSide.End)
}

internal val Editor: Destination<EditorRoute, NoController> = destination(id = "editor", path = "editor") {
    content { _ ->
        LeaveGuard()
        Text(EDITOR_PAGE)
    }
    decode { EditorRoute }
    title { _ -> "Editor" }
}

internal val Charts: Destination<ChartsRoute, NoController> =
    destination(id = "reports.charts", path = "reports/charts") {
        content { _ -> Text("Charts page") }
        decode { ChartsRoute }
        title { _ -> "Charts" }
    }

internal val Tables: Destination<TablesRoute, NoController> =
    destination(id = "reports.tables", path = "reports/tables") {
        content { _ -> Text("Tables page") }
        decode { TablesRoute }
        title { _ -> "Tables" }
    }

internal val Reports: Destination<ReportsRoute, NoController> = destination(id = "reports", path = "reports") {
    content { _ ->
        val sections = checkNotNull(currentEntry().sections)
        SectionTabs(sections = sections)
    }
    decode { ReportsRoute }
    title { _ -> "Reports" }
    sections {
        val _ = section(Charts, ChartsRoute)
        val _ = section(Tables, TablesRoute)
    }
}

internal val MainWindow: WindowKind<NoController> = windowKind(id = "main") {
    start(Home)
    menus(Primary, Secondary)
}

internal val ServerShortcut = shortcut("S", KeyModifier.Primary, KeyModifier.Shift)

internal val ServerIcon: IconKey = IconKey("server")
