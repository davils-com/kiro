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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look, the steps and the texts of an [ImageCropper].
 *
 * @property shape the shape of the cropper.
 * @property container the color behind the picture where it does not fill the cropper.
 * @property border the border of the cropper.
 * @property scrim the color over the parts of the picture outside the crop area.
 * @property frame the line around the crop area.
 * @property guides how many lines divide the crop area in each direction, `2` for thirds and `0` for none.
 * @property guideColor the color of the lines that divide the crop area.
 * @property guideWidth the width of the lines that divide the crop area.
 * @property handleSize the size of the square at each corner of the crop area.
 * @property handleShape the shape of the squares at the corners.
 * @property handleColor the color of the squares at the corners.
 * @property handleBorder the border of the squares at the corners.
 * @property touchSize the size of the region around a corner that takes a drag to resize the crop area.
 * @property minSize the least width and height of the crop area.
 * @property focusRing the ring around the crop area while the keyboard is on it.
 * @property step how far an arrow key moves the crop area and how much plus and minus resize it, as a fraction of the
 * picture.
 * @property largeStep the step with shift held.
 * @property disabledAlpha the alpha of a disabled cropper.
 * @property label the spoken name of the crop area.
 * @property valueText the spoken place and size of the crop area, from whole percent of the picture.
 * @property moveLeftLabel the spoken action that moves the crop area to the left.
 * @property moveRightLabel the spoken action that moves the crop area to the right.
 * @property moveUpLabel the spoken action that moves the crop area up.
 * @property moveDownLabel the spoken action that moves the crop area down.
 * @property enlargeLabel the spoken action that makes the crop area larger.
 * @property reduceLabel the spoken action that makes the crop area smaller.
 * @since 1.0.0
 */
@Immutable
public class ImageCropperStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val scrim: Color,
    public val frame: Border,
    public val guides: Int,
    public val guideColor: Color,
    public val guideWidth: Dp,
    public val handleSize: Dp,
    public val handleShape: Shape,
    public val handleColor: Color,
    public val handleBorder: Border,
    public val touchSize: Dp,
    public val minSize: Dp,
    public val focusRing: Border,
    public val step: Float,
    public val largeStep: Float,
    public val disabledAlpha: Float,
    public val label: String,
    public val valueText: (left: Int, top: Int, width: Int, height: Int) -> String,
    public val moveLeftLabel: String,
    public val moveRightLabel: String,
    public val moveUpLabel: String,
    public val moveDownLabel: String,
    public val enlargeLabel: String,
    public val reduceLabel: String,
) {
    /**
     * Returns a copy of this [ImageCropperStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        scrim: Color = this.scrim,
        frame: Border = this.frame,
        guides: Int = this.guides,
        guideColor: Color = this.guideColor,
        guideWidth: Dp = this.guideWidth,
        handleSize: Dp = this.handleSize,
        handleShape: Shape = this.handleShape,
        handleColor: Color = this.handleColor,
        handleBorder: Border = this.handleBorder,
        touchSize: Dp = this.touchSize,
        minSize: Dp = this.minSize,
        focusRing: Border = this.focusRing,
        step: Float = this.step,
        largeStep: Float = this.largeStep,
        disabledAlpha: Float = this.disabledAlpha,
        label: String = this.label,
        valueText: (left: Int, top: Int, width: Int, height: Int) -> String = this.valueText,
        moveLeftLabel: String = this.moveLeftLabel,
        moveRightLabel: String = this.moveRightLabel,
        moveUpLabel: String = this.moveUpLabel,
        moveDownLabel: String = this.moveDownLabel,
        enlargeLabel: String = this.enlargeLabel,
        reduceLabel: String = this.reduceLabel,
    ): ImageCropperStyle = ImageCropperStyle(
        shape = shape,
        container = container,
        border = border,
        scrim = scrim,
        frame = frame,
        guides = guides,
        guideColor = guideColor,
        guideWidth = guideWidth,
        handleSize = handleSize,
        handleShape = handleShape,
        handleColor = handleColor,
        handleBorder = handleBorder,
        touchSize = touchSize,
        minSize = minSize,
        focusRing = focusRing,
        step = step,
        largeStep = largeStep,
        disabledAlpha = disabledAlpha,
        label = label,
        valueText = valueText,
        moveLeftLabel = moveLeftLabel,
        moveRightLabel = moveRightLabel,
        moveUpLabel = moveUpLabel,
        moveDownLabel = moveDownLabel,
        enlargeLabel = enlargeLabel,
        reduceLabel = reduceLabel,
    )

    override fun equals(other: Any?): Boolean = other is ImageCropperStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ImageCropperStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "scrim=$scrim, " +
        "frame=$frame, " +
        "guides=$guides, " +
        "guideColor=$guideColor, " +
        "guideWidth=$guideWidth, " +
        "handleSize=$handleSize, " +
        "handleShape=$handleShape, " +
        "handleColor=$handleColor, " +
        "handleBorder=$handleBorder, " +
        "touchSize=$touchSize, " +
        "minSize=$minSize, " +
        "focusRing=$focusRing, " +
        "step=$step, " +
        "largeStep=$largeStep, " +
        "disabledAlpha=$disabledAlpha, " +
        "label=$label, " +
        "valueText=$valueText, " +
        "moveLeftLabel=$moveLeftLabel, " +
        "moveRightLabel=$moveRightLabel, " +
        "moveUpLabel=$moveUpLabel, " +
        "moveDownLabel=$moveDownLabel, " +
        "enlargeLabel=$enlargeLabel, " +
        "reduceLabel=$reduceLabel)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        scrim,
        frame,
        guides,
        guideColor,
        guideWidth,
        handleSize,
        handleShape,
        handleColor,
        handleBorder,
        touchSize,
        minSize,
        focusRing,
        step,
        largeStep,
        disabledAlpha,
        label,
        valueText,
        moveLeftLabel,
        moveRightLabel,
        moveUpLabel,
        moveDownLabel,
        enlargeLabel,
        reduceLabel,
    )
}
