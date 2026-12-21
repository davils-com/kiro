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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.device.PhoneButton
import com.davils.kiro.ui.media.device.PhoneEdge
import com.davils.kiro.ui.media.device.PhoneFrame
import com.davils.kiro.ui.media.device.PhoneLook

private const val ASPECT_RATIO: Float = 0.5f
private const val BEZEL: Float = 0.035f
private const val CORNER_RADIUS: Float = 0.15f
private const val ISLAND_WIDTH: Float = 0.3f
private const val ISLAND_HEIGHT: Float = 0.085f
private const val ISLAND_TOP: Float = 0.03f
private const val BUTTON_DEPTH: Float = 0.012f
private const val ACTION_OFFSET: Float = 0.17f
private const val ACTION_LENGTH: Float = 0.04f
private const val VOLUME_UP_OFFSET: Float = 0.25f
private const val VOLUME_DOWN_OFFSET: Float = 0.345f
private const val VOLUME_LENGTH: Float = 0.075f
private const val POWER_OFFSET: Float = 0.29f
private const val POWER_LENGTH: Float = 0.12f

/**
 * A phone frame with an island at the top of its rounded screen and side buttons, drawn from flat shapes in the colors
 * of the style, around your content.
 *
 * The frame is a picture of a device: it takes no focus and says nothing itself. Its content fills the screen and is
 * clipped to it; the island lies over the top of the content. The frame keeps its proportions at every width.
 *
 * @param modifier the modifier of the frame; a width here replaces the width of the style.
 * @param style the look of the frame.
 * @param content the content of the screen.
 * @since 1.0.0
 */
@Composable
public fun IPhone(
    modifier: Modifier = Modifier,
    style: IPhoneStyle = iPhoneStyle(),
    content: @Composable BoxScope.() -> Unit,
) {
    val look = remember(style) { lookOf(style) }
    PhoneFrame(look = look, modifier = modifier, content = content)
}

/**
 * A phone frame with an island and side buttons around a picture, such as a screenshot of an application.
 *
 * @param painter the picture on the screen; the caller loads it.
 * @param contentDescription what the picture shows, for a screen reader, or `null` when it is decoration.
 * @param modifier the modifier of the frame; a width here replaces the width of the style.
 * @param contentScale how the picture fills the screen.
 * @param style the look of the frame.
 * @since 1.0.0
 */
@Composable
public fun IPhone(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    style: IPhoneStyle = iPhoneStyle(),
) {
    IPhone(modifier = modifier, style = style) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = contentScale,
        )
    }
}

private fun lookOf(style: IPhoneStyle): PhoneLook = PhoneLook(
    width = style.width,
    aspectRatio = style.aspectRatio,
    bodyColor = style.bodyColor,
    bodyBorder = style.bodyBorder,
    bezel = style.bezel,
    cornerRadius = style.cornerRadius,
    screenColor = style.screenColor,
    screenBorder = style.screenBorder,
    cutoutColor = style.islandColor,
    cutout = Size(width = style.islandWidth, height = style.islandHeight),
    cutoutTop = style.islandTop,
    buttonColor = style.buttonColor,
    buttonDepth = style.buttonDepth,
    buttons = style.buttons,
)

internal fun defaultIPhoneStyle(theme: Theme): IPhoneStyle {
    val colors = theme.colors
    return IPhoneStyle(
        width = theme.spacing(steps = 70f),
        aspectRatio = ASPECT_RATIO,
        bodyColor = colors.surface.sunken,
        bodyBorder = Border(width = theme.borders.thin, color = colors.stroke.strong),
        bezel = BEZEL,
        cornerRadius = CORNER_RADIUS,
        screenColor = colors.surface.canvas,
        screenBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        islandColor = colors.stroke.strong,
        islandWidth = ISLAND_WIDTH,
        islandHeight = ISLAND_HEIGHT,
        islandTop = ISLAND_TOP,
        buttonColor = colors.stroke.strong,
        buttonDepth = BUTTON_DEPTH,
        buttons = listOf(
            PhoneButton(edge = PhoneEdge.Left, offset = ACTION_OFFSET, length = ACTION_LENGTH),
            PhoneButton(edge = PhoneEdge.Left, offset = VOLUME_UP_OFFSET, length = VOLUME_LENGTH),
            PhoneButton(edge = PhoneEdge.Left, offset = VOLUME_DOWN_OFFSET, length = VOLUME_LENGTH),
            PhoneButton(edge = PhoneEdge.Right, offset = POWER_OFFSET, length = POWER_LENGTH),
        ),
    )
}
