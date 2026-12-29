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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.darkAware
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

private const val SYMBOLS: String = "{}()<>[];=+*/&|!?#@01"
private const val FAR_ALPHA_LIGHT: Float = 0.35f
private const val FAR_ALPHA_DARK: Float = 0.3f
private const val DEPTH: Float = 0.35f
private const val FLIGHT: Int = 4
private const val STAGGER: Float = 0.35f
private const val SCATTER: Float = 0.35f
private const val SWIRL: Float = 0.12f
private const val HOVER: Float = 0.012f
private const val HOVER_PERIOD: Int = 14
private const val BREATH: Float = 0.015f
private const val BREATH_PERIOD: Int = 20
private const val SWAY: Float = 14f
private const val SWAY_PERIOD: Int = 28
private const val FLUTTER_PERIOD: Int = 12
private const val SHINE: Float = 0.7f
private const val SHINE_WIDTH: Float = 0.35f
private const val SHINE_PERIOD: Int = 16
private const val CHANGE_PERIOD: Int = 6
private const val GLOW_LIGHT: Float = 0.12f
private const val GLOW_DARK: Float = 0.28f
private const val GLOW_REACH: Float = 0.8f

/**
 * Derives the style of a [SwarmArt] from the tokens of a theme.
 *
 * Register an implementation under [SwarmArtStyleKey] in the components of a theme to change how every
 * [SwarmArt] without a style of its own looks.
 *
 * @since 1.0.0
 */
public fun interface SwarmArtStyles {
    /**
     * Returns the style of a [SwarmArt] for a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SwarmArtStyle

    /**
     * Holds the default [SwarmArtStyles].
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default style of a [SwarmArt].
         *
         * @since 1.0.0
         */
        public val Default: SwarmArtStyles = SwarmArtStyles(::defaultSwarmArtStyle)
    }
}

/**
 * The key of the styles of a [SwarmArt] in the components of a theme, with
 * [SwarmArtStyles.Default] as its default.
 *
 * @since 1.0.0
 */
public val SwarmArtStyleKey: StyleKey<SwarmArtStyles> =
    StyleKey(name = "swarm-art") { _ -> SwarmArtStyles.Default }

/**
 * Returns the style of a [SwarmArt] in the current theme, with the overrides of its components.
 *
 * @return the style.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun swarmArtStyle(): SwarmArtStyle = SwarmArtStyleKey.current.resolve(Theme.current)

internal fun defaultSwarmArtStyle(theme: Theme): SwarmArtStyle {
    val durations = theme.motion.durations
    val long = durations.long
    val typography = theme.typography
    val spacing = theme.spacing
    return SwarmArtStyle(
        symbols = SYMBOLS,
        textStyle = TextStyle(
            fontFamily = typography.families.mono,
            fontSize = typography.scale.xs.fontSize,
            fontWeight = FontWeight.Bold,
        ),
        dotRadius = spacing(steps = 0.5f),
        density = 1f,
        colors = null,
        highlight = null,
        farAlpha = theme.darkAware(light = FAR_ALPHA_LIGHT, dark = FAR_ALPHA_DARK),
        nearAlpha = 1f,
        depth = DEPTH,
        flight = long * FLIGHT,
        stagger = STAGGER,
        easing = theme.motion.easings.standard,
        scatter = SCATTER,
        swirl = SWIRL,
        hover = HOVER,
        hoverPeriod = long * HOVER_PERIOD,
        breath = BREATH,
        breathPeriod = long * BREATH_PERIOD,
        sway = SWAY,
        swayPeriod = long * SWAY_PERIOD,
        flutterPeriod = long * FLUTTER_PERIOD,
        shine = SHINE,
        shineWidth = SHINE_WIDTH,
        shinePeriod = long * SHINE_PERIOD,
        changePeriod = long * CHANGE_PERIOD,
        flightChangePeriod = durations.short,
        glow = theme.darkAware(light = GLOW_LIGHT, dark = GLOW_DARK),
        glowReach = GLOW_REACH,
        pointerReach = spacing(steps = 24f),
        pointerStrength = spacing(steps = 9f),
        pointerSettle = long,
    )
}
