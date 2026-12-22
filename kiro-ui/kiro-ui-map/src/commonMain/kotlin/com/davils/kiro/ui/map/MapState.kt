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
import androidx.compose.animation.core.animate
import androidx.compose.foundation.MutatorMutex
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.setValue
import kotlin.math.pow

/**
 * The place and the zoom a [Map] shows, which a person changes by dragging, the wheel, a pinch, the keyboard and the
 * controls, and the application by [moveTo] and [zoomBy].
 *
 * The zoom is a level as tiles count them: at zero the whole world is one tile, and every level doubles the scale.
 *
 * @param center the place in the middle of the map at first.
 * @param zoom the zoom level at first.
 * @property minZoom the smallest zoom level a person can reach.
 * @property maxZoom the largest zoom level a person can reach.
 * @since 1.0.0
 */
@Stable
public class MapState(
    center: GeoPoint,
    zoom: Double,
    public val minZoom: Double = 0.0,
    public val maxZoom: Double = DEFAULT_MAX_ZOOM,
) {
    internal var worldX: Double by mutableDoubleStateOf(worldXOf(center.longitude))
        private set

    internal var worldY: Double by mutableDoubleStateOf(worldYOf(center.latitude))
        private set

    /**
     * The zoom level the map shows now.
     *
     * @since 1.0.0
     */
    public var zoom: Double by mutableDoubleStateOf(zoom.coerceIn(minimumValue = minZoom, maximumValue = maxZoom))
        private set

    private val zooming: MutatorMutex = MutatorMutex()

    private var aim: Double? = null

    /**
     * The place in the middle of the map now.
     *
     * @since 1.0.0
     */
    public val center: GeoPoint
        get() = GeoPoint(latitude = latitudeOf(worldY), longitude = longitudeOf(worldX))

    /**
     * Moves the map to [center] at [zoom] at once.
     *
     * @param center the place in the middle of the map.
     * @param zoom the zoom level, kept between [minZoom] and [maxZoom].
     * @since 1.0.0
     */
    public fun moveTo(center: GeoPoint, zoom: Double = this.zoom) {
        worldX = worldXOf(center.longitude).mod(1.0)
        worldY = worldYOf(center.latitude)
        this.zoom = zoom.coerceIn(minimumValue = minZoom, maximumValue = maxZoom)
        aim = null
    }

    /**
     * Zooms the map by [levels] at once, around its middle; a negative number zooms out.
     *
     * @param levels the zoom levels to add, kept so that the zoom stays between [minZoom] and [maxZoom].
     * @since 1.0.0
     */
    public fun zoomBy(levels: Double) {
        zoom = (zoom + levels).coerceIn(minimumValue = minZoom, maximumValue = maxZoom)
        aim = null
    }

    internal suspend fun animateZoomBy(levels: Double, spec: AnimationSpec<Float>) {
        val target = ((aim ?: zoom) + levels).coerceIn(minimumValue = minZoom, maximumValue = maxZoom)
        aim = target
        zooming.mutate {
            aim = target
            animate(initialValue = zoom.toFloat(), targetValue = target.toFloat(), animationSpec = spec) { value, _ ->
                if (aim == target) zoom = value.toDouble()
            }
            if (aim == target) aim = null
        }
    }

    internal fun panBy(x: Float, y: Float, tileSize: Float) {
        val scale = tileSize * 2.0.pow(zoom)
        worldX = (worldX - x / scale).mod(1.0)
        worldY = (worldY - y / scale).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
    }

    internal fun zoomAround(levels: Double, fromMiddleX: Float, fromMiddleY: Float, tileSize: Float) {
        val before = tileSize * 2.0.pow(zoom)
        zoomBy(levels)
        val after = tileSize * 2.0.pow(zoom)
        val shift = 1.0 / before - 1.0 / after
        worldX = (worldX + fromMiddleX * shift).mod(1.0)
        worldY = (worldY + fromMiddleY * shift).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
    }

    override fun toString(): String = "MapState(center=$center, zoom=$zoom)"

    /**
     * Holds the limits of a [MapState].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The largest zoom level by default, that of the streets of a city.
         *
         * @since 1.0.0
         */
        public const val DEFAULT_MAX_ZOOM: Double = 19.0
    }
}
