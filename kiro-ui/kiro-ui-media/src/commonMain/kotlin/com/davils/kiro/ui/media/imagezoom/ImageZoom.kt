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

package com.davils.kiro.ui.media.imagezoom

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.motionOf
import com.davils.kiro.ui.media.texts.MediaTexts

/**
 * A picture that opens enlarged over the page when it is clicked or chosen with the keyboard: it grows from its place
 * to the largest size that fits the window and returns there when it closes.
 *
 * While it is open the enlarged picture holds the focus and the layer is a modal pane with the title of the style.
 * A click anywhere, a scroll or escape closes it. The picture keeps its proportions when it is enlarged; the caller
 * loads it.
 *
 * @param painter the picture.
 * @param contentDescription what the picture shows, for a screen reader, or `null` when its surroundings say it.
 * @param modifier the modifier of the picture in its place, such as its size.
 * @param contentScale how the picture fills its place; the enlarged picture always shows all of it.
 * @param style the look, the motion and the texts of the zoom.
 * @since 1.0.0
 */
@Composable
public fun ImageZoom(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    style: ImageZoomStyle = imageZoomStyle(),
) {
    var isOpen by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(Rect.Zero) }
    val source = remember { MutableInteractionSource() }
    val picture = Modifier
        .clip(style.shape)
        .onGloballyPositioned { coordinates -> origin = coordinates.boundsInWindow() }
        .pointerHoverIcon(PointerIcon.Hand)
        .focusAnchor()
        .clickable(
            interactionSource = source,
            indication = null,
            onClickLabel = style.enlargeLabel,
            role = Role.Button,
        ) {
            isOpen = true
        }
    Box(modifier = modifier.then(picture), propagateMinConstraints = true) {
        Image(painter = painter, contentDescription = contentDescription, contentScale = contentScale)
        val edge = Modifier
            .matchParentSize()
            .surface(shape = style.shape, color = Color.Transparent, border = style.border)
            .focusOutline(
                source = source,
                shape = style.shape,
                color = style.focusRing.color,
                width = style.focusRing.width,
            )
        Box(modifier = edge)
    }
    ZoomLayer(
        isOpen = isOpen,
        origin = origin,
        painter = painter,
        contentDescription = contentDescription,
        style = style,
    ) { isOpen = false }
}

internal fun defaultImageZoomStyle(theme: Theme): ImageZoomStyle {
    val colors = theme.colors
    val motion = theme.motion
    val texts = MediaTexts.imageZoom
    return ImageZoomStyle(
        shape = theme.radii.shape(theme.radii.lg),
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        focusRing = Border(width = theme.borders.thick, color = colors.stroke.focus),
        enlargedShape = theme.radii.shape(theme.radii.xl),
        scrim = colors.scrim,
        margin = theme.spacing(steps = 8f),
        motion = motionOf(
            duration = motion.durations.long,
            easing = motion.easings.emphasized,
            isAnimated = !motion.isReduced,
        ),
        enlargeLabel = texts.enlarge.text(theme.formats),
        closeLabel = texts.close.text(theme.formats),
        title = texts.title.text(theme.formats),
    )
}
