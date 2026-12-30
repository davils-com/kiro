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

package com.davils.kiro.ui.components.docking.layout

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.docking.layout.internal.Tidying
import com.davils.kiro.ui.components.docking.layout.internal.activated
import com.davils.kiro.ui.components.docking.layout.internal.attached
import com.davils.kiro.ui.components.docking.layout.internal.besides
import com.davils.kiro.ui.components.docking.layout.internal.changed
import com.davils.kiro.ui.components.docking.layout.internal.detached
import com.davils.kiro.ui.components.docking.layout.internal.edgesOf
import com.davils.kiro.ui.components.docking.layout.internal.groups
import com.davils.kiro.ui.components.docking.layout.internal.isOpenTo
import com.davils.kiro.ui.components.docking.layout.internal.lastGroup
import com.davils.kiro.ui.components.docking.layout.internal.obeyed
import com.davils.kiro.ui.components.docking.layout.internal.removed
import com.davils.kiro.ui.components.docking.layout.internal.returnedWithin
import com.davils.kiro.ui.components.docking.layout.internal.rimmed
import com.davils.kiro.ui.components.docking.layout.internal.settledAtHome
import com.davils.kiro.ui.components.docking.layout.internal.striped
import com.davils.kiro.ui.components.docking.layout.internal.tabbed
import com.davils.kiro.ui.components.docking.layout.internal.windowWith

private const val SIDE_SHARE: Float = 25f
private const val LOWER_SHARE: Float = 33f

/**
 * Where the views of an application lie: as tabs in the main area, which splits into groups, on the stripes of its
 * edges and in windows of their own.
 *
 * A layout never changes; every function returns another one. Whatever it is made from, a layout holds each view once,
 * no group without a view, no split of fewer than two parts and no window without a group, and it keeps its [rules]: a
 * move they do not allow changes nothing.
 *
 * ```
 * val problems = DockPanel(view = "problems", edge = DockEdge.Bottom)
 * val layout = DockLayout.of(root = DockGroup(listOf("report")), panels = listOf(problems))
 * val split = layout.open("history", isBeside = true)
 * ```
 *
 * @property root what the main area shows, or `null` while no tab is open.
 * @property panels the views on the stripes, in the order of each stripe.
 * @property windows the windows of their own.
 * @property homes the edges to which closed views return instead of disappearing, by the ids of the views.
 * @property limits the only edges a view may lie at, by the ids of the views; any other view may lie at every edge.
 * @property edgeSizes the share of the area that the open panels of an edge take, in percent.
 * @property current the id of the group that was used last, or `null` while there is none.
 * @property rules what the views may do.
 * @since 1.0.0
 */
@Immutable
public class DockLayout internal constructor(
    public val root: DockNode?,
    public val panels: List<DockPanel>,
    public val windows: List<DockWindow>,
    public val homes: Map<String, DockEdge>,
    public val limits: Map<String, Set<DockEdge>>,
    public val edgeSizes: Map<DockEdge, Float>,
    public val current: Int?,
    public val rules: DockRules,
) {
    private val roots: List<DockNode> get() = listOfNotNull(root) + windows.map { window -> window.root }

    /**
     * The groups of the main area and of all windows.
     *
     * @since 1.0.0
     */
    public val groups: List<DockGroup> get() = roots.flatMap { node -> node.groups() }

    /**
     * The ids of all views, wherever they lie.
     *
     * @since 1.0.0
     */
    public val views: List<String> get() = groups.flatMap { group -> group.views } + panels.map { panel -> panel.view }

    /**
     * The ids of the views that are shown: the active tab of each group and the open panels.
     *
     * @since 1.0.0
     */
    public val shown: Set<String>
        get() {
            val open = panels.filter { panel -> panel.isOpen }
            return (groups.mapNotNull { group -> group.active } + open.map { panel -> panel.view }).toSet()
        }

    /**
     * Returns the group whose tabs hold a view.
     *
     * @param view the id of the view.
     * @return the group, or `null` if the view is no tab.
     * @since 1.0.0
     */
    public fun groupOf(view: String): DockGroup? = groups.firstOrNull { group -> view in group.views }

    /**
     * Returns the panel of a view.
     *
     * @param view the id of the view.
     * @return the panel, or `null` if the view lies on no stripe.
     * @since 1.0.0
     */
    public fun panelOf(view: String): DockPanel? = panels.firstOrNull { panel -> panel.view == view }

    /**
     * Returns the window of its own that holds a view.
     *
     * @param view the id of the view.
     * @return the window, or `null` if the view lies in the main window or nowhere.
     * @since 1.0.0
     */
    public fun windowOf(view: String): DockWindow? =
        windows.firstOrNull { window -> window.root.groups().any { group -> view in group.views } }

    /**
     * Returns whether the [rules] and the [limits] let a view go somewhere.
     *
     * @param view the id of the view.
     * @param target where it would lie.
     * @return whether [move] would put it there.
     * @since 1.0.0
     */
    public fun allows(view: String, target: DockTarget): Boolean = when (target) {
        is DockTarget.Tab -> isOpenTo(view = view, window = windowWith(target.group))
        is DockTarget.Beside -> isOpenTo(view = view, window = windowWith(target.group))
        is DockTarget.Rim -> isOpenTo(view = view, window = target.window)
        is DockTarget.Stripe -> target.edge in edgesOf(view)
        is DockTarget.Window -> true
    }

    /**
     * Gives the layout other rules. A view that lies where they no longer allow it leaves: a tool window for the stripe
     * at its home, closed, and any other for the tabs of the main area. A window that holds too many views keeps the
     * one in front.
     *
     * @param rules what the views may do afterwards.
     * @return the layout with these rules.
     * @since 1.0.0
     */
    public fun ruled(rules: DockRules): DockLayout =
        takeIf { layout -> layout.rules == rules } ?: copy(rules = rules).obeyed()

    /**
     * Shows a view: brings its tab to the front or opens its panel. A view that is nowhere yet becomes a tab,
     * or opens at its home if it has one.
     *
     * @param view the id of the view.
     * @param isBeside whether a new tab gets a group of its own beside the one used last.
     * @return the layout in which the view is shown.
     * @since 1.0.0
     */
    public fun open(view: String, isBeside: Boolean = false): DockLayout {
        val shown = groupOf(view)?.let { group -> activated(group = group, view = view) }
        val opened = panelOf(view)?.let { _ -> toggle(view = view, isOpen = true) }
        val home = homes[view]?.let { edge -> settle(view = view, edge = edge, isOpen = true) }
        val last = lastGroup(view)?.takeIf { isBeside }
        val target = last?.let { group -> DockTarget.Beside(group = group.id, side = DockSide.End) }
        return shown ?: opened ?: home ?: move(view = view, target = target ?: DockTarget.Tab())
    }

    /**
     * Opens or hides a panel. A panel that opens takes the place of the others at its edge and has its icon again.
     *
     * @param view the id of a view on a stripe; for any other nothing changes.
     * @param isOpen whether the panel is open afterwards.
     * @param isBeside whether the open panels of the edge stay open.
     * @return the changed layout.
     * @since 1.0.0
     */
    public fun toggle(
        view: String,
        isOpen: Boolean = panelOf(view)?.isOpen == false,
        isBeside: Boolean = false,
    ): DockLayout {
        val toggled = panelOf(view) ?: return this
        val changed = panels.map { panel ->
            val isReplaced = isOpen && !isBeside && panel.edge == toggled.edge
            val isShown = isOpen.takeIf { panel.view == view } ?: (panel.isOpen && !isReplaced)
            panel.shown(isOpen = isShown)
        }
        return copy(panels = changed)
    }

    /**
     * Shows the icon of a view on its stripe or takes it away, for a tool window the user has no need of. The view
     * keeps its place there, and [open] and [toggle] bring the icon back.
     *
     * @param view the id of a view on a stripe; for any other nothing changes.
     * @param isShown whether the stripe shows the icon; the panel closes without it.
     * @return the changed layout.
     * @since 1.0.0
     */
    public fun showIcon(view: String, isShown: Boolean = true): DockLayout = copy(
        panels = panels.map { panel ->
            val changed = panel.shown(isOpen = panel.isOpen && isShown, isIconShown = isShown)
            changed.takeIf { panel.view == view } ?: panel
        },
    )

    /**
     * Moves a view to another place, or puts one there that is not in the layout yet.
     *
     * A target that no longer exists counts as the group that was used last, and one the rules do not allow changes
     * nothing, see [allows]. A view that is moved to a stripe and has a home gets that edge as its new home.
     *
     * @param view the id of the view.
     * @param target where the view lies afterwards.
     * @return the changed layout.
     * @since 1.0.0
     */
    public fun move(view: String, target: DockTarget): DockLayout {
        if (!allows(view = view, target = target)) return this
        return when (target) {
            is DockTarget.Tab -> tabbed(view = view, target = target)
            is DockTarget.Beside -> besides(view = view, target = target)
            is DockTarget.Rim -> rimmed(view = view, target = target)
            is DockTarget.Stripe -> striped(view = view, target = target)
            is DockTarget.Window -> detached(view = view, place = target.place)
        }
    }

    /**
     * Takes a view away. One with a home goes back to its place on the stripe there, closed.
     *
     * @param view the id of the view.
     * @return the layout without the view.
     * @since 1.0.0
     */
    public fun close(view: String): DockLayout {
        val home = homes[view]
        val isHome = home != null && panelOf(view) != null
        if (isHome) return toggle(view = view, isOpen = false)
        val rest = removed(view)
        return home?.let { rest.settledAtHome(view) } ?: rest
    }

    /**
     * Takes a view away for good, also one with a home.
     *
     * @param view the id of the view.
     * @return the layout without the view.
     * @since 1.0.0
     */
    public fun remove(view: String): DockLayout = removed(view).copy(homes = homes - view, limits = limits - view)

    /**
     * Gives a view a home at an edge and puts it on the stripe there, unless it already lies somewhere. One that lies
     * at an edge it may not lie at moves to [edge].
     *
     * @param view the id of the view.
     * @param edge the edge it returns to when it is closed; the one it has already is kept.
     * @param isOpen whether its panel is open when it comes to the stripe.
     * @param edges the only edges the view may lie at from now on, among them [edge].
     * @return the changed layout.
     * @throws IllegalArgumentException if [edge] is none of [edges].
     * @since 1.0.0
     */
    public fun settle(
        view: String,
        edge: DockEdge,
        isOpen: Boolean = false,
        edges: Set<DockEdge> = DockEdge.entries.toSet(),
    ): DockLayout {
        require(edge in edges) { "A view needs a home at an edge it may lie at" }
        val home = homes[view]?.takeIf { found -> found in edges } ?: edge
        val limit = listOf(view to edges).filter { edges.size < DockEdge.entries.size }
        val known = copy(homes = homes + (view to home), limits = limits - view + limit)
        if (view in views) return known.returnedWithin(view = view, edges = edges).obeyed()
        return known.settledAtHome(view).toggle(view = view, isOpen = isOpen)
    }

    /**
     * Shares the space of a split anew.
     *
     * @param split the id of the split; for any other nothing changes.
     * @param sizes the share of each of its parts, in percent.
     * @return the changed layout.
     * @since 1.0.0
     */
    public fun resize(split: Int, sizes: List<Float>): DockLayout {
        val resized = { node: DockNode ->
            val found = node as? DockSplit
            found?.run { DockSplit(id = id, orientation = orientation, parts = parts, sizes = sizes) } ?: node
        }
        return changed(id = split, change = resized)
    }

    /**
     * Changes the share of the area that the open panels of an edge take.
     *
     * @param edge the edge.
     * @param size the share, in percent.
     * @return the changed layout.
     * @since 1.0.0
     */
    public fun resize(edge: DockEdge, size: Float): DockLayout = copy(edgeSizes = edgeSizes + (edge to size))

    /**
     * Remembers where a window of its own lies.
     *
     * @param window the id of the window; for any other nothing changes.
     * @param place where it lies.
     * @return the changed layout.
     * @since 1.0.0
     */
    public fun place(window: Int, place: DockPlace): DockLayout {
        val placed = windows.map { found ->
            val moved = DockWindow(id = found.id, root = found.root, place = place)
            moved.takeIf { found.id == window } ?: found
        }
        return copy(windows = placed)
    }

    /**
     * Brings a window of its own back into the main area: views with a home open at their place on the stripe there,
     * the others come as tabs, split as they were.
     *
     * @param window the id of the window; for any other nothing changes.
     * @return the layout without the window.
     * @since 1.0.0
     */
    public fun attach(window: Int): DockLayout {
        val found = windows.firstOrNull { shown -> shown.id == window }
        return found?.let { closing -> attached(closing) } ?: this
    }

    override fun equals(other: Any?): Boolean = other is DockLayout && other.values() == values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "DockLayout(groups=${groups.size}, panels=${panels.size}, windows=${windows.size}, " +
            "current=${current ?: "null"})"

    private fun values(): List<Any?> = listOf(root, panels, windows, homes, limits, edgeSizes, current, rules)

    internal fun copy(
        root: DockNode? = this.root,
        panels: List<DockPanel> = this.panels,
        windows: List<DockWindow> = this.windows,
        homes: Map<String, DockEdge> = this.homes,
        limits: Map<String, Set<DockEdge>> = this.limits,
        edgeSizes: Map<DockEdge, Float> = this.edgeSizes,
        current: Int? = this.current,
        rules: DockRules = this.rules,
    ): DockLayout = Tidying(root = root, windows = windows).tidied(
        panels = panels,
        homes = homes,
        limits = limits,
        edgeSizes = edgeSizes,
        current = current,
        rules = rules,
    )

    /**
     * Makes layouts.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A layout without a view.
         *
         * @since 1.0.0
         */
        public val EMPTY: DockLayout = DockLayout(
            root = null,
            panels = emptyList(),
            windows = emptyList(),
            homes = emptyMap(),
            limits = emptyMap(),
            edgeSizes = mapOf(
                DockEdge.Start to SIDE_SHARE,
                DockEdge.End to SIDE_SHARE,
                DockEdge.Bottom to LOWER_SHARE,
            ),
            current = null,
            rules = DockRules(),
        )

        /**
         * Makes a layout from its parts and repairs what does not fit together, such as a view that is named twice.
         *
         * @param root what the main area shows, or `null` for no tab.
         * @param panels the views on the stripes.
         * @param windows the windows of their own.
         * @param homes the edges to which closed views return.
         * @param edgeSizes the share of the area that the open panels of an edge take, in percent; an edge that is not
         * named takes its default.
         * @param rules what the views may do; what does not follow them leaves its place, as with [ruled].
         * @return the layout.
         * @since 1.0.0
         */
        public fun of(
            root: DockNode? = null,
            panels: List<DockPanel> = emptyList(),
            windows: List<DockWindow> = emptyList(),
            homes: Map<String, DockEdge> = emptyMap(),
            edgeSizes: Map<DockEdge, Float> = emptyMap(),
            rules: DockRules = DockRules(),
        ): DockLayout {
            val made = EMPTY.copy(
                root = root,
                panels = panels,
                windows = windows,
                homes = homes,
                edgeSizes = EMPTY.edgeSizes + edgeSizes,
                rules = rules,
            )
            return made.obeyed()
        }
    }
}
