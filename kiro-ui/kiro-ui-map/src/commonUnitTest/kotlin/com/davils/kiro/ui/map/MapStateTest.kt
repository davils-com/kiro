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

import androidx.compose.animation.core.tween
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.saveable.SaverScope
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import kotlin.math.pow
import kotlin.math.roundToInt

private const val TILE: Float = 256f
private const val TOLERANCE: Double = 1e-6
private const val BERLIN_LATITUDE: Double = 52.52
private const val BERLIN_LONGITUDE: Double = 13.405
private const val ZOOM: Double = 10.0
private const val MIN: Double = 2.0
private const val MAX: Double = 12.0
private const val STEP: Float = 100f
private const val FRAME: Long = 16_000_000L
private const val FRAMES: Int = 20
private const val WHOLE_TURN: Double = 360.0
private const val HALF_TURN: Double = 180.0

private val DATE_LINE: List<Double> = listOf(170.0, -170.0, -100.0, 175.0)

private val SHORT_WAY: List<Int> = listOf(170, 190, 260, 175)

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

    listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach { odd ->
        test("keeps what it shows when it is asked for a place or a zoom of $odd") {
            val state = berlinState()

            state.moveTo(center = GeoPoint(latitude = BERLIN_LATITUDE, longitude = odd))
            state.moveTo(center = GeoPoint(latitude = odd, longitude = 0.0))
            state.moveTo(center = berlin, zoom = odd)
            state.zoomBy(levels = odd)
            state.panBy(x = odd.toFloat(), y = 0f, tileSize = TILE)
            state.zoomAround(levels = odd, fromMiddleX = STEP, fromMiddleY = STEP, tileSize = TILE)

            state.center.latitude shouldBe (BERLIN_LATITUDE plusOrMinus TOLERANCE)
            state.center.longitude shouldBe (BERLIN_LONGITUDE plusOrMinus TOLERANCE)
            state.zoom shouldBe ZOOM
        }

        test("starts at the middle of the world and its smallest zoom for a place and a zoom of $odd") {
            val state = MapState(center = GeoPoint(latitude = odd, longitude = odd), zoom = odd, minZoom = MIN)

            state.center.latitude shouldBe (0.0 plusOrMinus TOLERANCE)
            state.center.longitude shouldBe (0.0 plusOrMinus TOLERANCE)
            state.zoom shouldBe MIN
        }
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

    test("adds up the steps of its zoom and lets the application end one") {
        val state = berlinState()
        val clock = BroadcastFrameClock()
        withContext(clock) {
            val spec = tween<Float>(durationMillis = 100)
            val steps = List(2) { launch { state.animateZoomBy(levels = 1.0, spec = spec) } }
            yield()
            repeat(FRAMES) { frame ->
                clock.sendFrame(frame * FRAME)
                yield()
            }
            steps.joinAll()
            state.zoom shouldBe MAX
            val late = launch { state.animateZoomBy(levels = -1.0, spec = spec) }
            yield()
            clock.sendFrame(0L)
            yield()
            state.moveTo(center = berlin, zoom = MIN)
            repeat(FRAMES) { frame ->
                clock.sendFrame(frame * FRAME)
                yield()
            }
            late.join()
            state.zoom shouldBe MIN
        }
    }

    test("a route over the date line goes the short way") {
        val points = DATE_LINE.map { longitude -> GeoPoint(latitude = 0.0, longitude) }
        val turns = connectedXsOf(points).map { x -> (x * WHOLE_TURN - HALF_TURN).roundToInt() }
        turns shouldBe SHORT_WAY
        connectedXsOf(emptyList()).size shouldBe 0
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
