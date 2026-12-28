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

import com.davils.kiro.application.addon.navigation.guard.RouteGuard
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.DestinationBuilder
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.NoController

internal val PROJECT: ProjectRoute = ProjectRoute(name = "a")

internal fun projectsGuardedBy(vararg guards: RouteGuard): Destination<ProjectRoute, NoController> =
    screen(id = "projects", sample = PROJECT) { guards.forEach { found -> guard(found) } }

internal fun editorsWith(door: Door): Destination<ProjectRoute, Editor> =
    screen(id = "editors", sample = PROJECT) { controller { _ -> Editor(door) } }

internal fun panelsOf(block: (Panel) -> Unit = {}): Destination<ProjectRoute, Panel> =
    screen(id = "panels", sample = PROJECT) { controller { context -> Panel(context).also(block) } }

internal inline fun <reified R : Route, reified C : Controller<*>> screen(
    id: String,
    sample: R,
    noinline block: DestinationBuilder<R, C>.() -> Unit = {},
): Destination<R, C> = destination(id = id, path = id) {
    content { _ -> }
    decode { sample }
    block()
}
