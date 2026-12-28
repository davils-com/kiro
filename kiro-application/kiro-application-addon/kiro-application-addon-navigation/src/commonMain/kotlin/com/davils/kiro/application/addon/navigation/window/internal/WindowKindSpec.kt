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

import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowContext
import com.davils.kiro.application.addon.navigation.window.WindowInstances
import com.davils.kiro.application.core.controller.Controller
import kotlin.reflect.KClass

internal class WindowKindSpec<C : Controller<*>>(
    val id: String,
    val start: Destination<*, *>?,
    val startRoute: Route?,
    val destinations: Set<Destination<*, *>>,
    val instances: WindowInstances,
    val onLastClosed: LastWindowPolicy,
    val conditions: List<RedirectCondition>,
    val menus: Set<MenuKey>,
    val controllerClass: KClass<C>,
    val controller: ((WindowContext) -> C)?,
)
