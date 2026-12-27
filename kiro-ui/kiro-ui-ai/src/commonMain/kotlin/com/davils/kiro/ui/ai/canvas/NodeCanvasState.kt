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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize

private const val MIN_ZOOM: Float = 0.25f
private const val MAX_ZOOM: Float = 4f
private const val ZOOM_STEP: Float = 1.25f

/**
 * The view of a [NodeCanvas]: how far it is panned and zoomed. The nodes and their positions stay with the caller.
 *
 * The canvas, its [CanvasControls], the pointer and the keyboard change the view through this state; the caller can
 * change it too, for example to fit the nodes into view after loading them.
 *
 * @param minZoom the least zoom.
 * @param maxZoom the most zoom.
 * @param zoomStep the factor one step of zooming in multiplies the zoom by.
 * @since 1.0.0
 */
@Stable
public class NodeCanvasState(
    public val minZoom: Float = MIN_ZOOM,
    public val maxZoom: Float = MAX_ZOOM,
    public val zoomStep: Float = ZOOM_STEP,
) {
    private var camera by mutableStateOf(Camera(pan = Offset.Zero, zoom = 1f, minZoom = minZoom, maxZoom = maxZoom))
    internal var viewport: IntSize by mutableStateOf(IntSize.Zero)
    internal var fitPadding: Float = 0f
    private val measured: MutableMap<String, NodeSize> = mutableStateMapOf()
    internal var positions: Map<String, Offset> = emptyMap()

    /**
     * How far the canvas is panned, in pixels on the screen.
     *
     * @since 1.0.0
     */
    public val pan: Offset get() = camera.pan

    /**
     * How far the canvas is zoomed; 1 shows the nodes at their size.
     *
     * @since 1.0.0
     */
    public val zoom: Float get() = camera.zoom

    /**
     * Pans the canvas by [delta] pixels on the screen; a distance that is not finite changes nothing.
     *
     * @param delta the distance to pan by.
     * @since 1.0.0
     */
    public fun panBy(delta: Offset) {
        camera = camera.panBy(delta)
    }

    /**
     * Multiplies the zoom by [factor] within [minZoom] and [maxZoom], keeping the point [focus] of the screen in place.
     * A factor or a point that is not finite changes nothing.
     *
     * @param factor the factor to multiply the zoom by.
     * @param focus the point of the canvas that stays, by default its middle.
     * @since 1.0.0
     */
    public fun zoomBy(factor: Float, focus: Offset = middle()) {
        camera = camera.zoomAt(factor = factor, focus = focus)
    }

    /**
     * Zooms in by one [zoomStep] around the middle of the canvas.
     *
     * @since 1.0.0
     */
    public fun zoomIn() {
        zoomBy(factor = zoomStep)
    }

    /**
     * Zooms out by one [zoomStep] around the middle of the canvas.
     *
     * @since 1.0.0
     */
    public fun zoomOut() {
        zoomBy(factor = 1f / zoomStep)
    }

    /**
     * Pans and zooms so that every node shows in the canvas; does nothing before the canvas was laid out.
     *
     * @since 1.0.0
     */
    public fun fit() {
        val size = Size(width = viewport.width.toFloat(), height = viewport.height.toFloat())
        val bounds = boundsOf(positions = positions, sizes = measured.mapValues { (_, found) -> found.size })
        camera = camera.fit(bounds = bounds, viewport = size, padding = fitPadding)
    }

    /**
     * Goes back to no pan and the zoom 1.
     *
     * @since 1.0.0
     */
    public fun reset() {
        camera = camera.reset()
    }

    internal fun sizeOf(id: String): IntSize? = measured[id]?.size

    internal fun measure(id: String, owner: Any, size: IntSize) {
        measured[id] = NodeSize(owner = owner, size = size)
    }

    internal fun forget(id: String, owner: Any) {
        if (measured[id]?.owner === owner) measured.remove(id)
    }

    internal fun toScreen(world: Offset): Offset = camera.toScreen(world)

    private fun middle(): Offset = Offset(x = viewport.width / 2f, y = viewport.height / 2f)
}

/**
 * Remembers a [NodeCanvasState] with no pan and the zoom 1.
 *
 * @param minZoom the least zoom.
 * @param maxZoom the most zoom.
 * @param zoomStep the factor one step of zooming in multiplies the zoom by.
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberNodeCanvasState(
    minZoom: Float = MIN_ZOOM,
    maxZoom: Float = MAX_ZOOM,
    zoomStep: Float = ZOOM_STEP,
): NodeCanvasState = remember(key1 = minZoom, key2 = maxZoom, key3 = zoomStep) {
    NodeCanvasState(minZoom = minZoom, maxZoom = maxZoom, zoomStep = zoomStep)
}
