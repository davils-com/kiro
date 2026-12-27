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

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.takeOrElse
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToLong

private const val HALF_WORLD: Double = 0.5

/**
 * A route on a [Map]: a line through [points] in their order, such as a path or a delivery round.
 *
 * The route is a drawing; name what it shows in the content around the map for a screen reader.
 *
 * @param points the places the route goes through, in order; it goes on to the next one past a point whose latitude or
 * longitude is no finite number.
 * @param modifier the modifier of the route, which covers the map.
 * @param color the color of the line, or [Color.Unspecified] for that of the style of the map.
 * @param width the width of the line, or [Dp.Unspecified] for that of the style of the map.
 * @since 1.0.0
 */
@Composable
public fun MapScope.Route(
    points: List<GeoPoint>,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    width: Dp = Dp.Unspecified,
) {
    val view = LocalMapView.current ?: return
    val style = view.style
    val line = color.takeOrElse { style.routeColor }
    val drawn = Modifier.drawWithCache {
        val places = points.filter(GeoPoint::isPlace)
        val xs = connectedXsOf(places)
        val ys = DoubleArray(places.size) { index -> worldYOf(places[index].latitude) }
        val path = Path()
        val stroke = Stroke(
            width = width.takeOrElse { style.routeWidth }.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        onDrawBehind {
            val camera = view.cameraOf(tileSize = style.tileSize.toPx())
            val pen = RoutePen(path = path, camera = camera, size = size)
            path.reset()
            worldsOf(camera = camera, width = size.width).forEach { world -> pen.draw(xs = xs, ys = ys, world = world) }
            drawPath(path = path, color = line, style = stroke)
        }
    }
    val hidden = Modifier.clearAndSetSemantics {}
    Spacer(modifier = Modifier.fillMaxSize().then(modifier).then(hidden.then(drawn)))
}

internal fun connectedXsOf(points: List<GeoPoint>): DoubleArray {
    val xs = DoubleArray(points.size) { index -> worldXOf(points[index].longitude).mod(1.0) }
    for (index in 1 until xs.size) {
        val distance = xs[index] - xs[index - 1]
        xs[index] -= distance.roundToLong()
    }
    return xs
}

private fun worldsOf(camera: MapCamera, width: Float): IntRange {
    val left = camera.worldXOf(screenX = 0f, width = width)
    val right = camera.worldXOf(screenX = width, width = width)
    return ceil(left - 1.0 - HALF_WORLD).toInt()..floor(right + HALF_WORLD).toInt()
}
