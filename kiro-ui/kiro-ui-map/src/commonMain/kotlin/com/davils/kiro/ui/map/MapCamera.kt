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

import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToLong

internal class MapCamera(
    val centerX: Double,
    val centerY: Double,
    val zoom: Double,
    val tileSize: Float,
    val maxLevel: Int,
) {
    val scale: Double = tileSize * 2.0.pow(zoom)

    val level: Int = wholeLevelOf(zoom).coerceIn(minimumValue = 0, maximumValue = maxLevel)

    val tiles: Int = 1 shl level

    val tileExtent: Double = scale / tiles

    fun screenXOf(worldX: Double, width: Float): Float {
        val distance = worldX - centerX
        val nearest = distance - distance.roundToLong()
        return (nearest * scale + width / 2.0).toFloat()
    }

    fun placeXOf(worldX: Double, width: Float): Float = ((worldX - centerX) * scale + width / 2.0).toFloat()

    fun screenYOf(worldY: Double, height: Float): Float = ((worldY - centerY) * scale + height / 2.0).toFloat()

    fun worldXOf(screenX: Float, width: Float): Double = centerX + (screenX - width / 2.0) / scale

    fun worldYOf(screenY: Float, height: Float): Double = centerY + (screenY - height / 2.0) / scale

    fun firstColumn(width: Float): Int = floor(worldXOf(screenX = 0f, width = width) * tiles).toInt()

    fun lastColumn(width: Float): Int = floor(worldXOf(screenX = width, width = width) * tiles).toInt()

    fun firstRow(height: Float): Int {
        val row = floor(worldYOf(screenY = 0f, height = height) * tiles).toInt()
        return row.coerceAtLeast(minimumValue = 0)
    }

    fun lastRow(height: Float): Int {
        val row = floor(worldYOf(screenY = height, height = height) * tiles).toInt()
        return row.coerceAtMost(maximumValue = tiles - 1)
    }

    fun columnLeft(column: Int, width: Float): Float {
        val left = (column.toDouble() / tiles - centerX) * scale + width / 2.0
        return left.toFloat()
    }

    fun rowTop(row: Int, height: Float): Float = ((row.toDouble() / tiles - centerY) * scale + height / 2.0).toFloat()

    fun wrapped(column: Int): Int = column.mod(tiles)
}

private fun wholeLevelOf(zoom: Double): Int = floor(zoom).toInt()
