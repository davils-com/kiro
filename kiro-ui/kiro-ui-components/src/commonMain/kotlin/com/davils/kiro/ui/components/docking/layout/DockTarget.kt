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

/**
 * A place in a [DockLayout] a view is moved to.
 *
 * @since 1.0.0
 */
public sealed interface DockTarget {
    /**
     * A place among the tabs of a group.
     *
     * @property group the id of the group, or `null` for the group that was used last.
     * @property index the place among its tabs, or `null` for the last one.
     * @since 1.0.0
     */
    public class Tab(public val group: Int? = null, public val index: Int? = null) : DockTarget {
        override fun equals(other: Any?): Boolean = other is Tab && other.group == group && other.index == index

        override fun hashCode(): Int = listOf(group, index).hashCode()

        override fun toString(): String = "Tab(group=${group ?: "null"}, index=${index ?: "null"})"
    }

    /**
     * A new group beside another one, with which it shares its space.
     *
     * @property group the id of the group that is split.
     * @property side the side of that group the new one lies at.
     * @since 1.0.0
     */
    public class Beside(public val group: Int, public val side: DockSide) : DockTarget {
        override fun equals(other: Any?): Boolean = other is Beside && other.group == group && other.side == side

        override fun hashCode(): Int = listOf(group, side).hashCode()

        override fun toString(): String = "Beside(group=$group, side=$side)"
    }

    /**
     * A new group along a whole side of an area.
     *
     * @property side the side of the area.
     * @property window the id of the window whose area is meant, or `null` for the main one.
     * @since 1.0.0
     */
    public class Rim(public val side: DockSide, public val window: Int? = null) : DockTarget {
        override fun equals(other: Any?): Boolean = other is Rim && other.side == side && other.window == window

        override fun hashCode(): Int = listOf(side, window).hashCode()

        override fun toString(): String = "Rim(side=$side, window=${window ?: "null"})"
    }

    /**
     * A place on the stripe of an edge of the main area.
     *
     * @property edge the edge.
     * @property index the place on its stripe, or `null` for the last one.
     * @since 1.0.0
     */
    public class Stripe(public val edge: DockEdge, public val index: Int? = null) : DockTarget {
        override fun equals(other: Any?): Boolean = other is Stripe && other.edge == edge && other.index == index

        override fun hashCode(): Int = listOf(edge, index).hashCode()

        override fun toString(): String = "Stripe(edge=$edge, index=${index ?: "null"})"
    }

    /**
     * A new window of its own.
     *
     * @property place where the window opens, or `null` to leave it to the host.
     * @since 1.0.0
     */
    public class Window(public val place: DockPlace? = null) : DockTarget {
        override fun equals(other: Any?): Boolean = other is Window && other.place == place

        override fun hashCode(): Int = place.hashCode()

        override fun toString(): String = "Window(place=${place ?: "null"})"
    }
}
