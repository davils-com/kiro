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

package com.davils.kiro.ui.terminal.screen

import androidx.compose.runtime.Immutable

/**
 * A rectangle on a [TerminalScreen], counted in cells from its top left. It may reach out of the screen.
 *
 * @property left the left edge.
 * @property top the top edge.
 * @property width how wide it is.
 * @property height how high it is.
 * @constructor Creates a rectangle.
 * @throws IllegalArgumentException if it has no size.
 * @since 1.0.0
 */
@Immutable
public class ScreenArea(
    public val left: Float,
    public val top: Float,
    public val width: Float,
    public val height: Float,
) {
    init {
        require(width > 0 && height > 0) { "An area has a size" }
    }

    override fun equals(other: Any?): Boolean = other is ScreenArea && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ScreenArea(left=$left, top=$top, ${width}x$height)"

    private fun values(): List<Float> = listOf(left, top, width, height)
}
