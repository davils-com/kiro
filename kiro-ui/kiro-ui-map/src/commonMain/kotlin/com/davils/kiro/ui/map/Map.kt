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

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.LocateFixed
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Minus
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.map.texts.MapTexts
import kotlinx.coroutines.launch
import kotlin.math.floor

private const val TILE_STEPS: Float = 64f
private const val MARKER_STEPS: Float = 6f
private const val POPUP_STEPS: Float = 3f
private const val ROUTE_STEPS: Float = 1f
private const val INSET_STEPS: Float = 3f
private const val GAP_STEPS: Float = 1f
private const val KEY_STEPS: Float = 16f
private const val ZOOM_STEP: Float = 1f
private const val WHEEL_STEP: Float = 0.5f

/**
 * An interactive map: a person moves it by dragging and by the arrow keys, and zooms it by the wheel, a pinch, the
 * plus and minus keys and the buttons of its controls; markers, popups and routes stand on it in [content].
 *
 * The tiles come from [tiles], which the application fills; the module loads nothing, and by default the map shows a
 * flat grid. A screen reader hears the name of the map and its zoom level and can zoom by its actions; markers are
 * buttons of their own. A zoom by a button or a key follows the motion of the style and is at once while the theme
 * asks for reduced motion.
 *
 * @param state the place and the zoom of the map.
 * @param modifier the modifier of the map, which fills the size it is given.
 * @param tiles where the tiles come from.
 * @param style the look, the controls, the motion and the texts of the map.
 * @param onLocate called by the button that shows the location of the person, or `null` for no such button.
 * @param attribution the credit of the tiles at the bottom end, such as a copyright, or `null` for none.
 * @param content the markers, routes and other content on the map.
 * @since 1.0.0
 */
@Composable
public fun Map(
    state: MapState,
    modifier: Modifier = Modifier,
    tiles: MapTileSource = MapTileSource.None,
    style: MapStyle = mapStyle(),
    onLocate: (() -> Unit)? = null,
    attribution: (@Composable () -> Unit)? = null,
    content: @Composable MapScope.() -> Unit = {},
) {
    val view = remember(state, style) { MapView(state = state, style = style) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val source = remember { MutableInteractionSource() }
    val level by remember(state) { derivedStateOf { floor(state.zoom).toInt() } }
    val zoom: (Double) -> Unit = { levels ->
        scope.launch { state.animateZoomBy(levels = levels, spec = style.zoomMotion) }
    }
    val described = Modifier.semantics {
        contentDescription = style.label
        stateDescription = style.zoomState(level)
        isTraversalGroup = true
        customActions = listOf(
            CustomAccessibilityAction(label = style.zoomInLabel) { true.also { zoom(style.zoomStep.toDouble()) } },
            CustomAccessibilityAction(label = style.zoomOutLabel) { true.also { zoom(-style.zoomStep.toDouble()) } },
        )
    }
    val moving = Modifier
        .pointerInput(view) { dragAndPinch(view) }
        .pointerInput(view) { wheel(view) }
        .onKeyEvent { event -> density.handleKey(event = event, view = view, onZoom = zoom) }
    val tiled = Modifier.clipToBounds().mapTiles(view = view, tiles = tiles)
    val surface = modifier.then(tiled).then(moving)
    val focused = Modifier
        .focusAnchor()
        .focusable(interactionSource = source)
        .focusOutline(source = source, shape = RectangleShape)
    CompositionLocalProvider(LocalMapView provides view) {
        Box(modifier = surface.then(focused).then(described)) {
            MapContent(view = view, content = content)
            val corner = Modifier.align(Alignment.TopEnd).padding(style.controlInset)
            MapControls(style = style, onZoom = zoom, onLocate = onLocate, modifier = corner)
            if (attribution != null) {
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(style.controlInset)) { attribution() }
            }
        }
    }
}

internal fun defaultMapStyle(theme: Theme): MapStyle {
    val colors = theme.colors
    val motion = theme.motion
    val texts = MapTexts.control
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val zoomDuration = motion.durations.medium
    val zoomMillis = zoomDuration.inWholeMilliseconds.toInt()
    return MapStyle(
        tileSize = theme.spacing(steps = TILE_STEPS),
        background = colors.surface.sunken,
        gridColor = colors.stroke.default,
        gridWidth = theme.borders.thin,
        markerSize = theme.spacing(steps = MARKER_STEPS),
        markerTarget = theme.sizes.md.height,
        markerColor = colors.accent.solid,
        markerRing = Border(width = theme.borders.thick, color = colors.surface.raised),
        popupColor = colors.surface.overlay,
        popupBorder = Border(width = theme.borders.thin, color = colors.stroke.default),
        popupShape = theme.radii.shape(theme.radii.lg),
        popupPadding = PaddingValues(all = theme.spacing(steps = POPUP_STEPS)),
        popupGap = theme.spacing(steps = GAP_STEPS),
        routeColor = colors.accent.solid,
        routeWidth = theme.spacing(steps = ROUTE_STEPS),
        controlInset = theme.spacing(steps = INSET_STEPS),
        controlGap = theme.spacing(steps = GAP_STEPS),
        button = buttons.resolve(theme = theme, variant = ButtonVariant.Outline, size = ButtonSize.IconSm),
        zoomInIcon = Lucide.Plus,
        zoomOutIcon = Lucide.Minus,
        locateIcon = Lucide.LocateFixed,
        keyStep = theme.spacing(steps = KEY_STEPS),
        zoomStep = ZOOM_STEP,
        wheelStep = WHEEL_STEP,
        zoomMotion = snap<Float>().takeIf { motion.isReduced }
            ?: tween(durationMillis = zoomMillis, easing = motion.easings.standard),
        label = MapTexts.map.label.text(theme.formats),
        zoomInLabel = texts.zoomIn.text(theme.formats),
        zoomOutLabel = texts.zoomOut.text(theme.formats),
        locateLabel = texts.locate.text(theme.formats),
        zoomState = ZoomStateTexts(theme.formats)::zoomState,
    )
}
