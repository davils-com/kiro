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

package com.davils.kiro.ui.media.android

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.media.device.PhoneButton

/**
 * The look of an [Android] frame.
 *
 * @property width the width of the phone with its side buttons; its height follows from [aspectRatio].
 * @property aspectRatio the width of the phone divided by its height.
 * @property bodyColor the color of the body around the screen.
 * @property bodyBorder the border along the outer edge of the body.
 * @property bezel the width of the body around the screen, as a fraction of the width of the body.
 * @property cornerRadius the radius of the corners of the body, as a fraction of the width of the body.
 * @property screenColor the color of the screen behind its content.
 * @property screenBorder the border along the edge of the screen, drawn over its content.
 * @property cameraColor the color of the camera hole at the top of the screen.
 * @property cameraSize the diameter of the camera hole, as a fraction of the width of the body.
 * @property cameraTop the space between the top of the screen and the camera hole, as a fraction of the width of the
 * body.
 * @property buttonColor the color of the side buttons.
 * @property buttonDepth how far a side button stands out of the body, as a fraction of the width of the body.
 * @property buttons the side buttons of the phone.
 * @property statusBarHeight the minimum height of the status bar, which grows with the text.
 * @property statusBarPadding the space before and after the content of the status bar.
 * @property statusBarGap the space between two icons of the status bar.
 * @property statusBarColor the color of the content of the status bar.
 * @property statusBarStyle the text style of a text in the status bar.
 * @property statusIconSize the size of an icon in the status bar.
 * @property statusIcons the icons at the end of the default status bar.
 * @since 1.0.0
 */
@Immutable
public class AndroidStyle(
    public val width: Dp,
    public val aspectRatio: Float,
    public val bodyColor: Color,
    public val bodyBorder: Border,
    public val bezel: Float,
    public val cornerRadius: Float,
    public val screenColor: Color,
    public val screenBorder: Border,
    public val cameraColor: Color,
    public val cameraSize: Float,
    public val cameraTop: Float,
    public val buttonColor: Color,
    public val buttonDepth: Float,
    public val buttons: List<PhoneButton>,
    public val statusBarHeight: Dp,
    public val statusBarPadding: Dp,
    public val statusBarGap: Dp,
    public val statusBarColor: Color,
    public val statusBarStyle: TextStyle,
    public val statusIconSize: Dp,
    public val statusIcons: List<IconGraphic>,
) {
    /**
     * Returns a copy of this [AndroidStyle] with the given values replaced and every other value kept.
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
        cameraColor: Color = this.cameraColor,
        cameraSize: Float = this.cameraSize,
        cameraTop: Float = this.cameraTop,
        buttonColor: Color = this.buttonColor,
        buttonDepth: Float = this.buttonDepth,
        buttons: List<PhoneButton> = this.buttons,
        statusBarHeight: Dp = this.statusBarHeight,
        statusBarPadding: Dp = this.statusBarPadding,
        statusBarGap: Dp = this.statusBarGap,
        statusBarColor: Color = this.statusBarColor,
        statusBarStyle: TextStyle = this.statusBarStyle,
        statusIconSize: Dp = this.statusIconSize,
        statusIcons: List<IconGraphic> = this.statusIcons,
    ): AndroidStyle = AndroidStyle(
        width = width,
        aspectRatio = aspectRatio,
        bodyColor = bodyColor,
        bodyBorder = bodyBorder,
        bezel = bezel,
        cornerRadius = cornerRadius,
        screenColor = screenColor,
        screenBorder = screenBorder,
        cameraColor = cameraColor,
        cameraSize = cameraSize,
        cameraTop = cameraTop,
        buttonColor = buttonColor,
        buttonDepth = buttonDepth,
        buttons = buttons,
        statusBarHeight = statusBarHeight,
        statusBarPadding = statusBarPadding,
        statusBarGap = statusBarGap,
        statusBarColor = statusBarColor,
        statusBarStyle = statusBarStyle,
        statusIconSize = statusIconSize,
        statusIcons = statusIcons,
    )

    override fun equals(other: Any?): Boolean = other is AndroidStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AndroidStyle(" +
        "width=$width, " +
        "aspectRatio=$aspectRatio, " +
        "bodyColor=$bodyColor, " +
        "bodyBorder=$bodyBorder, " +
        "bezel=$bezel, " +
        "cornerRadius=$cornerRadius, " +
        "screenColor=$screenColor, " +
        "screenBorder=$screenBorder, " +
        "cameraColor=$cameraColor, " +
        "cameraSize=$cameraSize, " +
        "cameraTop=$cameraTop, " +
        "buttonColor=$buttonColor, " +
        "buttonDepth=$buttonDepth, " +
        "buttons=$buttons, " +
        "statusBarHeight=$statusBarHeight, " +
        "statusBarPadding=$statusBarPadding, " +
        "statusBarGap=$statusBarGap, " +
        "statusBarColor=$statusBarColor, " +
        "statusBarStyle=$statusBarStyle, " +
        "statusIconSize=$statusIconSize, " +
        "statusIcons=$statusIcons)"

    private fun values(): List<Any?> = listOf(
        width,
        aspectRatio,
        bodyColor,
        bodyBorder,
        bezel,
        cornerRadius,
        screenColor,
        screenBorder,
        cameraColor,
        cameraSize,
        cameraTop,
        buttonColor,
        buttonDepth,
        buttons,
        statusBarHeight,
        statusBarPadding,
        statusBarGap,
        statusBarColor,
        statusBarStyle,
        statusIconSize,
        statusIcons,
    )
}
