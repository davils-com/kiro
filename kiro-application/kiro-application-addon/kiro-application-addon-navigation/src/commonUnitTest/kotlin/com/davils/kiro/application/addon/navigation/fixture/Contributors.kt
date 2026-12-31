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

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.pipeline.PipelineCall
import com.davils.kiro.application.addon.navigation.Destinations
import com.davils.kiro.application.addon.navigation.MenuEntries
import com.davils.kiro.application.addon.navigation.NavigationPipelines
import com.davils.kiro.application.addon.navigation.WindowKinds
import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menu
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal val Sidebar: MenuKey = menuKey("sidebar")

internal val Reports: Destination<ReportsRoute, NoController> = screen(id = "reports", sample = ReportsRoute)

internal val ReportsKind: WindowKind<NoController> = windowKind(id = "reports") { start(Reports) }

internal val Contributor: Addon<UnconfiguredBuilder, Unconfigured, Unit> = createAddon(id = "test.reports") {
    extend(Destinations, Reports)
    extend(WindowKinds, ReportsKind)
    extend(MenuEntries, menu(Sidebar) { item(Reports) })
    start { }
}

internal fun menuAddonOf(id: String, order: Int = 0): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = id) {
        extend(MenuEntries, menu(Sidebar) { action(id = "$id.first", label = id) { _ -> } }, order = order)
        extend(MenuEntries, menu(Sidebar) { action(id = "$id.second", label = id) { _ -> } }, order = order)
        start { }
    }

internal fun auditorOf(seen: MutableStateFlow<List<String>>): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = "test.audit") {
        intercept(NavigationPipelines.NAVIGATION, NavigationPipelines.SETTLED) { request ->
            seen.update { found -> found + "${request.destination.id}:${context.result?.toString().orEmpty()}" }
        }
        intercept(NavigationPipelines.WINDOW, NavigationPipelines.SETTLED) { request ->
            seen.update { found -> found + "${request.kind.id}:${context.result?.isSuccess == true}" }
        }
        start { }
    }

internal fun watcherOf(seen: MutableStateFlow<List<String>>): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = "test.watch") {
        intercept(NavigationPipelines.NAVIGATION, NavigationPipelines.SETTLED) { _ ->
            seen.update { found -> found + "$context" }
        }
        intercept(NavigationPipelines.WINDOW, NavigationPipelines.SETTLED) { _ ->
            seen.update { found -> found + "$context" }
        }
        start { }
    }

internal fun denierOf(names: Set<String>, denial: Denial): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = "test.deny") {
        intercept(NavigationPipelines.NAVIGATION, NavigationPipelines.ADMIT) { request ->
            if (request.destination.id in names) context.deny(denial)
        }
        intercept(NavigationPipelines.WINDOW, NavigationPipelines.ADMIT) { request ->
            if (request.kind.id in names) context.deny(denial)
        }
        start { }
    }

internal fun breakerOf(destination: String, mode: Breakage): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = "test.break") {
        intercept(NavigationPipelines.NAVIGATION, NavigationPipelines.ADMIT) { request ->
            if (request.destination.id == destination) broken(mode)
        }
        intercept(NavigationPipelines.WINDOW, NavigationPipelines.ADMIT) { request ->
            if (request.kind.id == destination) broken(mode)
        }
        start { }
    }

private suspend fun PipelineCall<*, *>.broken(mode: Breakage) {
    when (mode) {
        Breakage.Hang -> awaitCancellation()
        Breakage.Fail -> error("broken")
        Breakage.Finish -> finish()
    }
}
