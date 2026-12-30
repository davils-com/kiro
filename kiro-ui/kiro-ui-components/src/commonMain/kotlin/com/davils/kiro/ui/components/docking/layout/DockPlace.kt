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
 * Where a window of a [DockLayout] lies on the screens, in the units of the system.
 *
 * @property x the distance from the left of the main screen, negative on a screen to the left of it.
 * @property y the distance from the top of the main screen, negative on a screen above it.
 * @property width the width, or `null` to leave it to the host.
 * @property height the height, or `null` to leave it to the host.
 * @property isMaximized whether the window fills its screen.
 * @since 1.0.0
 */
@Immutable
public class DockPlace(
    public val x: Int,
    public val y: Int,
    public val width: Int? = null,
    public val height: Int? = null,
    public val isMaximized: Boolean = false,
) {
    override fun equals(other: Any?): Boolean = other is DockPlace && other.values() == values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "DockPlace(x=$x, y=$y, width=${width ?: "null"}, height=${height ?: "null"}, isMaximized=$isMaximized)"

    private fun values(): List<Any?> = listOf(x, y, width, height, isMaximized)
}
