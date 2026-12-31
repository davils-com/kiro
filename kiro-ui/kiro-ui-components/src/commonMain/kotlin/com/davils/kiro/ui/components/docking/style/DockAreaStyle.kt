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

package com.davils.kiro.ui.components.docking.style

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.contextmenu.ContextMenuStyle
import com.davils.kiro.ui.components.resizable.ResizableStyle

/**
 * The look of a dock area.
 *
 * @property tabs the look of the tabs.
 * @property stripes the look of the stripes at the edges.
 * @property panels the look of the open tool windows.
 * @property badge the look of the badges.
 * @property drop the look while a view is dragged.
 * @property dividers the look of the lines between two parts, which move them.
 * @property leastShare the least share of the space a part keeps beside another one, in percent.
 * @property sidebarSpan how far down the sidebar beside the area reaches.
 * @property menu the look of the menu of a view.
 * @property texts the texts of the area.
 * @since 1.0.0
 */
@Immutable
public class DockAreaStyle(
    public val tabs: DockTabStyle,
    public val stripes: DockStripeStyle,
    public val panels: DockPanelStyle,
    public val badge: DockBadgeStyle,
    public val drop: DockDropStyle,
    public val dividers: ResizableStyle,
    public val leastShare: Float,
    public val sidebarSpan: DockSidebarSpan,
    public val menu: ContextMenuStyle,
    public val texts: DockTexts,
) {
    /**
     * Copies the values and replaces the given ones.
     *
     * @param tabs the look of the tabs.
     * @param stripes the look of the stripes at the edges.
     * @param panels the look of the open tool windows.
     * @param badge the look of the badges.
     * @param drop the look while a view is dragged.
     * @param dividers the look of the lines between two parts, which move them.
     * @param leastShare the least share of the space a part keeps beside another one, in percent.
     * @param sidebarSpan how far down the sidebar beside the area reaches.
     * @param menu the look of the menu of a view.
     * @param texts the texts of the area.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        tabs: DockTabStyle = this.tabs,
        stripes: DockStripeStyle = this.stripes,
        panels: DockPanelStyle = this.panels,
        badge: DockBadgeStyle = this.badge,
        drop: DockDropStyle = this.drop,
        dividers: ResizableStyle = this.dividers,
        leastShare: Float = this.leastShare,
        sidebarSpan: DockSidebarSpan = this.sidebarSpan,
        menu: ContextMenuStyle = this.menu,
        texts: DockTexts = this.texts,
    ): DockAreaStyle = DockAreaStyle(
        tabs = tabs,
        stripes = stripes,
        panels = panels,
        badge = badge,
        drop = drop,
        dividers = dividers,
        leastShare = leastShare,
        sidebarSpan = sidebarSpan,
        menu = menu,
        texts = texts,
    )

    override fun equals(other: Any?): Boolean = other is DockAreaStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockAreaStyle(" +
        "tabs=$tabs, " +
        "stripes=$stripes, " +
        "panels=$panels, " +
        "badge=$badge, " +
        "drop=$drop, " +
        "dividers=$dividers, " +
        "leastShare=$leastShare, " +
        "sidebarSpan=$sidebarSpan, " +
        "menu=$menu, " +
        "texts=$texts)"

    private fun values(): List<Any?> = listOf(
        tabs,
        stripes,
        panels,
        badge,
        drop,
        dividers,
        leastShare,
        sidebarSpan,
        menu,
        texts,
    )
}
