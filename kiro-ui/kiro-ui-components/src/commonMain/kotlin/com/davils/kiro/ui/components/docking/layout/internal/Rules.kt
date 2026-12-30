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
package com.davils.kiro.ui.components.docking.layout.internal

import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.layout.DockWindow

private val DockWindow.views: List<String> get() = root.groups().flatMap { group -> group.views }

internal fun DockLayout.windowWith(group: Int?): Int? {
    val found = windows.firstOrNull { window -> window.root.groups().any { known -> known.id == group } }
    return found?.id
}

internal fun DockLayout.isOpenTo(view: String, window: Int?): Boolean {
    val entered = windows.firstOrNull { found -> found.id == window }
    val beside = entered?.views.orEmpty() + view
    val isTab = rules.isToolTabbed || beside.none { found -> found in homes }
    return isTab && (entered == null || rules.isWindowShared)
}

internal fun DockLayout.obeyed(): DockLayout {
    val main = root?.groups().orEmpty()
    val tools = main.flatMap { group -> group.views }.filter { view -> view in homes && !rules.isToolTabbed }
    val strays = tools + windows.flatMap { window -> straysIn(window) }
    if (strays.isEmpty()) return this
    val shown = listOfNotNull(mainGroup()?.active, used?.active)
    val back = strays.fold(this) { layout, view -> layout.sentBack(view) }
    return shown.fold(back) { layout, view -> layout.fronted(view) }
}

private fun DockLayout.straysIn(window: DockWindow): List<String> {
    val groups = window.root.groups()
    val front = groups.firstOrNull { group -> group.id == current } ?: groups.first()
    val tools = window.views.filter { view -> view in homes && !rules.isToolTabbed }
    val leaving = tools.takeIf { rules.isWindowShared } ?: (window.views - listOfNotNull(front.active).toSet())
    return leaving.takeIf { window.views.size > 1 }.orEmpty()
}

private fun DockLayout.sentBack(view: String): DockLayout {
    if (view in homes) return close(view)
    return tabbed(view = view, target = DockTarget.Tab(mainGroup()?.id))
}

private fun DockLayout.fronted(view: String): DockLayout {
    val group: DockGroup? = groupOf(view)
    return group?.let { found -> activated(group = found, view = view) } ?: this
}
