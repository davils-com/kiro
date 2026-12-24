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

package com.davils.kiro.ui.markdown.view

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.icons.IconGraphic

/**
 * How one kind of callout looks.
 *
 * @property icon the icon before the title.
 * @property color the color of the icon, the title and the bar.
 * @property background the color behind the callout.
 * @since 1.0.0
 */
@Immutable
public class CalloutStyle(
    public val icon: IconGraphic,
    public val color: Color,
    public val background: Color,
) {
    /**
     * Returns a copy of this [CalloutStyle] with the given values replaced and every other value kept.
     *
     * @param icon the new value of [icon].
     * @param color the new value of [color].
     * @param background the new value of [background].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        icon: IconGraphic = this.icon,
        color: Color = this.color,
        background: Color = this.background,
    ): CalloutStyle = CalloutStyle(
        icon = icon,
        color = color,
        background = background,
    )

    override fun equals(other: Any?): Boolean = other is CalloutStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CalloutStyle(" +
        "icon=$icon, " +
        "color=$color, " +
        "background=$background)"

    private fun values(): List<Any?> = listOf(
        icon,
        color,
        background,
    )
}
