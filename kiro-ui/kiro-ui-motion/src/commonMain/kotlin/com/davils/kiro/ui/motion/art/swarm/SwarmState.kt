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

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * What a [SwarmArt] shows: the figure its particles form or fly to.
 *
 * A flight starts where the particles were drawn last, so a new figure may be asked for at any time, also in the middle
 * of a flight. Remember a state with [rememberSwarmState], or let [Swarm] keep one.
 *
 * @param figure the figure the particles form at first.
 * @since 1.0.0
 */
@Stable
public class SwarmState(figure: SwarmFigure) {
    internal var flight: SwarmFlight by mutableStateOf(SwarmFlight(figure))
        private set

    internal var drawn: SwarmShape? = null

    /**
     * The figure the particles form or fly to.
     *
     * @since 1.0.0
     */
    public val figure: SwarmFigure
        get() = flight.figure

    /**
     * Whether the particles are on their way to [figure].
     *
     * @since 1.0.0
     */
    public val isFlying: Boolean
        get() = !flight.isArrived

    /**
     * Lets the particles fly to a figure, from wherever they are, and returns once they have arrived. Asking for the
     * figure they already fly to goes on with that flight.
     *
     * @param figure the figure to form.
     * @param animation how the flight proceeds from its start to its end; the particles add the easing of their style.
     * @since 1.0.0
     */
    public suspend fun flyTo(figure: SwarmFigure, animation: AnimationSpec<Float>) {
        if (figure != this.figure) depart(figure)
        if (flight.isArrived) return
        val _ = flight.progress.animateTo(targetValue = 1f, animationSpec = animation)
    }

    /**
     * Shows a figure at once, without a flight.
     *
     * @param figure the figure to form.
     * @since 1.0.0
     */
    public fun show(figure: SwarmFigure) {
        if (figure == this.figure && !isFlying) return
        flight = SwarmFlight(figure)
    }

    private fun depart(figure: SwarmFigure) {
        val isTurn = figure.points == this.figure.points
        flight = SwarmFlight(figure = figure, start = drawn?.copy(), isTurn = isTurn)
    }
}
