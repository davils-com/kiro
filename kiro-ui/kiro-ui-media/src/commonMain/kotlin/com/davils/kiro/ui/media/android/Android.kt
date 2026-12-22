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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.BatteryFull
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Signal
import com.davils.kiro.ui.icons.lucide.Wifi
import com.davils.kiro.ui.media.device.PhoneButton
import com.davils.kiro.ui.media.device.PhoneEdge
import com.davils.kiro.ui.media.device.PhoneFrame
import com.davils.kiro.ui.media.device.PhoneLook

private const val ASPECT_RATIO: Float = 0.47f
private const val BEZEL: Float = 0.03f
private const val CORNER_RADIUS: Float = 0.11f
private const val CAMERA_SIZE: Float = 0.055f
private const val CAMERA_TOP: Float = 0.03f
private const val BUTTON_DEPTH: Float = 0.012f
private const val VOLUME_OFFSET: Float = 0.2f
private const val VOLUME_LENGTH: Float = 0.14f
private const val POWER_OFFSET: Float = 0.38f
private const val POWER_LENGTH: Float = 0.07f

/**
 * A phone frame with a status bar, a camera hole at the top of its rounded screen and side buttons, drawn from flat
 * shapes in the colors of the style, around your content.
 *
 * The frame is a picture of a device: it takes no focus and says nothing itself. The status bar stands above the
 * content, which fills the rest of the screen and is clipped to it. The frame keeps its proportions at every width.
 *
 * @param modifier the modifier of the frame; a width here replaces the width of the style.
 * @param style the look of the frame.
 * @param statusBar the status bar above the content, an [AndroidStatusBar] by default; an empty slot leaves the whole
 * screen to the content.
 * @param content the content of the screen below the status bar.
 * @since 1.0.0
 */
@Composable
public fun Android(
    modifier: Modifier = Modifier,
    style: AndroidStyle = androidStyle(),
    statusBar: @Composable () -> Unit = { AndroidStatusBar(style = style) },
    content: @Composable BoxScope.() -> Unit,
) {
    val look = remember(style) { lookOf(style) }
    PhoneFrame(look = look, modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            statusBar()
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), propagateMinConstraints = true, content = content)
        }
    }
}

/**
 * A phone frame with a camera hole and side buttons around a picture that fills the whole screen, such as a
 * screenshot of an application with its own status bar.
 *
 * @param painter the picture on the screen; the caller loads it.
 * @param contentDescription what the picture shows, for a screen reader, or `null` when it is decoration.
 * @param modifier the modifier of the frame; a width here replaces the width of the style.
 * @param contentScale how the picture fills the screen.
 * @param style the look of the frame.
 * @since 1.0.0
 */
@Composable
public fun Android(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    style: AndroidStyle = androidStyle(),
) {
    Android(modifier = modifier, style = style, statusBar = {}) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
            contentScale = contentScale,
        )
    }
}

/**
 * The status bar of an [Android] frame: an optional text at its start, such as the time, and the icons of the style at
 * its end. The icons are decoration and say nothing to a screen reader.
 *
 * @param modifier the modifier of the status bar.
 * @param time the text at the start of the status bar, or `null` for none.
 * @param style the look of the frame the status bar belongs to.
 * @since 1.0.0
 */
@Composable
public fun AndroidStatusBar(modifier: Modifier = Modifier, time: String? = null, style: AndroidStyle = androidStyle()) {
    val bar = Modifier
        .fillMaxWidth()
        .heightIn(min = style.statusBarHeight.scaledWithText())
        .padding(horizontal = style.statusBarPadding)
    Row(
        modifier = modifier.then(bar),
        horizontalArrangement = Arrangement.spacedBy(style.statusBarGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        time?.let { text -> Text(text = text, style = style.statusBarStyle, color = style.statusBarColor) }
        Spacer(modifier = Modifier.weight(1f))
        val look = IconStyle(size = style.statusIconSize, color = style.statusBarColor)
        style.statusIcons.forEach { icon -> Icon(icon = icon, contentDescription = null, style = look) }
    }
}

private fun lookOf(style: AndroidStyle): PhoneLook = PhoneLook(
    width = style.width,
    aspectRatio = style.aspectRatio,
    bodyColor = style.bodyColor,
    bodyBorder = style.bodyBorder,
    bezel = style.bezel,
    cornerRadius = style.cornerRadius,
    screenColor = style.screenColor,
    screenBorder = style.screenBorder,
    cutoutColor = style.cameraColor,
    cutout = Size(width = style.cameraSize, height = style.cameraSize),
    cutoutTop = style.cameraTop,
    buttonColor = style.buttonColor,
    buttonDepth = style.buttonDepth,
    buttons = style.buttons,
)

internal fun defaultAndroidStyle(theme: Theme): AndroidStyle {
    val colors = theme.colors
    return AndroidStyle(
        width = theme.spacing(steps = 70f),
        aspectRatio = ASPECT_RATIO,
        bodyColor = colors.surface.sunken,
        bodyBorder = Border(width = theme.borders.thin, color = colors.stroke.strong),
        bezel = BEZEL,
        cornerRadius = CORNER_RADIUS,
        screenColor = colors.surface.canvas,
        screenBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        cameraColor = colors.stroke.strong,
        cameraSize = CAMERA_SIZE,
        cameraTop = CAMERA_TOP,
        buttonColor = colors.stroke.strong,
        buttonDepth = BUTTON_DEPTH,
        buttons = listOf(
            PhoneButton(edge = PhoneEdge.Right, offset = VOLUME_OFFSET, length = VOLUME_LENGTH),
            PhoneButton(edge = PhoneEdge.Right, offset = POWER_OFFSET, length = POWER_LENGTH),
        ),
        statusBarHeight = theme.spacing(steps = 9f),
        statusBarPadding = theme.spacing(steps = 5f),
        statusBarGap = theme.spacing(steps = 1.5f),
        statusBarColor = colors.content.default,
        statusBarStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        statusIconSize = theme.spacing(steps = 3.5f),
        statusIcons = listOf(Lucide.Signal, Lucide.Wifi, Lucide.BatteryFull),
    )
}
