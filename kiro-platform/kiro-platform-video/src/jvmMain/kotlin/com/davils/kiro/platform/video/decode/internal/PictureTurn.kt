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

package com.davils.kiro.platform.video.decode.internal

internal class PictureTurn(val turns: Int = 0, val isMirrored: Boolean = false) {
    val isLying: Boolean get() = turns % 2 == 1

    companion object {
        fun of(matrix: List<Double>): PictureTurn {
            val [across, down, back, up] = matrix
            val isMirrored = across * up < down * back
            val side = (-1.0).takeIf { isMirrored } ?: 1.0
            val directions = listOf(across * side, down * side, -across * side, -down * side)
            return PictureTurn(turns = directions.indexOf(directions.max()), isMirrored = isMirrored)
        }
    }
}
