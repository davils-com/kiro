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

/**
 * Views that share a place as tabs, one of which is shown.
 *
 * @property views the ids of the views, in the order of their tabs.
 * @since 1.0.0
 */
@Immutable
public class DockGroup internal constructor(
    override val id: Int,
    public val views: List<String>,
    active: String?,
) : DockNode {
    /**
     * The id of the view that is shown, or `null` in a group without a view.
     *
     * @since 1.0.0
     */
    public val active: String? = active.takeIf { view -> view in views } ?: views.firstOrNull()

    /**
     * Creates a group that no layout holds yet.
     *
     * @param views the ids of the views, in the order of their tabs.
     * @param active the id of the view that is shown, or `null` for the first one.
     * @since 1.0.0
     */
    public constructor(views: List<String>, active: String? = null) : this(id = 0, views = views, active = active)

    override fun equals(other: Any?): Boolean = other is DockGroup && other.values() == values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockGroup(id=$id, views=${views.size})"

    private fun values(): List<Any?> = listOf(id, views, active)
}
