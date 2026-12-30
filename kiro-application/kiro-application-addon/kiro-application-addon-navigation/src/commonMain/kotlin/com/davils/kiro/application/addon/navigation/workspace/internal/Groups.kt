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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget

internal fun DockLayout.groupsIn(part: Int?): List<DockGroup> = groups.filter { group ->
    val view = group.views.first()
    windowOf(view)?.id == part
}

internal fun DockLayout.groupIn(part: Int?): DockGroup? {
    val groups = groupsIn(part)
    return groups.firstOrNull { group -> group.id == current } ?: groups.firstOrNull()
}

internal fun DockLayout.partInUse(): Int? {
    val group = groups.firstOrNull { found -> found.id == current }
    return group?.let { found -> windowOf(found.views.first())?.id }
}

internal fun DockLayout.viewsIn(part: Int): List<String> = groupsIn(part).flatMap { group -> group.views }

internal fun DockLayout.entered(view: String, place: OpenPlace): DockLayout {
    val rim = DockTarget.Rim(side = DockSide.End, window = place.part)
    val part = place.part.takeIf { allows(view = view, target = rim) }
    val group = groupIn(part)
    val beside = group?.takeIf { place.isBeside }?.let { found ->
        DockTarget.Beside(group = found.id, side = DockSide.End)
    }
    val tab = group?.let { found -> DockTarget.Tab(group = found.id, index = found.views.indexOf(found.active) + 1) }
    return move(view = view, target = beside ?: tab ?: DockTarget.Rim(side = DockSide.End, window = part))
}
