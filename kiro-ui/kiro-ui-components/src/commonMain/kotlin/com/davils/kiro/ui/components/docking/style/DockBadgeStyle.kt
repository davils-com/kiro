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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * The look of a badge on a tab or an icon of a dock area.
 *
 * @property container the color of the badge.
 * @property content the color of its text.
 * @property shape its shape.
 * @property horizontalPadding the space beside its text.
 * @property height its least height and width, which grow with the text.
 * @property textStyle the style of its text.
 * @since 1.0.0
 */
@Immutable
public class DockBadgeStyle(
    public val container: Color,
    public val content: Color,
    public val shape: Shape,
    public val horizontalPadding: Dp,
    public val height: Dp,
    public val textStyle: TextStyle,
) {
    /**
     * Copies the values and replaces the given ones.
     *
     * @param container the color of the badge.
     * @param content the color of its text.
     * @param shape its shape.
     * @param horizontalPadding the space beside its text.
     * @param height its least height and width, which grow with the text.
     * @param textStyle the style of its text.
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        content: Color = this.content,
        shape: Shape = this.shape,
        horizontalPadding: Dp = this.horizontalPadding,
        height: Dp = this.height,
        textStyle: TextStyle = this.textStyle,
    ): DockBadgeStyle = DockBadgeStyle(
        container = container,
        content = content,
        shape = shape,
        horizontalPadding = horizontalPadding,
        height = height,
        textStyle = textStyle,
    )

    override fun equals(other: Any?): Boolean = other is DockBadgeStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DockBadgeStyle(" +
        "container=$container, " +
        "content=$content, " +
        "shape=$shape, " +
        "horizontalPadding=$horizontalPadding, " +
        "height=$height, " +
        "textStyle=$textStyle)"

    private fun values(): List<Any?> = listOf(
        container,
        content,
        shape,
        horizontalPadding,
        height,
        textStyle,
    )
}
