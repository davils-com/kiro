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

import androidx.compose.runtime.saveable.SaverScope
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlin.math.pow

private const val TILE: Float = 256f
private const val TOLERANCE: Double = 1e-6
private const val BERLIN_LATITUDE: Double = 52.52
private const val BERLIN_LONGITUDE: Double = 13.405
private const val ZOOM: Double = 10.0
private const val MIN: Double = 2.0
private const val MAX: Double = 12.0
private const val STEP: Float = 100f
private const val HALF_TURN: Double = 180.0

private val berlin: GeoPoint = GeoPoint(latitude = BERLIN_LATITUDE, longitude = BERLIN_LONGITUDE)

private fun berlinState(): MapState = MapState(center = berlin, zoom = ZOOM, minZoom = MIN, maxZoom = MAX)

class MapStateTest : FunSpec({
    test("shows its place at its zoom and keeps the zoom within its limits") {
        val state = berlinState()
        state.center.latitude shouldBe (BERLIN_LATITUDE plusOrMinus TOLERANCE)
        state.center.longitude shouldBe (BERLIN_LONGITUDE plusOrMinus TOLERANCE)
        state.zoom shouldBe ZOOM
        MapState(center = berlin, zoom = MAX * 2, minZoom = MIN, maxZoom = MAX).zoom shouldBe MAX
        MapState(center = berlin, zoom = 0.0).maxZoom shouldBe MapState.DEFAULT_MAX_ZOOM
        state.toString() shouldBe "MapState(center=${state.center}, zoom=$ZOOM)"
    }

    test("moves and zooms at the wish of the application") {
        val state = berlinState()
        state.moveTo(center = GeoPoint(latitude = 0.0, longitude = 0.0), zoom = MIN * 2)
        state.center.longitude shouldBe (0.0 plusOrMinus TOLERANCE)
        state.zoom shouldBe MIN * 2
        state.zoomBy(levels = MAX)
        state.zoom shouldBe MAX
        state.zoomBy(levels = -MAX)
        state.zoom shouldBe MIN
        state.moveTo(center = berlin)
        state.zoom shouldBe MIN
        state.center.latitude shouldBe (BERLIN_LATITUDE plusOrMinus TOLERANCE)
    }

    test("moves with a drag, around the world and not beyond its poles") {
        val state = MapState(center = GeoPoint(latitude = 0.0, longitude = 0.0), zoom = 0.0)
        state.panBy(x = TILE / 2, y = 0f, tileSize = TILE)
        state.center.longitude shouldBe (-HALF_TURN plusOrMinus TOLERANCE)
        state.panBy(x = 0f, y = TILE * 2, tileSize = TILE)
        state.center.latitude shouldBe (MAX_LATITUDE plusOrMinus TOLERANCE)
        state.panBy(x = 0f, y = -TILE * 2, tileSize = TILE)
        state.center.latitude shouldBe (-MAX_LATITUDE plusOrMinus TOLERANCE)
    }

    test("keeps the place under the pointer where it is while it zooms") {
        val state = MapState(center = GeoPoint(latitude = 0.0, longitude = 0.0), zoom = MIN)
        val before = TILE * 2.0.pow(MIN)
        val under = state.worldX + STEP / before
        state.zoomAround(levels = 1.0, fromMiddleX = STEP, fromMiddleY = 0f, tileSize = TILE)
        val after = TILE * 2.0.pow(MIN + 1)
        state.worldX + STEP / after shouldBe (under plusOrMinus TOLERANCE)
        state.zoom shouldBe MIN + 1
    }

    test("is saved and restored with its place, its zoom and its limits") {
        val state = berlinState()
        val saved = with(mapStateSaver) { SaverScope { true }.save(state) }
        val restored = saved?.let { values -> mapStateSaver.restore(values) } ?: MapState(center = berlin, zoom = 0.0)
        restored.center.latitude shouldBe (BERLIN_LATITUDE plusOrMinus TOLERANCE)
        restored.zoom shouldBe ZOOM
        restored.minZoom shouldBe MIN
        restored.maxZoom shouldBe MAX
    }
})
