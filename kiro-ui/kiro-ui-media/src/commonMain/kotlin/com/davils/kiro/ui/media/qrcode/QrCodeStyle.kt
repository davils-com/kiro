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

package com.davils.kiro.ui.media.qrcode

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look of a [QrCode] and the text it speaks.
 *
 * @property size the width and the height of the code with its quiet zone.
 * @property quietZone the number of light modules around the code, which a scanner needs to find it.
 * @property shape the shape of the code.
 * @property container the color of the light modules and of the quiet zone.
 * @property border the border around the code.
 * @property moduleColor the color of the dark modules.
 * @property moduleRadius the radius of the corners of a dark module, as a fraction of its width; 0 draws squares and
 * 0.5 dots.
 * @property centerSize the width and the height of the center slot, as a fraction of the width of the code.
 * @property centerShape the shape of the center slot.
 * @property centerContainer the color behind the center slot, which covers the modules below it.
 * @property centerPadding the space around the content of the center slot.
 * @property label the spoken name of the code, from the text it holds.
 * @since 1.0.0
 */
@Immutable
public class QrCodeStyle(
    public val size: Dp,
    public val quietZone: Int,
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val moduleColor: Color,
    public val moduleRadius: Float,
    public val centerSize: Float,
    public val centerShape: Shape,
    public val centerContainer: Color,
    public val centerPadding: Dp,
    public val label: (content: String) -> String,
) {
    /**
     * Returns a copy of this [QrCodeStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        size: Dp = this.size,
        quietZone: Int = this.quietZone,
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        moduleColor: Color = this.moduleColor,
        moduleRadius: Float = this.moduleRadius,
        centerSize: Float = this.centerSize,
        centerShape: Shape = this.centerShape,
        centerContainer: Color = this.centerContainer,
        centerPadding: Dp = this.centerPadding,
        label: (content: String) -> String = this.label,
    ): QrCodeStyle = QrCodeStyle(
        size = size,
        quietZone = quietZone,
        shape = shape,
        container = container,
        border = border,
        moduleColor = moduleColor,
        moduleRadius = moduleRadius,
        centerSize = centerSize,
        centerShape = centerShape,
        centerContainer = centerContainer,
        centerPadding = centerPadding,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is QrCodeStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "QrCodeStyle(" +
        "size=$size, " +
        "quietZone=$quietZone, " +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "moduleColor=$moduleColor, " +
        "moduleRadius=$moduleRadius, " +
        "centerSize=$centerSize, " +
        "centerShape=$centerShape, " +
        "centerContainer=$centerContainer, " +
        "centerPadding=$centerPadding, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        size,
        quietZone,
        shape,
        container,
        border,
        moduleColor,
        moduleRadius,
        centerSize,
        centerShape,
        centerContainer,
        centerPadding,
        label,
    )
}
