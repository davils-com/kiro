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

package com.davils.kiro.ui.map

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look, the controls, the motion and the texts of a [Map].
 *
 * @property tileSize the size of a tile at a whole zoom level.
 * @property background the color of the map where no tile is drawn.
 * @property gridColor the color of the lines of the grid that stands in for a missing tile.
 * @property gridWidth the width of the lines of the grid.
 * @property markerSize the size of the dot of the default marker.
 * @property markerTarget the size of the area of a marker that takes a click or a touch.
 * @property markerColor the color of the dot of the default marker.
 * @property markerRing the ring around the dot of the default marker.
 * @property popupColor the color of the popup of a marker.
 * @property popupBorder the border of the popup of a marker.
 * @property popupShape the shape of the popup of a marker.
 * @property popupPadding the padding inside the popup of a marker.
 * @property popupGap the space between a marker and its popup.
 * @property routeColor the color of a route that names none.
 * @property routeWidth the width of a route that names none.
 * @property controlInset the space between the edge of the map and its controls and attribution.
 * @property controlGap the space between two controls.
 * @property button the style of the buttons of the controls.
 * @property zoomInIcon the icon of the button that zooms in.
 * @property zoomOutIcon the icon of the button that zooms out.
 * @property locateIcon the icon of the button that shows the location of the person.
 * @property keyStep the distance the map moves by for a press of an arrow key.
 * @property zoomStep the zoom levels a button or a key zooms by.
 * @property wheelStep the zoom levels a step of the mouse wheel zooms by.
 * @property zoomMotion the animation of a zoom by a button or a key.
 * @property label the name of the map, for a screen reader.
 * @property zoomInLabel the label of the button that zooms in.
 * @property zoomOutLabel the label of the button that zooms out.
 * @property locateLabel the label of the button that shows the location of the person.
 * @property zoomState what a screen reader hears as the state of the map, from its whole zoom level.
 * @since 1.0.0
 */
@Immutable
public class MapStyle(
    public val tileSize: Dp,
    public val background: Color,
    public val gridColor: Color,
    public val gridWidth: Dp,
    public val markerSize: Dp,
    public val markerTarget: Dp,
    public val markerColor: Color,
    public val markerRing: Border,
    public val popupColor: Color,
    public val popupBorder: Border,
    public val popupShape: Shape,
    public val popupPadding: PaddingValues,
    public val popupGap: Dp,
    public val routeColor: Color,
    public val routeWidth: Dp,
    public val controlInset: Dp,
    public val controlGap: Dp,
    public val button: ButtonStyle,
    public val zoomInIcon: IconGraphic,
    public val zoomOutIcon: IconGraphic,
    public val locateIcon: IconGraphic,
    public val keyStep: Dp,
    public val zoomStep: Float,
    public val wheelStep: Float,
    public val zoomMotion: AnimationSpec<Float>,
    public val label: String,
    public val zoomInLabel: String,
    public val zoomOutLabel: String,
    public val locateLabel: String,
    public val zoomState: (level: Int) -> String,
) {
    /**
     * Returns a copy of this [MapStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        tileSize: Dp = this.tileSize,
        background: Color = this.background,
        gridColor: Color = this.gridColor,
        gridWidth: Dp = this.gridWidth,
        markerSize: Dp = this.markerSize,
        markerTarget: Dp = this.markerTarget,
        markerColor: Color = this.markerColor,
        markerRing: Border = this.markerRing,
        popupColor: Color = this.popupColor,
        popupBorder: Border = this.popupBorder,
        popupShape: Shape = this.popupShape,
        popupPadding: PaddingValues = this.popupPadding,
        popupGap: Dp = this.popupGap,
        routeColor: Color = this.routeColor,
        routeWidth: Dp = this.routeWidth,
        controlInset: Dp = this.controlInset,
        controlGap: Dp = this.controlGap,
        button: ButtonStyle = this.button,
        zoomInIcon: IconGraphic = this.zoomInIcon,
        zoomOutIcon: IconGraphic = this.zoomOutIcon,
        locateIcon: IconGraphic = this.locateIcon,
        keyStep: Dp = this.keyStep,
        zoomStep: Float = this.zoomStep,
        wheelStep: Float = this.wheelStep,
        zoomMotion: AnimationSpec<Float> = this.zoomMotion,
        label: String = this.label,
        zoomInLabel: String = this.zoomInLabel,
        zoomOutLabel: String = this.zoomOutLabel,
        locateLabel: String = this.locateLabel,
        zoomState: (level: Int) -> String = this.zoomState,
    ): MapStyle = MapStyle(
        tileSize = tileSize,
        background = background,
        gridColor = gridColor,
        gridWidth = gridWidth,
        markerSize = markerSize,
        markerTarget = markerTarget,
        markerColor = markerColor,
        markerRing = markerRing,
        popupColor = popupColor,
        popupBorder = popupBorder,
        popupShape = popupShape,
        popupPadding = popupPadding,
        popupGap = popupGap,
        routeColor = routeColor,
        routeWidth = routeWidth,
        controlInset = controlInset,
        controlGap = controlGap,
        button = button,
        zoomInIcon = zoomInIcon,
        zoomOutIcon = zoomOutIcon,
        locateIcon = locateIcon,
        keyStep = keyStep,
        zoomStep = zoomStep,
        wheelStep = wheelStep,
        zoomMotion = zoomMotion,
        label = label,
        zoomInLabel = zoomInLabel,
        zoomOutLabel = zoomOutLabel,
        locateLabel = locateLabel,
        zoomState = zoomState,
    )

    override fun equals(other: Any?): Boolean = other is MapStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "MapStyle(" +
        "tileSize=$tileSize, " +
        "background=$background, " +
        "gridColor=$gridColor, " +
        "gridWidth=$gridWidth, " +
        "markerSize=$markerSize, " +
        "markerTarget=$markerTarget, " +
        "markerColor=$markerColor, " +
        "markerRing=$markerRing, " +
        "popupColor=$popupColor, " +
        "popupBorder=$popupBorder, " +
        "popupShape=$popupShape, " +
        "popupPadding=$popupPadding, " +
        "popupGap=$popupGap, " +
        "routeColor=$routeColor, " +
        "routeWidth=$routeWidth, " +
        "controlInset=$controlInset, " +
        "controlGap=$controlGap, " +
        "button=$button, " +
        "zoomInIcon=$zoomInIcon, " +
        "zoomOutIcon=$zoomOutIcon, " +
        "locateIcon=$locateIcon, " +
        "keyStep=$keyStep, " +
        "zoomStep=$zoomStep, " +
        "wheelStep=$wheelStep, " +
        "zoomMotion=$zoomMotion, " +
        "label=$label, " +
        "zoomInLabel=$zoomInLabel, " +
        "zoomOutLabel=$zoomOutLabel, " +
        "locateLabel=$locateLabel, " +
        "zoomState=$zoomState)"

    private fun values(): List<Any?> = listOf(
        tileSize,
        background,
        gridColor,
        gridWidth,
        markerSize,
        markerTarget,
        markerColor,
        markerRing,
        popupColor,
        popupBorder,
        popupShape,
        popupPadding,
        popupGap,
        routeColor,
        routeWidth,
        controlInset,
        controlGap,
        button,
        zoomInIcon,
        zoomOutIcon,
        locateIcon,
        keyStep,
        zoomStep,
        wheelStep,
        zoomMotion,
        label,
        zoomInLabel,
        zoomOutLabel,
        locateLabel,
        zoomState,
    )
}
