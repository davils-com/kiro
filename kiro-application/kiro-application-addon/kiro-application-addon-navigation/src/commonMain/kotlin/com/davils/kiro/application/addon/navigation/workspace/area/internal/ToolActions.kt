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

package com.davils.kiro.application.addon.navigation.workspace.area.internal

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.core.controller.Controller

internal fun WorkspaceViewState.toolActions(): (@Composable RowScope.() -> Unit)? {
    val pages = (this as? WorkspaceViewState.Open)?.pages
    val entries = pages?.run { stack.value.entries }.orEmpty()
    return entries.firstOrNull()?.let { entry -> actionsOf(destination = entry.destination, entry = entry) }
}

private fun <C : Controller> actionsOf(
    destination: Destination<*, C>,
    entry: Entry,
): (@Composable RowScope.() -> Unit)? {
    val draw = destination.tool?.actions ?: return null
    return { entry.controllerOf(destination)?.let { controller -> draw(controller) } }
}
