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

/**
 * The texts of a dock area: the entries of the menu of a view and the spoken names of its buttons.
 *
 * @property close closes a view.
 * @property closeOthers closes the other views of the group.
 * @property closeAll closes every view of the group.
 * @property splitRight puts a view into a group of its own at the right.
 * @property splitLeft puts a view into a group of its own at the left.
 * @property splitDown puts a view into a group of its own below.
 * @property nextGroup moves a view into the next group.
 * @property toTabs moves a view among the tabs.
 * @property toRight moves a view to the stripe at the right.
 * @property toLeft moves a view to the stripe at the left.
 * @property toBottom moves a view to the stripe at the bottom.
 * @property detach opens a view in a window of its own.
 * @property attach brings a view back from its own window into the main one.
 * @property hide hides a tool window.
 * @property hideIcon takes the icon of a tool window off its stripe.
 * @property icons the button whose menu says which icons a stripe shows.
 * @property tabs the button that lists all tabs of a group.
 * @property actions the button with the menu of a tool window, from the name of the tool window.
 * @property closeNamed the button that closes a tab, from the name of the tab.
 * @since 1.0.0
 */
@Immutable
public class DockTexts(
    public val close: String,
    public val closeOthers: String,
    public val closeAll: String,
    public val splitRight: String,
    public val splitLeft: String,
    public val splitDown: String,
    public val nextGroup: String,
    public val toTabs: String,
    public val toRight: String,
    public val toLeft: String,
    public val toBottom: String,
    public val detach: String,
    public val attach: String,
    public val hide: String,
    public val hideIcon: String,
    public val icons: String,
    public val tabs: String,
    public val actions: (name: String) -> String,
    public val closeNamed: (name: String) -> String,
) {
    /**
     * Copies the values and replaces the given ones.
     *
     * @param close closes a view.
     * @param closeOthers closes the other views of the group.
     * @param closeAll closes every view of the group.
     * @param splitRight puts a view into a group of its own at the right.
     * @param splitLeft puts a view into a group of its own at the left.
     * @param splitDown puts a view into a group of its own below.
     * @param nextGroup moves a view into the next group.
     * @param toTabs moves a view among the tabs.
     * @param toRight moves a view to the stripe at the right.
     * @param toLeft moves a view to the stripe at the left.
     * @param toBottom moves a view to the stripe at the bottom.
     * @param detach opens a view in a window of its own.
     * @param attach brings a view back from its own window into the main one.
     * @param hide hides a tool window.
     * @param hideIcon takes the icon of a tool window off its stripe.
     * @param icons the button whose menu says which icons a stripe shows.
     * @param tabs the button that lists all tabs of a group.
     * @param actions the button with the menu of a tool window, from the name of the tool window.
     * @param closeNamed the button that closes a tab, from the name of the tab.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        close: String = this.close,
        closeOthers: String = this.closeOthers,
        closeAll: String = this.closeAll,
        splitRight: String = this.splitRight,
        splitLeft: String = this.splitLeft,
        splitDown: String = this.splitDown,
        nextGroup: String = this.nextGroup,
        toTabs: String = this.toTabs,
        toRight: String = this.toRight,
        toLeft: String = this.toLeft,
        toBottom: String = this.toBottom,
        detach: String = this.detach,
        attach: String = this.attach,
        hide: String = this.hide,
        hideIcon: String = this.hideIcon,
        icons: String = this.icons,
        tabs: String = this.tabs,
        actions: (name: String) -> String = this.actions,
        closeNamed: (name: String) -> String = this.closeNamed,
    ): DockTexts = DockTexts(
        close = close,
        closeOthers = closeOthers,
        closeAll = closeAll,
        splitRight = splitRight,
        splitLeft = splitLeft,
        splitDown = splitDown,
        nextGroup = nextGroup,
        toTabs = toTabs,
        toRight = toRight,
        toLeft = toLeft,
        toBottom = toBottom,
        detach = detach,
        attach = attach,
        hide = hide,
        hideIcon = hideIcon,
        icons = icons,
        tabs = tabs,
        actions = actions,
        closeNamed = closeNamed,
    )

    override fun equals(other: Any?): Boolean = other is DockTexts && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockTexts(" +
        "close=$close, " +
        "closeOthers=$closeOthers, " +
        "closeAll=$closeAll, " +
        "splitRight=$splitRight, " +
        "splitLeft=$splitLeft, " +
        "splitDown=$splitDown, " +
        "nextGroup=$nextGroup, " +
        "toTabs=$toTabs, " +
        "toRight=$toRight, " +
        "toLeft=$toLeft, " +
        "toBottom=$toBottom, " +
        "detach=$detach, " +
        "attach=$attach, " +
        "hide=$hide, " +
        "hideIcon=$hideIcon, " +
        "icons=$icons, " +
        "tabs=$tabs, " +
        "actions=$actions, " +
        "closeNamed=$closeNamed)"

    private fun values(): List<Any?> = listOf(
        close,
        closeOthers,
        closeAll,
        splitRight,
        splitLeft,
        splitDown,
        nextGroup,
        toTabs,
        toRight,
        toLeft,
        toBottom,
        detach,
        attach,
        hide,
        hideIcon,
        icons,
        tabs,
        actions,
        closeNamed,
    )
}
