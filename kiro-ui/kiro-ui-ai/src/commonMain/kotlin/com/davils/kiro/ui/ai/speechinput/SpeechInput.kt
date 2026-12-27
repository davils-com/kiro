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

package com.davils.kiro.ui.ai.speechinput

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.ai.kit.frameSecondsOf
import com.davils.kiro.ui.ai.kit.rememberVisibility
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.guardedBy
import com.davils.kiro.ui.components.primitive.interaction.rememberPressGuard
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.LoaderCircle
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Mic
import com.davils.kiro.ui.icons.lucide.Square
import kotlin.time.Duration
import kotlin.time.DurationUnit

private const val RINGS: Int = 3
private const val REACH: Float = 1.9f
private const val PERIODS: Int = 5
private const val TURNS: Int = 3
private const val FULL_TURN: Float = 360f
private const val HALF: Float = 0.5f

/**
 * A round button with a microphone that asks to start listening to speech and, while it listens, to stop; flat rings
 * pulse out of it while it listens, and an icon turns while the caller processes what was said.
 *
 * Kiro records and recognises nothing: the caller starts and stops its own recognition in [onToggle] and reports the
 * [state] back. The rings rest as one still ring when the motion is reduced and pause while the button is not on the
 * screen. A screen reader hears the name of the button for each state and is told when listening or processing starts.
 *
 * A press counts only for the [state] it began in, and after a change of the state the button rests for the time of a
 * double click, so that nobody who wants to stop starts to listen again.
 *
 * @param state the state the caller reports.
 * @param onToggle called when the button is pressed while it does not process, to start or to stop listening.
 * @param modifier the modifier of the button.
 * @param enabled whether the button can be pressed.
 * @param style the look, the motion and the texts of the speech input.
 * @since 1.0.0
 */
@Composable
public fun SpeechInput(
    state: SpeechInputState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: SpeechInputStyle = speechInputStyle(),
) {
    val visibility = rememberVisibility()
    val isMoving = style.isAnimated && visibility.isShown && state != SpeechInputState.Idle
    val time = frameSecondsOf(isRunning = isMoving)
    val isListening = state == SpeechInputState.Listening
    val guard = rememberPressGuard(subject = state)
    Box(
        modifier = modifier.then(
            visibility.modifier
                .announced(text = announcementOf(state = state, style = style))
                .drawBehind { if (isListening) drawRings(seconds = time.value, style = style) },
        ),
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = { guard.act(onToggle) },
            modifier = Modifier
                .guardedBy(guard)
                .semantics { contentDescription = labelOf(state = state, style = style) },
            enabled = enabled && state != SpeechInputState.Processing,
            style = buttonOf(state = state, style = style),
        ) {
            StateIcon(icon = iconOf(state = state, style = style), isTurning = state == SpeechInputState.Processing) {
                time.value / secondsOf(style.turnDuration) * FULL_TURN
            }
        }
    }
}

@Composable
private fun StateIcon(icon: IconGraphic, isTurning: Boolean, turn: () -> Float) {
    Icon(
        icon = icon,
        contentDescription = null,
        modifier = Modifier.graphicsLayer { rotationZ = turn().takeIf { isTurning } ?: 0f },
    )
}

private fun secondsOf(duration: Duration): Float = duration.toDouble(DurationUnit.SECONDS).toFloat()

private fun DrawScope.drawRings(seconds: Float, style: SpeechInputStyle) {
    val radius = size.minDimension / 2f
    val reach = radius * style.ringReach
    val width = style.ringWidth.toPx()
    if (!style.isAnimated) {
        drawCircle(color = style.ringColor, radius = radius + (reach - radius) * HALF, style = Stroke(width = width))
        return
    }
    val period = secondsOf(style.ringPeriod)
    val count = style.ringCount.coerceAtLeast(minimumValue = 1)
    for (ring in 0 until count) {
        val phase = (seconds / period + ring.toFloat() / count) % 1f
        val thickness = width * (1f - phase)
        if (thickness > 0f) {
            drawCircle(
                color = style.ringColor,
                radius = radius + (reach - radius) * phase,
                style = Stroke(width = thickness),
            )
        }
    }
}

private fun buttonOf(state: SpeechInputState, style: SpeechInputStyle): ButtonStyle = when (state) {
    SpeechInputState.Idle -> style.idle
    SpeechInputState.Listening -> style.listening
    SpeechInputState.Processing -> style.processing
}

private fun iconOf(state: SpeechInputState, style: SpeechInputStyle): IconGraphic = when (state) {
    SpeechInputState.Idle -> style.micIcon
    SpeechInputState.Listening -> style.stopIcon
    SpeechInputState.Processing -> style.processingIcon
}

private fun labelOf(state: SpeechInputState, style: SpeechInputStyle): String = when (state) {
    SpeechInputState.Idle -> style.startLabel
    SpeechInputState.Listening -> style.stopLabel
    SpeechInputState.Processing -> style.processingLabel
}

private fun announcementOf(state: SpeechInputState, style: SpeechInputStyle): String = when (state) {
    SpeechInputState.Idle -> ""
    SpeechInputState.Listening -> style.listeningText
    SpeechInputState.Processing -> style.processingText
}

internal fun defaultSpeechInputStyle(theme: Theme): SpeechInputStyle {
    val buttons = ButtonStyles.Default
    val outline = buttons.resolve(theme = theme, variant = ButtonVariant.Outline, size = ButtonSize.IconLg)
    val filled = buttons.resolve(theme = theme, variant = ButtonVariant.Default, size = ButtonSize.IconLg)
    val processing = AiTexts.speechInput.processing.text(theme.formats)
    return SpeechInputStyle(
        idle = outline.copy(shape = CircleShape),
        listening = filled.copy(shape = CircleShape),
        processing = outline.copy(shape = CircleShape),
        micIcon = Lucide.Mic,
        stopIcon = Lucide.Square,
        processingIcon = Lucide.LoaderCircle,
        turnDuration = theme.motion.durations.long * TURNS,
        ringColor = theme.colors.accent.solid,
        ringCount = RINGS,
        ringWidth = theme.borders.thick,
        ringReach = REACH,
        ringPeriod = theme.motion.durations.long * PERIODS,
        isAnimated = !theme.motion.isReduced,
        startLabel = AiTexts.speechInput.start.text(theme.formats),
        stopLabel = AiTexts.speechInput.stop.text(theme.formats),
        processingLabel = processing,
        listeningText = AiTexts.speechInput.listening.text(theme.formats),
        processingText = processing,
    )
}
