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

package com.davils.kiro.ui.motion.art.swarm

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal class SwarmPosture(yaw: Float, pitch: Float, roll: Float, private val lift: Float) {
    private val yawSin = sin(yaw.toRadians())
    private val yawCos = cos(yaw.toRadians())
    private val pitchSin = sin(pitch.toRadians())
    private val pitchCos = cos(pitch.toRadians())
    private val rollSin = sin(roll.toRadians())
    private val rollCos = cos(roll.toRadians())

    fun place(point: SwarmPoint, index: Int, shape: SwarmShape) {
        val rolledX = point.x * rollCos - point.y * rollSin
        val rolledY = point.x * rollSin + point.y * rollCos - abs(point.x) * lift
        val turnedX = rolledX * yawCos + point.z * yawSin
        val turnedZ = point.z * yawCos - rolledX * yawSin
        shape.move(
            index = index,
            x = turnedX,
            y = rolledY * pitchCos + turnedZ * pitchSin,
            z = turnedZ * pitchCos - rolledY * pitchSin,
        )
    }
}
