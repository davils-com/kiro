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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import com.davils.kiro.ui.ai.kit.frameSecondsOf
import com.davils.kiro.ui.ai.kit.rememberVisibility
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.motion.tweenOf
import com.davils.kiro.ui.core.spacing.invoke
import kotlin.time.Duration
import kotlin.time.DurationUnit

private const val BREATHS: Int = 8
private const val PULSES: Int = 2
private const val ORBITS: Int = 6
private const val DOTS: Int = 3

/**
 * A flat figure that stands for an assistant and shows its [state]: a disc that breathes while it waits, a ring that
 * beats while it listens, dots that orbit while it thinks, a disc that beats while it speaks, and a quiet, still disc
 * while it sleeps.
 *
 * Everything is drawn in the draw phase, so the persona moves without composing again. It changes between states
 * smoothly, keeps a still pose for each state when the motion is reduced, and pauses while it is not on the screen. A
 * screen reader hears its name and its state, and is told when the state changes after the persona appeared.
 *
 * @param state the state the caller reports.
 * @param modifier the modifier of the persona.
 * @param style the look, the motion and the texts of the persona.
 * @since 1.0.0
 */
@Composable
public fun Persona(state: PersonaState, modifier: Modifier = Modifier, style: PersonaStyle = personaStyle()) {
    val visibility = rememberVisibility()
    val time = frameSecondsOf(isRunning = style.isAnimated && visibility.isShown && state != PersonaState.Asleep)
    val listening = weightOf(isOn = state == PersonaState.Listening, style = style)
    val thinking = weightOf(isOn = state == PersonaState.Thinking, style = style)
    val speaking = weightOf(isOn = state == PersonaState.Speaking, style = style)
    val asleep = weightOf(isOn = state == PersonaState.Asleep, style = style)
    val spoken = textOf(state = state, style = style)
    val initial = remember { state }
    var hasChanged by remember { mutableStateOf(false) }
    SideEffect { if (state != initial) hasChanged = true }
    val news = spoken.takeIf { hasChanged || state != initial }.orEmpty()
    val meaning = Modifier.announced(text = news).clearAndSetSemantics {
        contentDescription = style.name
        stateDescription = spoken
        role = Role.Image
    }
    val drawing = Modifier.drawBehind {
        val mix = PersonaMix(
            listening = listening.value,
            thinking = thinking.value,
            speaking = speaking.value,
            asleep = asleep.value,
        )
        drawPersona(seconds = time.value, mix = mix, style = style)
    }
    val face = visibility.modifier.size(style.size)
    val layers = meaning.then(drawing)
    Box(modifier = modifier.then(face).then(layers))
}

@Composable
private fun weightOf(isOn: Boolean, style: PersonaStyle): State<Float> =
    animateFloatAsState(targetValue = 1f.takeIf { isOn } ?: 0f, animationSpec = style.transition)

private fun DrawScope.drawPersona(seconds: Float, mix: PersonaMix, style: PersonaStyle) {
    val frame = PersonaFrame(
        radius = size.minDimension / 2f,
        ringWidth = style.ringWidth.toPx(),
        dotRadius = style.dotSize.toPx() / 2f,
        dotCount = style.dotCount,
        breathSeconds = secondsOf(style.breathPeriod),
        pulseSeconds = secondsOf(style.pulsePeriod),
        orbitSeconds = secondsOf(style.orbitPeriod),
    )
    val disc = lerp(start = style.discColor, stop = style.asleepColor, fraction = mix.asleep)
    val ring = lerp(start = style.ringColor, stop = style.asleepColor, fraction = mix.asleep)
    val width = frame.ringWidth(mix)
    if (width > 0f) {
        drawCircle(color = ring, radius = frame.ringRadius(seconds, mix), style = Stroke(width = width))
    }
    drawCircle(color = disc, radius = frame.discRadius(seconds, mix))
    val dot = frame.dotRadius(mix)
    if (dot > 0f) {
        for (index in 0 until style.dotCount) {
            drawCircle(color = style.dotColor, radius = dot, center = frame.dot(index, seconds, center))
        }
    }
}

private fun secondsOf(duration: Duration): Float = duration.toDouble(DurationUnit.SECONDS).toFloat()

private fun textOf(state: PersonaState, style: PersonaStyle): String = when (state) {
    PersonaState.Idle -> style.idleText
    PersonaState.Listening -> style.listeningText
    PersonaState.Thinking -> style.thinkingText
    PersonaState.Speaking -> style.speakingText
    PersonaState.Asleep -> style.asleepText
}

internal fun defaultPersonaStyle(theme: Theme): PersonaStyle {
    val colors = theme.colors
    val long = theme.motion.durations.long
    return PersonaStyle(
        size = theme.spacing(steps = 16f),
        discColor = colors.accent.soft,
        ringColor = colors.accent.solid,
        dotColor = colors.accent.solid,
        asleepColor = colors.fill.hover,
        ringWidth = theme.borders.thick,
        dotSize = theme.spacing(steps = 1.5f),
        dotCount = DOTS,
        breathPeriod = long * BREATHS,
        pulsePeriod = long * PULSES,
        orbitPeriod = long * ORBITS,
        transition = theme.tweenOf(duration = long, easing = theme.motion.easings.emphasized),
        isAnimated = !theme.motion.isReduced,
        name = AiTexts.persona.name.text(theme.formats),
        idleText = AiTexts.persona.idle.text(theme.formats),
        listeningText = AiTexts.persona.listening.text(theme.formats),
        thinkingText = AiTexts.persona.thinking.text(theme.formats),
        speakingText = AiTexts.persona.speaking.text(theme.formats),
        asleepText = AiTexts.persona.asleep.text(theme.formats),
    )
}
