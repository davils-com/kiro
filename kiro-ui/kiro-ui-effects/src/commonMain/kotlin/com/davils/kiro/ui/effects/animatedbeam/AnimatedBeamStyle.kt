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

package com.davils.kiro.ui.effects.animatedbeam

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look and the motion of an [AnimatedBeam].
 *
 * @property trackColor the color of the track between the two anchors.
 * @property trackWidth the width of the track.
 * @property beamColor the color of the beam that travels along the track.
 * @property beamWidth the width of the beam.
 * @property length the length of the beam as a fraction of the length of the track.
 * @property curvature how far the middle of the track bends away from the straight line, as a fraction of the distance
 * between the anchors; a negative value bends it to the other side.
 * @property period the time the beam takes from one anchor to the other.
 * @property delay the pause before every journey of the beam.
 * @since 1.0.0
 */
@Immutable
public class AnimatedBeamStyle(
    public val trackColor: Color,
    public val trackWidth: Dp,
    public val beamColor: Color,
    public val beamWidth: Dp,
    public val length: Float,
    public val curvature: Float,
    public val period: Duration,
    public val delay: Duration,
) {
    /**
     * Returns a copy of this [AnimatedBeamStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        trackColor: Color = this.trackColor,
        trackWidth: Dp = this.trackWidth,
        beamColor: Color = this.beamColor,
        beamWidth: Dp = this.beamWidth,
        length: Float = this.length,
        curvature: Float = this.curvature,
        period: Duration = this.period,
        delay: Duration = this.delay,
    ): AnimatedBeamStyle = AnimatedBeamStyle(
        trackColor = trackColor,
        trackWidth = trackWidth,
        beamColor = beamColor,
        beamWidth = beamWidth,
        length = length,
        curvature = curvature,
        period = period,
        delay = delay,
    )

    override fun equals(other: Any?): Boolean = other is AnimatedBeamStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnimatedBeamStyle(" +
        "trackColor=$trackColor, " +
        "trackWidth=$trackWidth, " +
        "beamColor=$beamColor, " +
        "beamWidth=$beamWidth, " +
        "length=$length, " +
        "curvature=$curvature, " +
        "period=$period, " +
        "delay=$delay)"

    private fun values(): List<Any?> = listOf(
        trackColor,
        trackWidth,
        beamColor,
        beamWidth,
        length,
        curvature,
        period,
        delay,
    )
}
