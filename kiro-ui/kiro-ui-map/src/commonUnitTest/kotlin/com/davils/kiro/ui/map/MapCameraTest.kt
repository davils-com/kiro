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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import kotlin.math.pow

private const val TILE: Float = 256f
private const val WIDTH: Float = 800f
private const val HEIGHT: Float = 600f
private const val TOLERANCE: Double = 1e-9
private const val ZOOM: Double = 2.5
private const val MAX_LEVEL: Int = 19
private const val QUARTER: Double = 0.25
private const val LEVEL: Int = 2
private const val TILES: Int = 4
private const val EAST: Double = 0.6
private const val NORTH: Double = 0.4
private const val ROUNDING: Double = 1e-6

private fun cameraAt(x: Double = 0.5, y: Double = 0.5, zoom: Double = ZOOM): MapCamera =
    MapCamera(centerX = x, centerY = y, zoom = zoom, tileSize = TILE, maxLevel = MAX_LEVEL)

class MapCameraTest : FunSpec({
    test("the scale doubles with every level and the tiles follow the whole level") {
        val camera = cameraAt()
        camera.level shouldBe LEVEL
        camera.tiles shouldBe TILES
        camera.scale shouldBe (TILE * 2.0.pow(ZOOM) plusOrMinus TOLERANCE)
        camera.tileExtent shouldBe (camera.scale / camera.tiles plusOrMinus TOLERANCE)
        cameraAt(zoom = -1.0).level shouldBe 0
        MapCamera(centerX = 0.5, centerY = 0.5, zoom = ZOOM, tileSize = TILE, maxLevel = 1).level shouldBe 1
    }

    test("the middle of the world lies in the middle of the screen and the screen maps back to the world") {
        val camera = cameraAt()
        camera.screenXOf(worldX = 0.5, width = WIDTH) shouldBe WIDTH / 2
        camera.screenYOf(worldY = 0.5, height = HEIGHT) shouldBe HEIGHT / 2
        val x = camera.screenXOf(worldX = EAST, width = WIDTH)
        camera.worldXOf(screenX = x, width = WIDTH) shouldBe (EAST plusOrMinus ROUNDING)
        val y = camera.screenYOf(worldY = NORTH, height = HEIGHT)
        camera.worldYOf(screenY = y, height = HEIGHT) shouldBe (NORTH plusOrMinus ROUNDING)
    }

    test("a place across the date line is drawn by its nearest copy") {
        val camera = cameraAt(x = 0.99)
        val east = camera.screenXOf(worldX = 0.01, width = WIDTH)
        val near = camera.screenXOf(worldX = 1.01, width = WIDTH)
        east shouldBe near
        camera.wrapped(column = -1) shouldBe TILES - 1
        camera.wrapped(column = TILES) shouldBe 0
    }

    test("the tiles on screen cover it, and the rows stay within the world") {
        val camera = cameraAt(x = QUARTER, y = QUARTER)
        camera.firstColumn(WIDTH) shouldBe -1
        camera.lastColumn(WIDTH) shouldBe 2
        camera.firstRow(HEIGHT) shouldBe 0
        camera.lastRow(HEIGHT) shouldBe 1
        camera.columnLeft(column = 1, width = WIDTH) shouldBe WIDTH / 2
        camera.rowTop(row = 1, height = HEIGHT) shouldBe HEIGHT / 2
        cameraAt(zoom = 0.0).lastRow(HEIGHT) shouldBe 0
    }
})
