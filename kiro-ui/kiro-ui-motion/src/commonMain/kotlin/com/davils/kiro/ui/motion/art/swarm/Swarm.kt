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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.tweenOf
import com.davils.kiro.ui.motion.host.MotionCanvas
import com.davils.kiro.ui.motion.host.MotionStyle
import com.davils.kiro.ui.motion.host.motionStyle
import com.davils.kiro.ui.motion.scene.scene

/**
 * Draws a [SwarmArt] that flies to every new [figure], from wherever its particles are. While the theme asks for
 * reduced motion the new figure is there at once.
 *
 * The swarm is decorative: it is hidden from accessibility services, while [content] is not.
 *
 * ```kotlin
 * Swarm(figure = if (isDark) moon else sun, modifier = Modifier.fillMaxSize())
 * ```
 *
 * @param figure the figure the particles form. Remember it, as a figure holds many points.
 * @param modifier the modifier of the canvas, which usually gives it its size.
 * @param style the style of the swarm.
 * @param motion how the canvas plays the swarm, such as its frame rate and whether it follows the pointer.
 * @param background the color behind the figure, or `null` for the one of the theme; a transparent one shows what lies
 * behind the swarm.
 * @param onArrive called with a figure once its particles have arrived, also for the first one and for one that appears
 * at once.
 * @param content what the canvas shows on top of the swarm. The particles also follow a pointer that is above it.
 * @since 1.0.0
 */
@Composable
public fun Swarm(
    figure: SwarmFigure,
    modifier: Modifier = Modifier,
    style: SwarmArtStyle = swarmArtStyle(),
    motion: MotionStyle = motionStyle(),
    background: Color? = null,
    onArrive: (SwarmFigure) -> Unit = {},
    content: @Composable BoxScope.() -> Unit = {},
) {
    val theme = Theme.current
    val state = rememberSwarmState(figure)
    val swarm = remember(state, style, background) {
        scene {
            this.background = background
            layer(SwarmArt(state = state, style = style))
        }
    }
    val isReduced = theme.motion.isReduced
    val flight by rememberUpdatedState(theme.tweenOf<Float>(duration = style.flight, easing = LinearEasing))
    val arrive by rememberUpdatedState(onArrive)
    LaunchedEffect(state, figure, isReduced) {
        if (isReduced) state.show(figure)
        if (!isReduced) state.flyTo(figure = figure, animation = flight)
        arrive(figure)
    }
    MotionCanvas(scene = swarm, modifier = modifier, style = motion, content = content)
}
