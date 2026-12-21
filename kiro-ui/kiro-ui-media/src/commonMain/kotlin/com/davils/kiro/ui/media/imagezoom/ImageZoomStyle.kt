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

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look, the motion and the texts of an [ImageZoom].
 *
 * @property shape the shape of the picture in its place.
 * @property border the border of the picture in its place.
 * @property focusRing the ring around the picture in its place while the keyboard is on it.
 * @property enlargedShape the shape of the enlarged picture.
 * @property scrim the color over the page behind the enlarged picture.
 * @property margin the least space between the enlarged picture and the edges of the window.
 * @property motion how the picture moves between its place and its enlarged size.
 * @property enlargeLabel the spoken action of the picture in its place.
 * @property closeLabel the spoken action of the enlarged picture.
 * @property title the spoken title of the layer that shows the enlarged picture.
 * @since 1.0.0
 */
@Immutable
public class ImageZoomStyle(
    public val shape: Shape,
    public val border: Border,
    public val focusRing: Border,
    public val enlargedShape: Shape,
    public val scrim: Color,
    public val margin: Dp,
    public val motion: FiniteAnimationSpec<Float>,
    public val enlargeLabel: String,
    public val closeLabel: String,
    public val title: String,
) {
    /**
     * Returns a copy of this [ImageZoomStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        border: Border = this.border,
        focusRing: Border = this.focusRing,
        enlargedShape: Shape = this.enlargedShape,
        scrim: Color = this.scrim,
        margin: Dp = this.margin,
        motion: FiniteAnimationSpec<Float> = this.motion,
        enlargeLabel: String = this.enlargeLabel,
        closeLabel: String = this.closeLabel,
        title: String = this.title,
    ): ImageZoomStyle = ImageZoomStyle(
        shape = shape,
        border = border,
        focusRing = focusRing,
        enlargedShape = enlargedShape,
        scrim = scrim,
        margin = margin,
        motion = motion,
        enlargeLabel = enlargeLabel,
        closeLabel = closeLabel,
        title = title,
    )

    override fun equals(other: Any?): Boolean = other is ImageZoomStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ImageZoomStyle(" +
        "shape=$shape, " +
        "border=$border, " +
        "focusRing=$focusRing, " +
        "enlargedShape=$enlargedShape, " +
        "scrim=$scrim, " +
        "margin=$margin, " +
        "motion=$motion, " +
        "enlargeLabel=$enlargeLabel, " +
        "closeLabel=$closeLabel, " +
        "title=$title)"

    private fun values(): List<Any?> = listOf(
        shape,
        border,
        focusRing,
        enlargedShape,
        scrim,
        margin,
        motion,
        enlargeLabel,
        closeLabel,
        title,
    )
}
