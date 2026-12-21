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

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sin

internal const val MAX_LATITUDE: Double = 85.05112878

private const val HALF_TURN: Double = 180.0
private const val FULL_TURN: Double = 360.0
private const val QUARTER_TURN: Double = 90.0
private const val HALF: Double = 0.5
private const val QUARTERS: Double = 4.0

internal fun worldXOf(longitude: Double): Double = (longitude + HALF_TURN) / FULL_TURN

internal fun worldYOf(latitude: Double): Double {
    val limited = latitude.coerceIn(minimumValue = -MAX_LATITUDE, maximumValue = MAX_LATITUDE)
    val sine = sin(limited * PI / HALF_TURN)
    return HALF - ln((1.0 + sine) / (1.0 - sine)) / (QUARTERS * PI)
}

internal fun longitudeOf(worldX: Double): Double = worldX.mod(1.0) * FULL_TURN - HALF_TURN

internal fun latitudeOf(worldY: Double): Double {
    val growth = exp((worldY - HALF) * 2.0 * PI)
    return QUARTER_TURN - FULL_TURN * atan(growth) / PI
}
