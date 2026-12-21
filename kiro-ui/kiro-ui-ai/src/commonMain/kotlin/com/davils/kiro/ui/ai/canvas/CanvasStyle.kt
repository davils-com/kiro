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

package com.davils.kiro.ui.ai.canvas

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.primitive.overlay.PanelStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic
import kotlin.time.Duration

/**
 * The look, the motion and the texts of a [NodeCanvas], its [CanvasControls] and its [CanvasPanel].
 *
 * @property background the color behind the canvas.
 * @property gridColor the color of the dots of the grid.
 * @property gridSpacing the distance between two dots of the grid at the zoom 1.
 * @property gridDotSize the diameter of a dot of the grid.
 * @property nodeContainer the color behind a node.
 * @property nodeBorder the border of a node.
 * @property nodeShape the shape of a node and of its focus outline.
 * @property nodePadding the space around the content of a node.
 * @property nodeTextStyle the text style of the content of a node.
 * @property nodeTextColor the color of the text of the content of a node.
 * @property handleSize the diameter of the handle an edge meets on the side of a node.
 * @property handleColor the color inside a handle.
 * @property handleBorder the border of a handle.
 * @property edgeColor the color of a solid or an animated edge.
 * @property edgeWidth the width of an edge.
 * @property temporaryColor the color of a temporary edge.
 * @property dashLength the length of a dash of a temporary edge.
 * @property dashGap the gap between two dashes of a temporary edge.
 * @property curve the least distance of the control points of an edge from its ends.
 * @property flowColor the color of the dot that travels along an animated edge.
 * @property flowSize the diameter of the dot that travels along an animated edge.
 * @property flowPeriod how long the dot takes from one end of an animated edge to the other.
 * @property isAnimated whether the dots of animated edges travel; when not, they rest in the middle.
 * @property panStep how far an arrow key pans the canvas.
 * @property moveStep how far an arrow key moves a focused node.
 * @property fitPadding the space around the nodes when the canvas fits them into view.
 * @property panel the look of a panel and of the controls on the canvas.
 * @property controlGap the space between two controls.
 * @property control the look of a control.
 * @property zoomInIcon the icon of the control that zooms in.
 * @property zoomOutIcon the icon of the control that zooms out.
 * @property fitIcon the icon of the control that fits the nodes into view.
 * @property resetIcon the icon of the control that resets the view.
 * @property label the name of the canvas, which a screen reader says.
 * @property zoomInLabel the name of the control that zooms in.
 * @property zoomOutLabel the name of the control that zooms out.
 * @property fitLabel the name of the control that fits the nodes into view.
 * @property resetLabel the name of the control that resets the view.
 * @since 1.0.0
 */
@Immutable
public class CanvasStyle(
    public val background: Color,
    public val gridColor: Color,
    public val gridSpacing: Dp,
    public val gridDotSize: Dp,
    public val nodeContainer: Color,
    public val nodeBorder: Border,
    public val nodeShape: Shape,
    public val nodePadding: Dp,
    public val nodeTextStyle: TextStyle,
    public val nodeTextColor: Color,
    public val handleSize: Dp,
    public val handleColor: Color,
    public val handleBorder: Border,
    public val edgeColor: Color,
    public val edgeWidth: Dp,
    public val temporaryColor: Color,
    public val dashLength: Dp,
    public val dashGap: Dp,
    public val curve: Dp,
    public val flowColor: Color,
    public val flowSize: Dp,
    public val flowPeriod: Duration,
    public val isAnimated: Boolean,
    public val panStep: Dp,
    public val moveStep: Dp,
    public val fitPadding: Dp,
    public val panel: PanelStyle,
    public val controlGap: Dp,
    public val control: ButtonStyle,
    public val zoomInIcon: IconGraphic,
    public val zoomOutIcon: IconGraphic,
    public val fitIcon: IconGraphic,
    public val resetIcon: IconGraphic,
    public val label: String,
    public val zoomInLabel: String,
    public val zoomOutLabel: String,
    public val fitLabel: String,
    public val resetLabel: String,
) {
    /**
     * Returns a copy of this [CanvasStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        background: Color = this.background,
        gridColor: Color = this.gridColor,
        gridSpacing: Dp = this.gridSpacing,
        gridDotSize: Dp = this.gridDotSize,
        nodeContainer: Color = this.nodeContainer,
        nodeBorder: Border = this.nodeBorder,
        nodeShape: Shape = this.nodeShape,
        nodePadding: Dp = this.nodePadding,
        nodeTextStyle: TextStyle = this.nodeTextStyle,
        nodeTextColor: Color = this.nodeTextColor,
        handleSize: Dp = this.handleSize,
        handleColor: Color = this.handleColor,
        handleBorder: Border = this.handleBorder,
        edgeColor: Color = this.edgeColor,
        edgeWidth: Dp = this.edgeWidth,
        temporaryColor: Color = this.temporaryColor,
        dashLength: Dp = this.dashLength,
        dashGap: Dp = this.dashGap,
        curve: Dp = this.curve,
        flowColor: Color = this.flowColor,
        flowSize: Dp = this.flowSize,
        flowPeriod: Duration = this.flowPeriod,
        isAnimated: Boolean = this.isAnimated,
        panStep: Dp = this.panStep,
        moveStep: Dp = this.moveStep,
        fitPadding: Dp = this.fitPadding,
        panel: PanelStyle = this.panel,
        controlGap: Dp = this.controlGap,
        control: ButtonStyle = this.control,
        zoomInIcon: IconGraphic = this.zoomInIcon,
        zoomOutIcon: IconGraphic = this.zoomOutIcon,
        fitIcon: IconGraphic = this.fitIcon,
        resetIcon: IconGraphic = this.resetIcon,
        label: String = this.label,
        zoomInLabel: String = this.zoomInLabel,
        zoomOutLabel: String = this.zoomOutLabel,
        fitLabel: String = this.fitLabel,
        resetLabel: String = this.resetLabel,
    ): CanvasStyle = CanvasStyle(
        background = background,
        gridColor = gridColor,
        gridSpacing = gridSpacing,
        gridDotSize = gridDotSize,
        nodeContainer = nodeContainer,
        nodeBorder = nodeBorder,
        nodeShape = nodeShape,
        nodePadding = nodePadding,
        nodeTextStyle = nodeTextStyle,
        nodeTextColor = nodeTextColor,
        handleSize = handleSize,
        handleColor = handleColor,
        handleBorder = handleBorder,
        edgeColor = edgeColor,
        edgeWidth = edgeWidth,
        temporaryColor = temporaryColor,
        dashLength = dashLength,
        dashGap = dashGap,
        curve = curve,
        flowColor = flowColor,
        flowSize = flowSize,
        flowPeriod = flowPeriod,
        isAnimated = isAnimated,
        panStep = panStep,
        moveStep = moveStep,
        fitPadding = fitPadding,
        panel = panel,
        controlGap = controlGap,
        control = control,
        zoomInIcon = zoomInIcon,
        zoomOutIcon = zoomOutIcon,
        fitIcon = fitIcon,
        resetIcon = resetIcon,
        label = label,
        zoomInLabel = zoomInLabel,
        zoomOutLabel = zoomOutLabel,
        fitLabel = fitLabel,
        resetLabel = resetLabel,
    )

    override fun equals(other: Any?): Boolean = other is CanvasStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CanvasStyle(" +
        "background=$background, " +
        "gridColor=$gridColor, " +
        "gridSpacing=$gridSpacing, " +
        "gridDotSize=$gridDotSize, " +
        "nodeContainer=$nodeContainer, " +
        "nodeBorder=$nodeBorder, " +
        "nodeShape=$nodeShape, " +
        "nodePadding=$nodePadding, " +
        "nodeTextStyle=$nodeTextStyle, " +
        "nodeTextColor=$nodeTextColor, " +
        "handleSize=$handleSize, " +
        "handleColor=$handleColor, " +
        "handleBorder=$handleBorder, " +
        "edgeColor=$edgeColor, " +
        "edgeWidth=$edgeWidth, " +
        "temporaryColor=$temporaryColor, " +
        "dashLength=$dashLength, " +
        "dashGap=$dashGap, " +
        "curve=$curve, " +
        "flowColor=$flowColor, " +
        "flowSize=$flowSize, " +
        "flowPeriod=$flowPeriod, " +
        "isAnimated=$isAnimated, " +
        "panStep=$panStep, " +
        "moveStep=$moveStep, " +
        "fitPadding=$fitPadding, " +
        "panel=$panel, " +
        "controlGap=$controlGap, " +
        "control=$control, " +
        "zoomInIcon=$zoomInIcon, " +
        "zoomOutIcon=$zoomOutIcon, " +
        "fitIcon=$fitIcon, " +
        "resetIcon=$resetIcon, " +
        "label=$label, " +
        "zoomInLabel=$zoomInLabel, " +
        "zoomOutLabel=$zoomOutLabel, " +
        "fitLabel=$fitLabel, " +
        "resetLabel=$resetLabel)"

    private fun values(): List<Any?> = listOf(
        background,
        gridColor,
        gridSpacing,
        gridDotSize,
        nodeContainer,
        nodeBorder,
        nodeShape,
        nodePadding,
        nodeTextStyle,
        nodeTextColor,
        handleSize,
        handleColor,
        handleBorder,
        edgeColor,
        edgeWidth,
        temporaryColor,
        dashLength,
        dashGap,
        curve,
        flowColor,
        flowSize,
        flowPeriod,
        isAnimated,
        panStep,
        moveStep,
        fitPadding,
        panel,
        controlGap,
        control,
        zoomInIcon,
        zoomOutIcon,
        fitIcon,
        resetIcon,
        label,
        zoomInLabel,
        zoomOutLabel,
        fitLabel,
        resetLabel,
    )
}
