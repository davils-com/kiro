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

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.artifact.Artifact
import com.davils.kiro.ui.ai.artifact.ArtifactAction
import com.davils.kiro.ui.ai.artifact.ArtifactCloseAction
import com.davils.kiro.ui.ai.artifact.ArtifactCopyAction
import com.davils.kiro.ui.ai.artifact.ArtifactDownloadAction
import com.davils.kiro.ui.ai.artifact.ArtifactRegenerateAction
import com.davils.kiro.ui.ai.artifact.artifactStyle
import com.davils.kiro.ui.ai.canvas.CanvasControls
import com.davils.kiro.ui.ai.canvas.CanvasEdge
import com.davils.kiro.ui.ai.canvas.CanvasEdgeKind
import com.davils.kiro.ui.ai.canvas.CanvasNode
import com.davils.kiro.ui.ai.canvas.CanvasPanel
import com.davils.kiro.ui.ai.canvas.NodeCanvas
import com.davils.kiro.ui.ai.canvas.canvasStyle
import com.davils.kiro.ui.ai.canvas.rememberNodeCanvasState
import com.davils.kiro.ui.ai.context.Context
import com.davils.kiro.ui.ai.context.ContextUsage
import com.davils.kiro.ui.ai.context.contextStyle
import com.davils.kiro.ui.ai.generatedimage.GeneratedImage
import com.davils.kiro.ui.ai.generatedimage.generatedImageStyle
import com.davils.kiro.ui.ai.micselector.MicSelector
import com.davils.kiro.ui.ai.micselector.Microphone
import com.davils.kiro.ui.ai.micselector.micSelectorStyle
import com.davils.kiro.ui.ai.persona.Persona
import com.davils.kiro.ui.ai.persona.PersonaState
import com.davils.kiro.ui.ai.persona.personaStyle
import com.davils.kiro.ui.ai.speechinput.SpeechInput
import com.davils.kiro.ui.ai.speechinput.SpeechInputState
import com.davils.kiro.ui.ai.speechinput.speechInputStyle
import com.davils.kiro.ui.ai.transcription.TranscriptSegment
import com.davils.kiro.ui.ai.transcription.Transcription
import com.davils.kiro.ui.ai.transcription.transcriptionStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Share
import io.kotest.core.spec.style.FunSpec
import kotlin.time.Duration.Companion.seconds

private const val LARGE: Long = 1_000L
private const val SMALL: Long = 10L

private val segments: List<TranscriptSegment> = listOf(
    TranscriptSegment(start = 0.seconds, end = 2.seconds, text = "One", speaker = "Ada"),
    TranscriptSegment(start = 2.seconds, end = 4.seconds, text = "Two"),
)

private val microphones: List<Microphone> = listOf(Microphone(id = "a", name = "A", isDefault = true))

private val nodes: List<CanvasNode> = listOf(
    CanvasNode(id = "a", position = DpOffset(x = 0.dp, y = 0.dp), label = "A"),
    CanvasNode(id = "b", position = DpOffset(x = 200.dp, y = 40.dp), label = "B"),
)

private val edges: List<CanvasEdge> = listOf(
    CanvasEdge(from = "a", to = "b", kind = CanvasEdgeKind.Animated),
    CanvasEdge(from = "a", to = "b", kind = CanvasEdgeKind.Temporary),
    CanvasEdge(from = "a", to = "missing"),
)

class RecomposingTest : FunSpec({
    test("artifacts skip unchanged arguments and follow changed ones") {
        runRecomposing { round ->
            val style = artifactStyle()
            Artifact(
                title = "Title $round",
                modifier = Modifier,
                description = "About",
                style = style,
                actions = {
                    ArtifactAction(
                        icon = Lucide.Share,
                        label = "Share",
                        onClick = {},
                        modifier = Modifier,
                        enabled = false,
                        style = style,
                    )
                    ArtifactCopyAction(onClick = {}, modifier = Modifier, style = style)
                    ArtifactDownloadAction(onClick = {}, modifier = Modifier, style = style)
                    ArtifactRegenerateAction(onClick = {}, modifier = Modifier, style = style)
                    ArtifactCloseAction(onClick = {}, modifier = Modifier, style = style)
                },
            ) { Text(text = "Body") }
        }
    }

    test("generated images skip unchanged arguments and follow changed ones") {
        runRecomposing { round ->
            val style = generatedImageStyle()
            GeneratedImage(
                painter = ColorPainter(Color.Red).takeIf { round > 0 },
                description = "Picture",
                modifier = Modifier.width(100.dp),
                style = style,
                actions = { Text(text = "Act") },
            )
            GeneratedImage(
                description = "Slot",
                isLoading = round == 0,
                modifier = Modifier,
                style = style,
                actions = null,
            ) { Text(text = "Content") }
        }
    }

    test("context meters skip unchanged arguments and follow changed ones") {
        runRecomposing { round ->
            val usage = ContextUsage(usedTokens = SMALL * round, maxTokens = LARGE, cachedTokens = SMALL)
            Context(usage = usage, modifier = Modifier, style = contextStyle())
        }
    }

    test("transcriptions skip unchanged arguments and follow changed ones") {
        runRecomposing { round ->
            Transcription(
                segments = segments,
                currentTime = round.seconds,
                onSeek = {},
                modifier = Modifier,
                style = transcriptionStyle(),
            )
        }
    }

    test("speech inputs skip unchanged arguments and follow changed ones, also while they move") {
        runRecomposing(theme = Theme.light()) { round ->
            val state = SpeechInputState.entries[round % SpeechInputState.entries.size]
            SpeechInput(state = state, onToggle = {}, modifier = Modifier, enabled = true, style = speechInputStyle())
            SpeechInput(state = SpeechInputState.Listening, onToggle = {})
        }
    }

    test("mic selectors skip unchanged arguments and follow changed ones") {
        runRecomposing { round ->
            MicSelector(
                devices = microphones,
                selected = microphones.first().takeIf { round > 0 },
                onSelectedChange = {},
                modifier = Modifier,
                hasPermission = true,
                onRequestPermission = null,
                style = micSelectorStyle(),
            )
            MicSelector(devices = microphones, selected = null, onSelectedChange = {}, hasPermission = round > 0)
        }
    }

    test("personas skip unchanged arguments and follow changed ones, also while they move") {
        runRecomposing(theme = Theme.light()) { round ->
            Persona(state = PersonaState.entries[round], modifier = Modifier, style = personaStyle())
        }
    }

    test("canvases skip unchanged arguments and follow changed ones, also while they move") {
        runRecomposing(theme = Theme.light()) { round ->
            val state = rememberNodeCanvasState()
            val style = canvasStyle()
            NodeCanvas(
                nodes = nodes.take(round + 1),
                edges = edges,
                onNodeMove = { _, _ -> },
                modifier = Modifier.width(400.dp),
                state = state,
                style = style,
                overlay = {
                    CanvasControls(state = state, modifier = Modifier, style = style)
                    CanvasPanel(modifier = Modifier, style = style) { Text(text = "Panel") }
                },
            ) { node -> Text(text = node.label) }
        }
    }
})
