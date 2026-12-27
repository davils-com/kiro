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
 * @param center the place in the middle of the map at first; one with a coordinate that is no finite number counts as
 *   the place where the equator meets the prime meridian.
 * @param zoom the zoom level at first; one that is no finite number counts as [minZoom].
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
    internal var worldX: Double by mutableDoubleStateOf(worldXOf(center.known().longitude))
        private set

    internal var worldY: Double by mutableDoubleStateOf(worldYOf(center.known().latitude))
        private set

    /**
     * The zoom level the map shows now.
     *
     * @since 1.0.0
     */
    public var zoom: Double by mutableDoubleStateOf(limited(zoom) ?: minZoom)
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
     * Moves the map to [center] at [zoom] at once. A place or a zoom that is no finite number changes nothing.
     *
     * @param center the place in the middle of the map.
     * @param zoom the zoom level, kept between [minZoom] and [maxZoom].
     * @since 1.0.0
     */
    public fun moveTo(center: GeoPoint, zoom: Double = this.zoom) {
        val place = center.takeIf(GeoPoint::isPlace) ?: this.center
        worldX = worldXOf(place.longitude).mod(1.0)
        worldY = worldYOf(place.latitude)
        this.zoom = limited(zoom) ?: this.zoom
        aim = null
    }

    /**
     * Zooms the map by [levels] at once, around its middle; a negative number zooms out, and one that is not finite
     * changes nothing.
     *
     * @param levels the zoom levels to add, kept so that the zoom stays between [minZoom] and [maxZoom].
     * @since 1.0.0
     */
    public fun zoomBy(levels: Double) {
        zoom = limited(zoom + levels) ?: zoom
        aim = null
    }

    internal suspend fun animateZoomBy(levels: Double, spec: AnimationSpec<Float>) {
        val target = limited((aim ?: zoom) + levels) ?: zoom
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
        shift(x = -x / scale, y = -y / scale)
    }

    internal fun zoomAround(levels: Double, fromMiddleX: Float, fromMiddleY: Float, tileSize: Float) {
        val before = tileSize * 2.0.pow(zoom)
        zoomBy(levels)
        val after = tileSize * 2.0.pow(zoom)
        val part = 1.0 / before - 1.0 / after
        shift(x = fromMiddleX * part, y = fromMiddleY * part)
    }

    private fun shift(x: Double, y: Double) {
        if (!x.isFinite() || !y.isFinite()) return
        worldX = (worldX + x).mod(1.0)
        worldY = (worldY + y).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
    }

    private fun limited(zoom: Double): Double? =
        zoom.takeIf(Double::isFinite)?.coerceIn(minimumValue = minZoom, maximumValue = maxZoom)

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

private val origin: GeoPoint = GeoPoint(latitude = 0.0, longitude = 0.0)

private fun GeoPoint.known(): GeoPoint = takeIf(GeoPoint::isPlace) ?: origin
