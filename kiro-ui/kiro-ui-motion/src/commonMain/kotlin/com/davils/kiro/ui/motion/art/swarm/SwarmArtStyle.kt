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

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import kotlin.time.Duration

/**
 * The look of a [SwarmArt] and the way its particles move.
 *
 * @property symbols the symbols the particles show, each of its letters one of them; an empty text shows dots.
 * @property textStyle the text style of a symbol, whose color is ignored.
 * @property dotRadius the radius of a dot, for a swarm without symbols or without a text measurer.
 * @property density the share of the points of a figure that is drawn, from `0` to `1`.
 * @property colors the colors the tones of the points choose from, or `null` for the accents of the palette.
 * @property highlight the color of the light that runs over the figure, or `null` for the highlight of the palette.
 * @property farAlpha the opacity of the particles at the back of a figure.
 * @property nearAlpha the opacity of the particles at the front of a figure.
 * @property depth how much larger a particle at the front is than one in the middle, as a share.
 * @property flight how long a flight from one figure to the next takes when nothing else is asked for.
 * @property stagger the share of a flight over which the particles set out one after another, from `0` for all at once.
 * @property easing the easing of the way of a particle.
 * @property scatter how far the particles stray from their way in the middle of a flight, in the space of the figure.
 * @property swirl how many turns the particles circle the middle in the middle of a flight.
 * @property hover how far a particle strays from its place at rest, in the space of the figure.
 * @property hoverPeriod the time in which a particle strays and comes back.
 * @property breath how much the figure grows and shrinks at rest, as a share.
 * @property breathPeriod the time of one breath.
 * @property sway how many degrees the figure turns to both sides at rest.
 * @property swayPeriod the time of one turn to both sides.
 * @property flutterPeriod the time of one stroke of a figure that flutters.
 * @property shine how strong the light is that runs over the figure, from `0` for none.
 * @property shineWidth how far the light reaches to both sides, in the space of the figure.
 * @property shinePeriod the time from one light to the next.
 * @property changePeriod how long a particle at rest keeps its symbol.
 * @property flightChangePeriod how long a particle in flight keeps its symbol.
 * @property glow the opacity of the glow behind the figure, from `0` for none.
 * @property glowReach the radius of the glow as a share of the width of the figure.
 * @property pointerReach how far from the pointer the particles give way.
 * @property pointerStrength how far the pointer pushes a particle at most.
 * @property pointerSettle how long the particles take to give way and to come back.
 * @since 1.0.0
 */
@Immutable
public class SwarmArtStyle(
    public val symbols: String,
    public val textStyle: TextStyle,
    public val dotRadius: Dp,
    public val density: Float,
    public val colors: List<Color>?,
    public val highlight: Color?,
    public val farAlpha: Float,
    public val nearAlpha: Float,
    public val depth: Float,
    public val flight: Duration,
    public val stagger: Float,
    public val easing: Easing,
    public val scatter: Float,
    public val swirl: Float,
    public val hover: Float,
    public val hoverPeriod: Duration,
    public val breath: Float,
    public val breathPeriod: Duration,
    public val sway: Float,
    public val swayPeriod: Duration,
    public val flutterPeriod: Duration,
    public val shine: Float,
    public val shineWidth: Float,
    public val shinePeriod: Duration,
    public val changePeriod: Duration,
    public val flightChangePeriod: Duration,
    public val glow: Float,
    public val glowReach: Float,
    public val pointerReach: Dp,
    public val pointerStrength: Dp,
    public val pointerSettle: Duration,
) {
    /**
     * Returns a copy of this [SwarmArtStyle] with the given values replaced and every other value kept.
     *
     * @param symbols the new value of [symbols].
     * @param textStyle the new value of [textStyle].
     * @param dotRadius the new value of [dotRadius].
     * @param density the new value of [density].
     * @param colors the new value of [colors].
     * @param highlight the new value of [highlight].
     * @param farAlpha the new value of [farAlpha].
     * @param nearAlpha the new value of [nearAlpha].
     * @param depth the new value of [depth].
     * @param flight the new value of [flight].
     * @param stagger the new value of [stagger].
     * @param easing the new value of [easing].
     * @param scatter the new value of [scatter].
     * @param swirl the new value of [swirl].
     * @param hover the new value of [hover].
     * @param hoverPeriod the new value of [hoverPeriod].
     * @param breath the new value of [breath].
     * @param breathPeriod the new value of [breathPeriod].
     * @param sway the new value of [sway].
     * @param swayPeriod the new value of [swayPeriod].
     * @param flutterPeriod the new value of [flutterPeriod].
     * @param shine the new value of [shine].
     * @param shineWidth the new value of [shineWidth].
     * @param shinePeriod the new value of [shinePeriod].
     * @param changePeriod the new value of [changePeriod].
     * @param flightChangePeriod the new value of [flightChangePeriod].
     * @param glow the new value of [glow].
     * @param glowReach the new value of [glowReach].
     * @param pointerReach the new value of [pointerReach].
     * @param pointerStrength the new value of [pointerStrength].
     * @param pointerSettle the new value of [pointerSettle].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        symbols: String = this.symbols,
        textStyle: TextStyle = this.textStyle,
        dotRadius: Dp = this.dotRadius,
        density: Float = this.density,
        colors: List<Color>? = this.colors,
        highlight: Color? = this.highlight,
        farAlpha: Float = this.farAlpha,
        nearAlpha: Float = this.nearAlpha,
        depth: Float = this.depth,
        flight: Duration = this.flight,
        stagger: Float = this.stagger,
        easing: Easing = this.easing,
        scatter: Float = this.scatter,
        swirl: Float = this.swirl,
        hover: Float = this.hover,
        hoverPeriod: Duration = this.hoverPeriod,
        breath: Float = this.breath,
        breathPeriod: Duration = this.breathPeriod,
        sway: Float = this.sway,
        swayPeriod: Duration = this.swayPeriod,
        flutterPeriod: Duration = this.flutterPeriod,
        shine: Float = this.shine,
        shineWidth: Float = this.shineWidth,
        shinePeriod: Duration = this.shinePeriod,
        changePeriod: Duration = this.changePeriod,
        flightChangePeriod: Duration = this.flightChangePeriod,
        glow: Float = this.glow,
        glowReach: Float = this.glowReach,
        pointerReach: Dp = this.pointerReach,
        pointerStrength: Dp = this.pointerStrength,
        pointerSettle: Duration = this.pointerSettle,
    ): SwarmArtStyle = SwarmArtStyle(
        symbols = symbols,
        textStyle = textStyle,
        dotRadius = dotRadius,
        density = density,
        colors = colors,
        highlight = highlight,
        farAlpha = farAlpha,
        nearAlpha = nearAlpha,
        depth = depth,
        flight = flight,
        stagger = stagger,
        easing = easing,
        scatter = scatter,
        swirl = swirl,
        hover = hover,
        hoverPeriod = hoverPeriod,
        breath = breath,
        breathPeriod = breathPeriod,
        sway = sway,
        swayPeriod = swayPeriod,
        flutterPeriod = flutterPeriod,
        shine = shine,
        shineWidth = shineWidth,
        shinePeriod = shinePeriod,
        changePeriod = changePeriod,
        flightChangePeriod = flightChangePeriod,
        glow = glow,
        glowReach = glowReach,
        pointerReach = pointerReach,
        pointerStrength = pointerStrength,
        pointerSettle = pointerSettle,
    )

    override fun equals(other: Any?): Boolean = other is SwarmArtStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SwarmArtStyle(" +
        "symbols=$symbols, " +
        "textStyle=$textStyle, " +
        "dotRadius=$dotRadius, " +
        "density=$density, " +
        "colors=${colors ?: "null"}, " +
        "highlight=${highlight ?: "null"}, " +
        "farAlpha=$farAlpha, " +
        "nearAlpha=$nearAlpha, " +
        "depth=$depth, " +
        "flight=$flight, " +
        "stagger=$stagger, " +
        "easing=$easing, " +
        "scatter=$scatter, " +
        "swirl=$swirl, " +
        "hover=$hover, " +
        "hoverPeriod=$hoverPeriod, " +
        "breath=$breath, " +
        "breathPeriod=$breathPeriod, " +
        "sway=$sway, " +
        "swayPeriod=$swayPeriod, " +
        "flutterPeriod=$flutterPeriod, " +
        "shine=$shine, " +
        "shineWidth=$shineWidth, " +
        "shinePeriod=$shinePeriod, " +
        "changePeriod=$changePeriod, " +
        "flightChangePeriod=$flightChangePeriod, " +
        "glow=$glow, " +
        "glowReach=$glowReach, " +
        "pointerReach=$pointerReach, " +
        "pointerStrength=$pointerStrength, " +
        "pointerSettle=$pointerSettle)"

    private fun values(): List<Any?> = listOf(
        symbols,
        textStyle,
        dotRadius,
        density,
        colors,
        highlight,
        farAlpha,
        nearAlpha,
        depth,
        flight,
        stagger,
        easing,
        scatter,
        swirl,
        hover,
        hoverPeriod,
        breath,
        breathPeriod,
        sway,
        swayPeriod,
        flutterPeriod,
        shine,
        shineWidth,
        shinePeriod,
        changePeriod,
        flightChangePeriod,
        glow,
        glowReach,
        pointerReach,
        pointerStrength,
        pointerSettle,
    )
}
