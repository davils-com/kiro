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

package com.davils.kiro.ui.components.colorpicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.davils.kiro.ui.components.dial.DialScale
import com.davils.kiro.ui.components.field.LocalField
import com.davils.kiro.ui.components.field.NamedControl
import com.davils.kiro.ui.components.input.InputStyleKey
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.ringColor
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border

private const val FULL_TURN: Float = 360f
private const val HUE_STOPS: Int = 6
private const val ALPHA_STEP: Float = 0.01f
private const val WIDTH_STEPS: Float = 60f
private const val AREA_STEPS: Float = 40f
private const val GAP_STEPS: Float = 3f
private const val THUMB_STEPS: Float = 4f
private const val BAND_STEPS: Float = 4f
private const val TRACK_THUMB_STEPS: Float = 5f
private const val SWATCH_GAP_STEPS: Float = 2f
private const val LARGE_STEPS: Int = 10
private const val SEPARATOR: String = ", "

/**
 * An editor for a color: an area that sets the saturation and the brightness, a slider for the hue, an optional
 * slider for the opacity, a field for the hexadecimal digits and optional swatches.
 *
 * It is used in a form as it is or inside a popover. Every part is named and takes the keyboard: in the area the
 * arrow keys move the thumb by a hundredth, with Shift by the large step of the style, the Page keys change the
 * brightness by the large step and Home and End give the lowest and the highest saturation; the sliders follow the
 * same keys along their band. The field takes `#RRGGBB`, with [isAlphaAllowed] `#RRGGBBAA`, and the short forms, when
 * Enter is pressed or it loses the focus. A swatch is chosen with a click or with the arrow keys. The color ramps are
 * what the picker shows; everything around them is flat. Inside a field the parts are named after its label.
 *
 * @param value the color.
 * @param onValueChange called with the new color while a thumb moves, while complete digits are typed and when a
 * swatch is chosen.
 * @param modifier the modifier of the picker.
 * @param onValueCommit called with the color once a drag ends, a key changed it, the field took its digits or a
 * swatch was chosen.
 * @param channels the parts of the color that have a field for their number below the field for the digits, or `null`
 * for none; a number outside the range of its part marks the field as invalid and is dropped when it loses the focus,
 * and the arrow keys up and down change it by one, with Shift by the large step of the style.
 * @param swatches the colors offered below the field; none by default.
 * @param isAlphaAllowed whether the opacity can be changed; without it every color is opaque.
 * @param enabled whether the color can be changed.
 * @param style the look, the texts and the keys of the picker.
 * @since 1.0.0
 */
@Composable
public fun ColorPicker(
    value: Color,
    onValueChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    onValueCommit: (Color) -> Unit = {},
    channels: ColorChannels? = null,
    swatches: List<Color> = emptyList(),
    isAlphaAllowed: Boolean = false,
    enabled: Boolean = true,
    style: ColorPickerStyle = colorPickerStyle(),
) {
    val plain = { tinted: Color -> tinted.takeIf { isAlphaAllowed } ?: tinted.copy(alpha = 1f) }
    val shown = plain(value)
    var held by remember { mutableStateOf(HsvColor.of(shown)) }
    val color = held.followed(shown)
    LaunchedEffect(shown) { held = held.followed(shown) }
    val change = { next: HsvColor ->
        held = next
        onValueChange(next.toColor())
    }
    val commit = { onValueCommit(held.toColor()) }
    val hex = remember(isAlphaAllowed) { HexColorText(isAlphaAllowed = isAlphaAllowed) }
    val outer = LocalField.current.bond?.name
    val named = { part: String -> listOfNotNull(outer, part).joinToString(separator = SEPARATOR) }
    Column(
        modifier = modifier.then(
            Modifier
                .width(style.width)
                .alpha(disabledAlphaOf(isDisabled = !enabled, alpha = style.disabledAlpha)),
        ),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        NamedControl(name = named(style.areaLabel)) {
            ColorArea(color = color, onChange = change, onCommit = commit, enabled = enabled, style = style)
        }
        ColorTracks(
            color = color,
            onChange = change,
            onCommit = commit,
            named = named,
            isAlphaAllowed = isAlphaAllowed,
            enabled = enabled,
            style = style,
        )
        ColorDigits(
            color = color,
            onChange = change,
            onCommit = commit,
            text = hex,
            channels = channels?.channels.orEmpty(),
            named = named,
            enabled = enabled,
            style = style,
        )
        if (swatches.isNotEmpty()) {
            ColorSwatches(
                colors = swatches,
                chosen = swatches.indexOfFirst { swatch -> plain(swatch).toArgb() == shown.toArgb() },
                onChoose = { swatch ->
                    change(color.followed(plain(swatch)))
                    commit()
                },
                labelOf = { swatch -> style.swatchLabel(hex.format(swatch)) },
                enabled = enabled,
                style = style,
            )
        }
    }
}

@Composable
private fun ColorTracks(
    color: HsvColor,
    onChange: (HsvColor) -> Unit,
    onCommit: () -> Unit,
    named: (String) -> String,
    isAlphaAllowed: Boolean,
    enabled: Boolean,
    style: ColorPickerStyle,
) {
    NamedControl(name = named(style.hueLabel)) {
        ColorTrack(
            value = color.hue,
            onChange = { hue -> onChange(color.copy(hue = hue)) },
            onCommit = onCommit,
            spec = hueSpec(color = color, style = style),
            enabled = enabled,
            style = style,
        )
    }
    if (isAlphaAllowed) {
        NamedControl(name = named(style.alphaLabel)) {
            ColorTrack(
                value = color.alpha,
                onChange = { alpha -> onChange(color.copy(alpha = alpha)) },
                onCommit = onCommit,
                spec = alphaSpec(color = color, style = style),
                enabled = enabled,
                style = style,
            )
        }
    }
}

@Composable
private fun ColorDigits(
    color: HsvColor,
    onChange: (HsvColor) -> Unit,
    onCommit: () -> Unit,
    text: HexColorText,
    channels: List<ColorChannel>,
    named: (String) -> String,
    enabled: Boolean,
    style: ColorPickerStyle,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(style.gap), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(style.previewSize)
                .colorFill(color = color.toColor(), shape = style.swatchShape, style = style)
                .surface(shape = style.swatchShape, color = Color.Transparent, border = style.swatchBorder),
        )
        NamedControl(name = named(style.hexLabel)) {
            ColorHexField(
                color = color.toColor(),
                onChange = { typed -> onChange(color.followed(typed)) },
                onCommit = onCommit,
                text = text,
                enabled = enabled,
                style = style,
                modifier = Modifier.weight(weight = 1f),
            )
        }
    }
    if (channels.isNotEmpty()) {
        ColorChannelFields(
            channels = channels,
            color = color,
            onChange = onChange,
            onCommit = onCommit,
            named = named,
            enabled = enabled,
            style = style,
        )
    }
}

private fun hueSpec(color: HsvColor, style: ColorPickerStyle): ColorTrackSpec {
    val pure = HsvColor(hue = color.hue, saturation = 1f, value = 1f)
    val stops = List(HUE_STOPS + 1) { index -> pure.copy(hue = index * FULL_TURN / HUE_STOPS) }
    return ColorTrackSpec(
        scale = DialScale(range = 0f..FULL_TURN, step = 1f),
        valueText = style.hueValue(color.hue),
        ramp = stops.map { stop -> stop.toColor() },
        thumbColor = pure.toColor(),
        isCheckered = false,
    )
}

private fun alphaSpec(color: HsvColor, style: ColorPickerStyle): ColorTrackSpec {
    val solid = color.opaque()
    val clear = solid.copy(alpha = 0f)
    return ColorTrackSpec(
        scale = DialScale(range = 0f..1f, step = ALPHA_STEP),
        valueText = style.alphaValue(color.alpha),
        ramp = listOf(clear.toColor(), solid.toColor()),
        thumbColor = solid.toColor(),
        isCheckered = true,
    )
}

internal fun defaultColorPickerStyle(theme: Theme): ColorPickerStyle {
    val inputs = theme.components.resolve(InputStyleKey, theme)
    val text = ColorPickerText(theme.formats)
    val shape = theme.radii.shape(theme.radii.sm)
    val hairline = Border(width = theme.borders.thin, color = theme.colors.stroke.default)
    return ColorPickerStyle(
        width = theme.spacing(steps = WIDTH_STEPS),
        gap = theme.spacing(steps = GAP_STEPS),
        areaHeight = theme.spacing(steps = AREA_STEPS),
        areaShape = theme.radii.shape(theme.radii.md),
        areaBorder = hairline,
        thumbSize = theme.spacing(steps = THUMB_STEPS),
        thumbBorder = Border(width = theme.borders.thick, color = theme.colors.knob),
        thumbOutline = Border(width = theme.borders.thin, color = theme.colors.stroke.strong),
        trackHeight = theme.sizes.xs.height,
        trackThickness = theme.spacing(steps = BAND_STEPS),
        trackThumbSize = theme.spacing(steps = TRACK_THUMB_STEPS),
        ring = Border(width = theme.focusRing.width, color = theme.ringColor()),
        checkerSize = theme.spacing(steps = 1f),
        checkerLight = theme.colors.surface.canvas,
        checkerDark = theme.colors.fill.pressed,
        input = inputs.resolve(theme),
        channelLabelStyle = theme.textStyleOf(size = theme.typography.scale.xs),
        channelLabelColor = theme.colors.content.subtle,
        channelGap = theme.spacing(steps = 1f),
        previewSize = theme.sizes.md.height,
        swatchSize = theme.sizes.xs.height,
        swatchGap = theme.spacing(steps = SWATCH_GAP_STEPS),
        swatchShape = shape,
        swatchBorder = hairline,
        selectedBorder = Border(width = theme.borders.thick, color = theme.colors.content.strong),
        areaLabel = ComponentTexts.colorPicker.area.text(theme.formats),
        hueLabel = ComponentTexts.colorPicker.hue.text(theme.formats),
        alphaLabel = ComponentTexts.colorPicker.alpha.text(theme.formats),
        hexLabel = ComponentTexts.colorPicker.hex.text(theme.formats),
        channelLabel = text::channel,
        areaValue = text::area,
        hueValue = text::hue,
        alphaValue = text::alpha,
        swatchLabel = text::swatch,
        largeSteps = LARGE_STEPS,
        disabledAlpha = theme.disabledAlpha,
    )
}
