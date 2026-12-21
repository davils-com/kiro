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

package com.davils.kiro.ui.ai.fixture

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import com.davils.kiro.ui.ai.artifact.ArtifactStyles
import com.davils.kiro.ui.ai.canvas.CanvasEdge
import com.davils.kiro.ui.ai.canvas.CanvasEdgeKind
import com.davils.kiro.ui.ai.canvas.CanvasNode
import com.davils.kiro.ui.ai.canvas.CanvasStyles
import com.davils.kiro.ui.ai.context.ContextStyles
import com.davils.kiro.ui.ai.context.ContextUsage
import com.davils.kiro.ui.ai.generatedimage.GeneratedImageStyles
import com.davils.kiro.ui.ai.micselector.MicSelectorStyles
import com.davils.kiro.ui.ai.micselector.Microphone
import com.davils.kiro.ui.ai.persona.PersonaStyles
import com.davils.kiro.ui.ai.speechinput.SpeechInputStyles
import com.davils.kiro.ui.ai.transcription.TranscriptSegment
import com.davils.kiro.ui.ai.transcription.TranscriptionStyles
import com.davils.kiro.ui.core.Theme
import kotlin.time.Duration

internal fun meterSamples(): List<ValueSample> {
    val theme = Theme.light()
    val groups = listOf(
        artifactSamples(theme),
        imageSamples(theme),
        contextSamples(theme),
        transcriptionSamples(theme),
        speechSamples(theme),
        micSamples(theme),
        personaSamples(theme),
        canvasSamples(theme),
    )
    return groups.flatten()
}

private fun artifactSamples(theme: Theme): List<ValueSample> {
    val artifact = ArtifactStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "ArtifactStyle",
            value = artifact,
            copy = artifact.copy(),
            changed = artifact.copy(titleColor = Color.Red),
        ),
    )
}

private fun imageSamples(theme: Theme): List<ValueSample> {
    val image = GeneratedImageStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "GeneratedImageStyle",
            value = image,
            copy = image.copy(),
            changed = image.copy(loadingColor = Color.Red),
        ),
    )
}

private fun contextSamples(theme: Theme): List<ValueSample> {
    val usage = ContextUsage(usedTokens = 1L, maxTokens = 2L)
    val context = ContextStyles.Default.resolve(theme)
    return listOf(
        ValueSample(name = "ContextUsage", value = usage, copy = usage.copy(), changed = usage.copy(cachedTokens = 1L)),
        ValueSample(
            name = "ContextStyle",
            value = context,
            copy = context.copy(),
            changed = context.copy(normalColor = Color.Red),
        ),
    )
}

private fun transcriptionSamples(theme: Theme): List<ValueSample> {
    val segment = TranscriptSegment(start = Duration.ZERO, end = Duration.INFINITE, text = "Hello")
    val transcription = TranscriptionStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "TranscriptSegment",
            value = segment,
            copy = segment.copy(),
            changed = segment.copy(speaker = "Ada"),
        ),
        ValueSample(
            name = "TranscriptionStyle",
            value = transcription,
            copy = transcription.copy(),
            changed = transcription.copy(textColor = Color.Red),
        ),
    )
}

private fun speechSamples(theme: Theme): List<ValueSample> {
    val speech = SpeechInputStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "SpeechInputStyle",
            value = speech,
            copy = speech.copy(),
            changed = speech.copy(ringColor = Color.Red),
        ),
    )
}

private fun micSamples(theme: Theme): List<ValueSample> {
    val microphone = Microphone(id = "built-in", name = "Built-in")
    val mic = MicSelectorStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "Microphone",
            value = microphone,
            copy = microphone.copy(),
            changed = microphone.copy(isDefault = true),
        ),
        ValueSample(name = "MicSelectorStyle", value = mic, copy = mic.copy(), changed = mic.copy(label = "Mic")),
    )
}

private fun personaSamples(theme: Theme): List<ValueSample> {
    val persona = PersonaStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "PersonaStyle",
            value = persona,
            copy = persona.copy(),
            changed = persona.copy(dotCount = 1),
        ),
    )
}

private fun canvasSamples(theme: Theme): List<ValueSample> {
    val node = CanvasNode(id = "a", position = DpOffset.Zero, label = "A")
    val edge = CanvasEdge(from = "a", to = "b")
    val canvas = CanvasStyles.Default.resolve(theme)
    return listOf(
        ValueSample(name = "CanvasNode", value = node, copy = node.copy(), changed = node.copy(label = "B")),
        ValueSample(
            name = "CanvasEdge",
            value = edge,
            copy = edge.copy(),
            changed = edge.copy(kind = CanvasEdgeKind.Temporary),
        ),
        ValueSample(name = "CanvasStyle", value = canvas, copy = canvas.copy(), changed = canvas.copy(label = "C")),
    )
}
