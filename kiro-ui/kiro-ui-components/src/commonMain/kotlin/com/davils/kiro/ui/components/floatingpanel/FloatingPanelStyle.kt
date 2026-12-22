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

package com.davils.kiro.ui.components.floatingpanel

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.floating.FloatPlacement
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the steps and the texts of a [FloatingPanel].
 *
 * @property panel the surface of the panel: its color, its shape, its ring and its shadow, and the padding around the
 * content.
 * @property textStyle the text style of the content.
 * @property headerHeight the minimum height of the header, which grows with the text.
 * @property headerPadding the space before the title and after the buttons of the header.
 * @property headerGap the space between the title and the buttons of the header.
 * @property headerContainer the color of the header.
 * @property headerBorder the line between the header and the content.
 * @property titleStyle the text style of the title.
 * @property titleColor the color of the title.
 * @property handleShape the shape of the focus outline of the part of the header that moves the panel.
 * @property handlePadding the space between the focus outline of that part and the title.
 * @property handleLabel the spoken label of the part of the header that moves the panel, from the title.
 * @property moveLabel the text of the entry of the header menu that moves the panel to a place, where the start is the
 * left.
 * @property largerLabel the text of the entry of the header menu that makes the panel larger.
 * @property smallerLabel the text of the entry of the header menu that makes the panel smaller.
 * @property controls the look of the buttons of the header.
 * @property controlGap the space between two buttons of the header.
 * @property minimizeIcon the icon of the button that reduces the panel to its header.
 * @property maximizeIcon the icon of the button that lets the panel fill its container.
 * @property restoreIcon the icon of the button that gives the panel its size back.
 * @property closeIcon the icon of the button that closes the panel.
 * @property minimizeLabel the spoken label of the button that reduces the panel to its header.
 * @property maximizeLabel the spoken label of the button that lets the panel fill its container.
 * @property restoreLabel the spoken label of the button that gives the panel its size back.
 * @property closeLabel the spoken label of the button that closes the panel.
 * @property edgeArea the thickness of the areas along the edges that resize the panel when dragged.
 * @property cornerArea the width and height of the areas in the corners that resize the panel when dragged.
 * @property step how far an arrow key moves the panel, and with the Alt key resizes it.
 * @property largeStep how far an arrow key moves or resizes the panel while the Shift key is held.
 * @property minSize the smallest size of the panel, below which its header cannot be used.
 * @property frameAnimation the animation of the position and the size when the panel is minimized, maximized or
 * restored and when the keys move it.
 * @since 1.0.0
 */
@Immutable
public class FloatingPanelStyle(
    public val panel: PanelStyle,
    public val textStyle: TextStyle,
    public val headerHeight: Dp,
    public val headerPadding: Dp,
    public val headerGap: Dp,
    public val headerContainer: Color,
    public val headerBorder: Border,
    public val titleStyle: TextStyle,
    public val titleColor: Color,
    public val handleShape: Shape,
    public val handlePadding: Dp,
    public val handleLabel: (title: String) -> String,
    public val moveLabel: (placement: FloatPlacement) -> String,
    public val largerLabel: String,
    public val smallerLabel: String,
    public val controls: ButtonStyle,
    public val controlGap: Dp,
    public val minimizeIcon: IconGraphic,
    public val maximizeIcon: IconGraphic,
    public val restoreIcon: IconGraphic,
    public val closeIcon: IconGraphic,
    public val minimizeLabel: String,
    public val maximizeLabel: String,
    public val restoreLabel: String,
    public val closeLabel: String,
    public val edgeArea: Dp,
    public val cornerArea: Dp,
    public val step: Dp,
    public val largeStep: Dp,
    public val minSize: DpSize,
    public val frameAnimation: AnimationSpec<Dp>,
) {
    /**
     * Returns a copy of this [FloatingPanelStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        panel: PanelStyle = this.panel,
        textStyle: TextStyle = this.textStyle,
        headerHeight: Dp = this.headerHeight,
        headerPadding: Dp = this.headerPadding,
        headerGap: Dp = this.headerGap,
        headerContainer: Color = this.headerContainer,
        headerBorder: Border = this.headerBorder,
        titleStyle: TextStyle = this.titleStyle,
        titleColor: Color = this.titleColor,
        handleShape: Shape = this.handleShape,
        handlePadding: Dp = this.handlePadding,
        handleLabel: (title: String) -> String = this.handleLabel,
        moveLabel: (placement: FloatPlacement) -> String = this.moveLabel,
        largerLabel: String = this.largerLabel,
        smallerLabel: String = this.smallerLabel,
        controls: ButtonStyle = this.controls,
        controlGap: Dp = this.controlGap,
        minimizeIcon: IconGraphic = this.minimizeIcon,
        maximizeIcon: IconGraphic = this.maximizeIcon,
        restoreIcon: IconGraphic = this.restoreIcon,
        closeIcon: IconGraphic = this.closeIcon,
        minimizeLabel: String = this.minimizeLabel,
        maximizeLabel: String = this.maximizeLabel,
        restoreLabel: String = this.restoreLabel,
        closeLabel: String = this.closeLabel,
        edgeArea: Dp = this.edgeArea,
        cornerArea: Dp = this.cornerArea,
        step: Dp = this.step,
        largeStep: Dp = this.largeStep,
        minSize: DpSize = this.minSize,
        frameAnimation: AnimationSpec<Dp> = this.frameAnimation,
    ): FloatingPanelStyle = FloatingPanelStyle(
        panel = panel,
        textStyle = textStyle,
        headerHeight = headerHeight,
        headerPadding = headerPadding,
        headerGap = headerGap,
        headerContainer = headerContainer,
        headerBorder = headerBorder,
        titleStyle = titleStyle,
        titleColor = titleColor,
        handleShape = handleShape,
        handlePadding = handlePadding,
        handleLabel = handleLabel,
        moveLabel = moveLabel,
        largerLabel = largerLabel,
        smallerLabel = smallerLabel,
        controls = controls,
        controlGap = controlGap,
        minimizeIcon = minimizeIcon,
        maximizeIcon = maximizeIcon,
        restoreIcon = restoreIcon,
        closeIcon = closeIcon,
        minimizeLabel = minimizeLabel,
        maximizeLabel = maximizeLabel,
        restoreLabel = restoreLabel,
        closeLabel = closeLabel,
        edgeArea = edgeArea,
        cornerArea = cornerArea,
        step = step,
        largeStep = largeStep,
        minSize = minSize,
        frameAnimation = frameAnimation,
    )

    override fun equals(other: Any?): Boolean = other is FloatingPanelStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FloatingPanelStyle(" +
        "panel=$panel, " +
        "textStyle=$textStyle, " +
        "headerHeight=$headerHeight, " +
        "headerPadding=$headerPadding, " +
        "headerGap=$headerGap, " +
        "headerContainer=$headerContainer, " +
        "headerBorder=$headerBorder, " +
        "titleStyle=$titleStyle, " +
        "titleColor=$titleColor, " +
        "handleShape=$handleShape, " +
        "handlePadding=$handlePadding, " +
        "handleLabel=$handleLabel, " +
        "moveLabel=$moveLabel, " +
        "largerLabel=$largerLabel, " +
        "smallerLabel=$smallerLabel, " +
        "controls=$controls, " +
        "controlGap=$controlGap, " +
        "minimizeIcon=$minimizeIcon, " +
        "maximizeIcon=$maximizeIcon, " +
        "restoreIcon=$restoreIcon, " +
        "closeIcon=$closeIcon, " +
        "minimizeLabel=$minimizeLabel, " +
        "maximizeLabel=$maximizeLabel, " +
        "restoreLabel=$restoreLabel, " +
        "closeLabel=$closeLabel, " +
        "edgeArea=$edgeArea, " +
        "cornerArea=$cornerArea, " +
        "step=$step, " +
        "largeStep=$largeStep, " +
        "minSize=$minSize, " +
        "frameAnimation=$frameAnimation)"

    private fun values(): List<Any?> = listOf(
        panel,
        textStyle,
        headerHeight,
        headerPadding,
        headerGap,
        headerContainer,
        headerBorder,
        titleStyle,
        titleColor,
        handleShape,
        handlePadding,
        handleLabel,
        moveLabel,
        largerLabel,
        smallerLabel,
        controls,
        controlGap,
        minimizeIcon,
        maximizeIcon,
        restoreIcon,
        closeIcon,
        minimizeLabel,
        maximizeLabel,
        restoreLabel,
        closeLabel,
        edgeArea,
        cornerArea,
        step,
        largeStep,
        minSize,
        frameAnimation,
    )
}
