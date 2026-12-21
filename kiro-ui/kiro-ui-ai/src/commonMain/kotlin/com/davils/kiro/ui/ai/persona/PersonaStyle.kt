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

package com.davils.kiro.ui.ai.persona

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look, the motion and the texts of a [Persona].
 *
 * @property size the width and the height of the persona.
 * @property discColor the color of the disc in the middle.
 * @property ringColor the color of the ring around the disc.
 * @property dotColor the color of the dots that orbit while the assistant thinks.
 * @property asleepColor the color the disc and the ring turn to while the assistant sleeps.
 * @property ringWidth the width of the ring around the disc.
 * @property dotSize the diameter of a dot that orbits while the assistant thinks.
 * @property dotCount how many dots orbit while the assistant thinks.
 * @property breathPeriod how long the disc takes for one breath while the assistant waits.
 * @property pulsePeriod how long one beat of the disc and of the ring takes while the assistant speaks or listens.
 * @property orbitPeriod how long the dots take for one orbit while the assistant thinks.
 * @property transition how the persona changes from one state to the next.
 * @property isAnimated whether the persona moves; when not, each state shows as a still pose.
 * @property name the name of the persona, which a screen reader says.
 * @property idleText the spoken state while the assistant waits.
 * @property listeningText the spoken state while the assistant listens.
 * @property thinkingText the spoken state while the assistant thinks.
 * @property speakingText the spoken state while the assistant speaks.
 * @property asleepText the spoken state while the assistant sleeps.
 * @since 1.0.0
 */
@Immutable
public class PersonaStyle(
    public val size: Dp,
    public val discColor: Color,
    public val ringColor: Color,
    public val dotColor: Color,
    public val asleepColor: Color,
    public val ringWidth: Dp,
    public val dotSize: Dp,
    public val dotCount: Int,
    public val breathPeriod: Duration,
    public val pulsePeriod: Duration,
    public val orbitPeriod: Duration,
    public val transition: AnimationSpec<Float>,
    public val isAnimated: Boolean,
    public val name: String,
    public val idleText: String,
    public val listeningText: String,
    public val thinkingText: String,
    public val speakingText: String,
    public val asleepText: String,
) {
    /**
     * Returns a copy of this [PersonaStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        size: Dp = this.size,
        discColor: Color = this.discColor,
        ringColor: Color = this.ringColor,
        dotColor: Color = this.dotColor,
        asleepColor: Color = this.asleepColor,
        ringWidth: Dp = this.ringWidth,
        dotSize: Dp = this.dotSize,
        dotCount: Int = this.dotCount,
        breathPeriod: Duration = this.breathPeriod,
        pulsePeriod: Duration = this.pulsePeriod,
        orbitPeriod: Duration = this.orbitPeriod,
        transition: AnimationSpec<Float> = this.transition,
        isAnimated: Boolean = this.isAnimated,
        name: String = this.name,
        idleText: String = this.idleText,
        listeningText: String = this.listeningText,
        thinkingText: String = this.thinkingText,
        speakingText: String = this.speakingText,
        asleepText: String = this.asleepText,
    ): PersonaStyle = PersonaStyle(
        size = size,
        discColor = discColor,
        ringColor = ringColor,
        dotColor = dotColor,
        asleepColor = asleepColor,
        ringWidth = ringWidth,
        dotSize = dotSize,
        dotCount = dotCount,
        breathPeriod = breathPeriod,
        pulsePeriod = pulsePeriod,
        orbitPeriod = orbitPeriod,
        transition = transition,
        isAnimated = isAnimated,
        name = name,
        idleText = idleText,
        listeningText = listeningText,
        thinkingText = thinkingText,
        speakingText = speakingText,
        asleepText = asleepText,
    )

    override fun equals(other: Any?): Boolean = other is PersonaStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PersonaStyle(" +
        "size=$size, " +
        "discColor=$discColor, " +
        "ringColor=$ringColor, " +
        "dotColor=$dotColor, " +
        "asleepColor=$asleepColor, " +
        "ringWidth=$ringWidth, " +
        "dotSize=$dotSize, " +
        "dotCount=$dotCount, " +
        "breathPeriod=$breathPeriod, " +
        "pulsePeriod=$pulsePeriod, " +
        "orbitPeriod=$orbitPeriod, " +
        "transition=$transition, " +
        "isAnimated=$isAnimated, " +
        "name=$name, " +
        "idleText=$idleText, " +
        "listeningText=$listeningText, " +
        "thinkingText=$thinkingText, " +
        "speakingText=$speakingText, " +
        "asleepText=$asleepText)"

    private fun values(): List<Any?> = listOf(
        size,
        discColor,
        ringColor,
        dotColor,
        asleepColor,
        ringWidth,
        dotSize,
        dotCount,
        breathPeriod,
        pulsePeriod,
        orbitPeriod,
        transition,
        isAnimated,
        name,
        idleText,
        listeningText,
        thinkingText,
        speakingText,
        asleepText,
    )
}
