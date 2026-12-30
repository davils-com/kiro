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
 * A window of its own for views that left the main area.
 *
 * @property id identifies the window within its layout, `0` before it belongs to one.
 * @property root what the window shows.
 * @property place where the window lies, or `null` while the host has not said so.
 * @since 1.0.0
 */
@Immutable
public class DockWindow internal constructor(
    public val id: Int,
    public val root: DockNode,
    public val place: DockPlace?,
) {
    /**
     * Creates a window that no layout holds yet.
     *
     * @param root what the window shows.
     * @param place where the window lies, or `null` to leave it to the host.
     * @since 1.0.0
     */
    public constructor(root: DockNode, place: DockPlace? = null) : this(id = 0, root = root, place = place)

    override fun equals(other: Any?): Boolean = other is DockWindow && other.values() == values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockWindow(id=$id, place=${place ?: "null"})"

    private fun values(): List<Any?> = listOf(id, root, place)
}
