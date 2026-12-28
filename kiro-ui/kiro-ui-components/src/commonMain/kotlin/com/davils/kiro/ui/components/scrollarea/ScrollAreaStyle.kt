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

package com.davils.kiro.ui.components.scrollarea

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * How a [ScrollArea] and a [LazyScrollArea] look: the size of their scrollbars, the shape and colors of the thumb and
 * the ring around an area with the focus.
 *
 * @property thickness the space a scrollbar takes across its direction, inset included.
 * @property inset the space between the thumb and the edges of its scrollbar.
 * @property isOverlaid whether the scrollbar lies over the content instead of taking its own space beside it.
 * @property isContained whether the wheel stops at the end of an area that scrolls up and down instead of scrolling
 * what lies around it.
 * @property thumbShape the shape of the thumb.
 * @property thumbColor the color of the thumb.
 * @property thumbHoverColor the color of the thumb while the pointer is on it.
 * @property minimalThumbLength the shortest length of the thumb, however long the content is.
 * @property hoverDurationMillis the duration in milliseconds of the change between the two colors of the thumb.
 * @property keyStep how far an arrow key scrolls an area that is a stop of the Tab key.
 * @property focusShape the shape of the ring around an area that holds the focus of the keyboard.
 * @property focusRing the ring around an area that holds the focus of the keyboard.
 * @since 1.0.0
 */
@Immutable
public class ScrollAreaStyle(
    public val thickness: Dp,
    public val inset: Dp,
    public val isOverlaid: Boolean,
    public val isContained: Boolean,
    public val thumbShape: Shape,
    public val thumbColor: Color,
    public val thumbHoverColor: Color,
    public val minimalThumbLength: Dp,
    public val hoverDurationMillis: Int,
    public val keyStep: Dp,
    public val focusShape: Shape,
    public val focusRing: Border,
) {
    /**
     * Returns a copy of this [ScrollAreaStyle] with the given values replaced and every other value kept.
     *
     * @param thickness the new value of [thickness].
     * @param inset the new value of [inset].
     * @param isOverlaid the new value of [isOverlaid].
     * @param isContained the new value of [isContained].
     * @param thumbShape the new value of [thumbShape].
     * @param thumbColor the new value of [thumbColor].
     * @param thumbHoverColor the new value of [thumbHoverColor].
     * @param minimalThumbLength the new value of [minimalThumbLength].
     * @param hoverDurationMillis the new value of [hoverDurationMillis].
     * @param keyStep the new value of [keyStep].
     * @param focusShape the new value of [focusShape].
     * @param focusRing the new value of [focusRing].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        thickness: Dp = this.thickness,
        inset: Dp = this.inset,
        isOverlaid: Boolean = this.isOverlaid,
        isContained: Boolean = this.isContained,
        thumbShape: Shape = this.thumbShape,
        thumbColor: Color = this.thumbColor,
        thumbHoverColor: Color = this.thumbHoverColor,
        minimalThumbLength: Dp = this.minimalThumbLength,
        hoverDurationMillis: Int = this.hoverDurationMillis,
        keyStep: Dp = this.keyStep,
        focusShape: Shape = this.focusShape,
        focusRing: Border = this.focusRing,
    ): ScrollAreaStyle = ScrollAreaStyle(
        thickness = thickness,
        inset = inset,
        isOverlaid = isOverlaid,
        isContained = isContained,
        thumbShape = thumbShape,
        thumbColor = thumbColor,
        thumbHoverColor = thumbHoverColor,
        minimalThumbLength = minimalThumbLength,
        hoverDurationMillis = hoverDurationMillis,
        keyStep = keyStep,
        focusShape = focusShape,
        focusRing = focusRing,
    )

    override fun equals(other: Any?): Boolean = other is ScrollAreaStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ScrollAreaStyle(" +
        "thickness=$thickness, " +
        "inset=$inset, " +
        "isOverlaid=$isOverlaid, " +
        "isContained=$isContained, " +
        "thumbShape=$thumbShape, " +
        "thumbColor=$thumbColor, " +
        "thumbHoverColor=$thumbHoverColor, " +
        "minimalThumbLength=$minimalThumbLength, " +
        "hoverDurationMillis=$hoverDurationMillis, " +
        "keyStep=$keyStep, " +
        "focusShape=$focusShape, " +
        "focusRing=$focusRing)"

    private fun values(): List<Any?> = listOf(
        thickness,
        inset,
        isOverlaid,
        isContained,
        thumbShape,
        thumbColor,
        thumbHoverColor,
        minimalThumbLength,
        hoverDurationMillis,
        keyStep,
        focusShape,
        focusRing,
    )
}
