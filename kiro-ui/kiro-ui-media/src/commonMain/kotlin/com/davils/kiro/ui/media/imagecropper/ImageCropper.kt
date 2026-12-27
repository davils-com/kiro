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

package com.davils.kiro.ui.media.imagecropper

import androidx.compose.foundation.Image
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.texts.MediaTexts
import kotlin.math.roundToInt

private const val STEP: Float = 0.01f
private const val LARGE_STEP: Float = 0.1f
private const val THIRDS: Int = 2
private const val PERCENT: Float = 100f
private const val SCRIM_ALPHA: Float = 0.6f

/**
 * A picture with a crop area on it that is moved by dragging it and resized by dragging one of its corners, or with
 * the keyboard: the arrow keys move it, plus and minus resize it and shift makes the steps larger.
 *
 * The crop area is a [Rect] in fractions of the picture, from `0` at its left and top edge to `1` at its right and
 * bottom edge, so it stays the same whatever size the picture is shown in; the caller crops the picture with it. The
 * cropper shows the whole picture and covers the parts outside the crop area with the scrim of the style. With an
 * aspect ratio the crop area is shown and changed in that ratio. A screen reader hears its place and size and finds the
 * moves and resizes as actions.
 *
 * @param painter the picture.
 * @param value the crop area in fractions of the picture.
 * @param onValueChange called with the crop area the cropper is asked to show.
 * @param modifier the modifier of the cropper, such as its size.
 * @param aspectRatio the ratio of the width to the height of the crop area in pixels of the picture, or `null` for any.
 * @param contentDescription what the picture shows, for a screen reader, or `null` when its surroundings say it.
 * @param enabled whether the crop area can be moved and resized.
 * @param style the look, the steps and the texts of the cropper.
 * @since 1.0.0
 */
@Composable
public fun ImageCropper(
    painter: Painter,
    value: Rect,
    onValueChange: (Rect) -> Unit,
    modifier: Modifier = Modifier,
    aspectRatio: Float? = null,
    contentDescription: String? = null,
    enabled: Boolean = true,
    style: ImageCropperStyle = imageCropperStyle(),
) {
    var area by remember { mutableStateOf(Size.Zero) }
    val picture = pictureIn(area = area, intrinsic = painter.intrinsicSize)
    val least = with(LocalDensity.current) { style.minSize.toPx() }
    val geometry = CropGeometry(
        ratio = fractionRatio(aspectRatio = aspectRatio, picture = picture),
        least = Size(
            width = (least / picture.width).takeIf { picture.width > 0f }?.coerceAtMost(1f) ?: 0f,
            height = (least / picture.height).takeIf { picture.height > 0f }?.coerceAtMost(1f) ?: 0f,
        ),
    )
    val shown = geometry.fitted(value)
    val latest by rememberUpdatedState(shown)
    val change by rememberUpdatedState(onValueChange)
    val tools by rememberUpdatedState(geometry)
    val frame by rememberUpdatedState(picture)
    val source = remember { MutableInteractionSource() }
    val isFocused by source.collectIsFocusVisibleAsState()
    val keys = CropKeys(geometry = geometry, step = style.step, largeStep = style.largeStep)
    val faded = Modifier.alpha(style.disabledAlpha.takeIf { !enabled } ?: 1f)
    val container = Modifier
        .then(faded)
        .clip(style.shape)
        .surface(shape = style.shape, color = style.container, border = style.border)
        .onSizeChanged { size -> area = size.toSize() }
    val dragging = Modifier.pointerInput(enabled) {
        if (enabled) {
            awaitCrops(
                latest = { latest },
                picture = { frame },
                geometry = { tools },
                style = style,
            ) { next -> change(next) }
        }
    }
    Box(modifier = modifier.then(container)) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Fit,
        )
        val overlay = Modifier
            .matchParentSize()
            .cropOverlay(area = { pixelsOf(rect = latest, picture = frame) }, style = style, isFocused = { isFocused })
            .then(dragging)
            .then(controls(rect = shown, keys = keys, enabled = enabled, style = style, onValueChange = onValueChange))
            .focusAnchor()
            .focusable(enabled = enabled, interactionSource = source)
        Box(modifier = overlay)
    }
}

private fun controls(
    rect: Rect,
    keys: CropKeys,
    enabled: Boolean,
    style: ImageCropperStyle,
    onValueChange: (Rect) -> Unit,
): Modifier {
    val keyboard = Modifier.onKeyEvent { event ->
        val isPressed = enabled && event.type == KeyEventType.KeyDown && !event.isChord
        val next = keys.next(rect = rect, key = event.key, isShifted = event.isShiftPressed)?.takeIf { isPressed }
        next?.let(onValueChange)
        next != null
    }
    val spoken = Modifier.semantics {
        contentDescription = style.label
        stateDescription = spokenValue(rect = rect, style = style)
        val actions = actionsOf(rect = rect, keys = keys, style = style, onValueChange = onValueChange)
        customActions = actions.takeIf { enabled }.orEmpty()
    }
    return keyboard.then(spoken)
}

private fun spokenValue(rect: Rect, style: ImageCropperStyle): String = style.valueText(
    (rect.left * PERCENT).roundToInt(),
    (rect.top * PERCENT).roundToInt(),
    (rect.width * PERCENT).roundToInt(),
    (rect.height * PERCENT).roundToInt(),
)

private fun actionsOf(
    rect: Rect,
    keys: CropKeys,
    style: ImageCropperStyle,
    onValueChange: (Rect) -> Unit,
): List<CustomAccessibilityAction> = listOf(
    style.moveLeftLabel to Key.DirectionLeft,
    style.moveRightLabel to Key.DirectionRight,
    style.moveUpLabel to Key.DirectionUp,
    style.moveDownLabel to Key.DirectionDown,
    style.enlargeLabel to Key.Plus,
    style.reduceLabel to Key.Minus,
).map { [label, key] ->
    CustomAccessibilityAction(label = label) {
        val next = keys.next(rect = rect, key = key, isShifted = false)
        next?.let(onValueChange)
        next != null
    }
}

private fun pixelsOf(rect: Rect, picture: Rect): Rect = Rect(
    left = picture.left + rect.left * picture.width,
    top = picture.top + rect.top * picture.height,
    right = picture.left + rect.right * picture.width,
    bottom = picture.top + rect.bottom * picture.height,
)

private fun fractionOf(point: Offset, picture: Rect): Offset = Offset(
    x = ((point.x - picture.left) / picture.width).coerceIn(minimumValue = 0f, maximumValue = 1f),
    y = ((point.y - picture.top) / picture.height).coerceIn(minimumValue = 0f, maximumValue = 1f),
)

private suspend fun PointerInputScope.awaitCrops(
    latest: () -> Rect,
    picture: () -> Rect,
    geometry: () -> CropGeometry,
    style: ImageCropperStyle,
    onCrop: (Rect) -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown()
        val start = latest()
        val frame = picture()
        val pixels = pixelsOf(rect = start, picture = frame)
        val corner = CropCorner.near(point = down.position, rect = pixels, reach = style.touchSize.toPx() / 2f)
        val isTaken = (corner != null || pixels.contains(down.position)) && frame.width > 0f && frame.height > 0f
        val slop = awaitTouchSlopOrCancellation(pointerId = down.id) { change, _ -> change.consume() }
            ?.takeIf { isTaken }
        if (slop != null) {
            drag(pointerId = slop.id) { change ->
                change.consume()
                val travelled = change.position - down.position
                val delta = Offset(x = travelled.x / frame.width, y = travelled.y / frame.height)
                val point = fractionOf(point = change.position, picture = frame)
                val resized = corner?.let { held -> geometry().resized(rect = start, corner = held, point = point) }
                onCrop(resized ?: geometry().moved(rect = start, delta = delta))
            }
        }
    }
}

internal fun defaultImageCropperStyle(theme: Theme): ImageCropperStyle {
    val colors = theme.colors
    val texts = MediaTexts.imageCropper
    return ImageCropperStyle(
        shape = theme.radii.shape(theme.radii.lg),
        container = colors.surface.sunken,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        scrim = colors.scrim.copy(alpha = SCRIM_ALPHA),
        frame = Border(width = theme.borders.thin, color = colors.knob),
        guides = THIRDS,
        guideColor = colors.knob,
        guideWidth = theme.borders.thin,
        handleSize = theme.spacing(steps = 3f),
        handleShape = theme.radii.shape(theme.radii.sm),
        handleColor = colors.knob,
        handleBorder = Border(width = theme.borders.thin, color = colors.stroke.strong),
        touchSize = theme.sizes.md.height,
        minSize = theme.spacing(steps = 8f),
        focusRing = Border(width = theme.borders.thick, color = colors.stroke.focus),
        step = STEP,
        largeStep = LARGE_STEP,
        disabledAlpha = theme.disabledAlpha,
        label = texts.label.text(theme.formats),
        valueText = { left, top, width, height ->
            val message = texts.value(
                left = left.toLong(),
                top = top.toLong(),
                width = width.toLong(),
                height = height.toLong(),
            )
            message.text(theme.formats)
        },
        moveLeftLabel = texts.moveLeft.text(theme.formats),
        moveRightLabel = texts.moveRight.text(theme.formats),
        moveUpLabel = texts.moveUp.text(theme.formats),
        moveDownLabel = texts.moveDown.text(theme.formats),
        enlargeLabel = texts.enlarge.text(theme.formats),
        reduceLabel = texts.reduce.text(theme.formats),
    )
}
