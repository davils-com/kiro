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

package com.davils.kiro.ui.media.iphone

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.device.PhoneButton

/**
 * The look of an [IPhone] frame.
 *
 * @property width the width of the phone with its side buttons; its height follows from [aspectRatio].
 * @property aspectRatio the width of the phone divided by its height.
 * @property bodyColor the color of the body around the screen.
 * @property bodyBorder the border along the outer edge of the body.
 * @property bezel the width of the body around the screen, as a fraction of the width of the body.
 * @property cornerRadius the radius of the corners of the body, as a fraction of the width of the body.
 * @property screenColor the color of the screen behind its content.
 * @property screenBorder the border along the edge of the screen, drawn over its content.
 * @property islandColor the color of the island at the top of the screen.
 * @property islandWidth the width of the island, as a fraction of the width of the body.
 * @property islandHeight the height of the island, as a fraction of the width of the body.
 * @property islandTop the space between the top of the screen and the island, as a fraction of the width of the body.
 * @property buttonColor the color of the side buttons.
 * @property buttonDepth how far a side button stands out of the body, as a fraction of the width of the body.
 * @property buttons the side buttons of the phone.
 * @since 1.0.0
 */
@Immutable
public class IPhoneStyle(
    public val width: Dp,
    public val aspectRatio: Float,
    public val bodyColor: Color,
    public val bodyBorder: Border,
    public val bezel: Float,
    public val cornerRadius: Float,
    public val screenColor: Color,
    public val screenBorder: Border,
    public val islandColor: Color,
    public val islandWidth: Float,
    public val islandHeight: Float,
    public val islandTop: Float,
    public val buttonColor: Color,
    public val buttonDepth: Float,
    public val buttons: List<PhoneButton>,
) {
    /**
     * Returns a copy of this [IPhoneStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        width: Dp = this.width,
        aspectRatio: Float = this.aspectRatio,
        bodyColor: Color = this.bodyColor,
        bodyBorder: Border = this.bodyBorder,
        bezel: Float = this.bezel,
        cornerRadius: Float = this.cornerRadius,
        screenColor: Color = this.screenColor,
        screenBorder: Border = this.screenBorder,
        islandColor: Color = this.islandColor,
        islandWidth: Float = this.islandWidth,
        islandHeight: Float = this.islandHeight,
        islandTop: Float = this.islandTop,
        buttonColor: Color = this.buttonColor,
        buttonDepth: Float = this.buttonDepth,
        buttons: List<PhoneButton> = this.buttons,
    ): IPhoneStyle = IPhoneStyle(
        width = width,
        aspectRatio = aspectRatio,
        bodyColor = bodyColor,
        bodyBorder = bodyBorder,
        bezel = bezel,
        cornerRadius = cornerRadius,
        screenColor = screenColor,
        screenBorder = screenBorder,
        islandColor = islandColor,
        islandWidth = islandWidth,
        islandHeight = islandHeight,
        islandTop = islandTop,
        buttonColor = buttonColor,
        buttonDepth = buttonDepth,
        buttons = buttons,
    )

    override fun equals(other: Any?): Boolean = other is IPhoneStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "IPhoneStyle(" +
        "width=$width, " +
        "aspectRatio=$aspectRatio, " +
        "bodyColor=$bodyColor, " +
        "bodyBorder=$bodyBorder, " +
        "bezel=$bezel, " +
        "cornerRadius=$cornerRadius, " +
        "screenColor=$screenColor, " +
        "screenBorder=$screenBorder, " +
        "islandColor=$islandColor, " +
        "islandWidth=$islandWidth, " +
        "islandHeight=$islandHeight, " +
        "islandTop=$islandTop, " +
        "buttonColor=$buttonColor, " +
        "buttonDepth=$buttonDepth, " +
        "buttons=$buttons)"

    private fun values(): List<Any?> = listOf(
        width,
        aspectRatio,
        bodyColor,
        bodyBorder,
        bezel,
        cornerRadius,
        screenColor,
        screenBorder,
        islandColor,
        islandWidth,
        islandHeight,
        islandTop,
        buttonColor,
        buttonDepth,
        buttons,
    )
}
