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
package com.davils.kiro.ui.components.docking.menu

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.docking.DockItem
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kiro.ui.components.docking.layout.internal.mainGroup
import com.davils.kiro.ui.components.menu.MenuScope

internal class ViewMenu(
    private val view: String,
    private val item: DockItem,
    private val scene: DockScene,
    private val isReversed: Boolean,
) {
    private val layout: DockLayout = scene.layout
    private val texts = scene.style.texts
    private val group: DockGroup? = layout.groupOf(view)
    private val panel = layout.panelOf(view)

    fun show(scope: MenuScope) {
        scope.sections(listOf(closings(), moves(), windows()))
    }

    private fun closings(): List<ViewMenuEntry> = buildList {
        val isHideable = panel?.isOpen == true
        val isClosable = item.isClosable && (panel == null || view !in layout.homes)
        if (isHideable) add(ViewMenuEntry(label = texts.hide, onClick = { scene.state.hide(view) }))
        if (panel != null) add(ViewMenuEntry(label = texts.hideIcon, onClick = ::hideIcon))
        if (isClosable) add(ViewMenuEntry(label = texts.close, onClick = { scene.state.close(listOf(view)) }))
        val others = group?.views.orEmpty() - view
        if (others.isNotEmpty()) {
            add(ViewMenuEntry(label = texts.closeOthers, onClick = { scene.state.close(others) }))
            add(ViewMenuEntry(label = texts.closeAll, onClick = { scene.state.close(others + view) }))
        }
    }

    private fun moves(): List<ViewMenuEntry> = buildList {
        group?.takeIf { found -> found.views.size > 1 }?.let { found ->
            val side = texts.splitLeft.takeIf { isReversed } ?: texts.splitRight
            add(moveTo(label = side, target = DockTarget.Beside(group = found.id, side = DockSide.End)))
            add(moveTo(label = texts.splitDown, target = DockTarget.Beside(group = found.id, side = DockSide.Bottom)))
        }
        nextGroup()?.let { next -> add(moveTo(label = texts.nextGroup, target = DockTarget.Tab(next.id))) }
        val isTabbable = panel != null && layout.allows(view = view, target = DockTarget.Tab())
        if (isTabbable) add(moveTo(label = texts.toTabs, target = DockTarget.Tab()))
        edges().forEach { edge -> add(moveTo(label = nameOf(edge), target = DockTarget.Stripe(edge))) }
    }

    private fun windows(): List<ViewMenuEntry> = buildList {
        val window = layout.windowOf(view)
        val isAlone = window != null && layout.groupOf(view) == window.root && group?.run { views.size } == 1
        val isLeaving = scene.state.isDetachable && !isAlone
        if (isLeaving) add(moveTo(label = texts.detach, target = DockTarget.Window()))
        if (window != null) add(ViewMenuEntry(label = texts.attach, onClick = ::attach))
    }

    private fun moveTo(label: String, target: DockTarget): ViewMenuEntry =
        ViewMenuEntry(label = label, onClick = { scene.state.move(view = view, target = target) })

    private fun hideIcon() {
        scene.state.showIcon(view = view, isShown = false)
    }

    private fun attach() {
        val home = layout.homes[view]?.let { edge -> DockTarget.Stripe(edge) }
        val main = layout.mainGroup()?.let { found -> DockTarget.Tab(found.id) }
        val target = home ?: main ?: DockTarget.Rim(DockSide.End)
        scene.state.move(view = view, target = target)
    }

    private fun nextGroup(): DockGroup? {
        val groups = layout.groups.filter { found -> isHere(found) }
        val index = groups.indexOfFirst { found -> found.id == group?.id }
        val next = groups.getOrNull(index + 1) ?: groups.firstOrNull()
        return next?.takeIf { index >= 0 && groups.size > 1 }
    }

    private fun isHere(found: DockGroup): Boolean {
        val window = layout.windowOf(found.views.first())
        return window?.id == scene.window
    }

    private fun edges(): List<DockEdge> {
        val offered = scene.area.edges.filter { edge ->
            edge != panel?.edge && layout.allows(view = view, target = DockTarget.Stripe(edge))
        }
        return offered.takeIf { scene.window == null }.orEmpty()
    }

    private fun nameOf(edge: DockEdge): String {
        val isEnd = edge == DockEdge.End
        val isRight = isEnd != isReversed
        val side = texts.toRight.takeIf { isRight } ?: texts.toLeft
        return texts.toBottom.takeIf { edge == DockEdge.Bottom } ?: side
    }
}

@Composable
internal fun rememberViewMenu(view: String, item: DockItem, scene: DockScene): MenuScope.() -> Unit {
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val menu = ViewMenu(view = view, item = item, scene = scene, isReversed = isReversed)
    return { menu.show(this) }
}
