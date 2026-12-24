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

package com.davils.kiro.platform.audio.play.internal

internal class Mark(
    val start: Long,
    val track: Track,
    private val frame: Double,
    private val pace: Double,
) {
    fun frameAt(played: Long): Double = (frame + (played - start) * pace).coerceAtLeast(0.0)

    fun moved(shift: Int): Mark = Mark(start = start, track = track.moved(shift), frame = frame, pace = pace)
}
