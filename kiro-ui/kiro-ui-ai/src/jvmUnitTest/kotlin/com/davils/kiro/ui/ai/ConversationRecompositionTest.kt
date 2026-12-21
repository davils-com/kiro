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

package com.davils.kiro.ui.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.chat.Chat
import com.davils.kiro.ui.ai.chat.chatStyle
import com.davils.kiro.ui.ai.checkpoint.Checkpoint
import com.davils.kiro.ui.ai.checkpoint.checkpointStyle
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.messagebranch.MessageBranch
import com.davils.kiro.ui.ai.messagebranch.MessageBranchSelector
import com.davils.kiro.ui.ai.messagebranch.messageBranchStyle
import com.davils.kiro.ui.ai.modelselector.ModelOption
import com.davils.kiro.ui.ai.modelselector.ModelSelector
import com.davils.kiro.ui.ai.modelselector.ModelSelectorTrigger
import com.davils.kiro.ui.ai.modelselector.modelSelectorStyle
import com.davils.kiro.ui.ai.openinchat.OpenInChat
import com.davils.kiro.ui.ai.openinchat.OpenInChatTarget
import com.davils.kiro.ui.ai.openinchat.openInChatStyle
import com.davils.kiro.ui.ai.promptinput.PromptAttachment
import com.davils.kiro.ui.ai.promptinput.PromptInput
import com.davils.kiro.ui.ai.promptinput.PromptInputHandlers
import com.davils.kiro.ui.ai.promptinput.PromptStatus
import com.davils.kiro.ui.ai.promptinput.promptInputStyle
import com.davils.kiro.ui.ai.promptinput.rememberPromptInputState
import com.davils.kiro.ui.ai.queue.Queue
import com.davils.kiro.ui.ai.queue.QueueItem
import com.davils.kiro.ui.ai.queue.QueueItemAction
import com.davils.kiro.ui.ai.queue.QueueItemState
import com.davils.kiro.ui.ai.queue.QueueSection
import com.davils.kiro.ui.ai.queue.queueStyle
import com.davils.kiro.ui.ai.suggestion.Suggestion
import com.davils.kiro.ui.ai.suggestion.Suggestions
import com.davils.kiro.ui.ai.suggestion.suggestionStyle
import com.davils.kiro.ui.ai.voiceselector.VoiceOption
import com.davils.kiro.ui.ai.voiceselector.VoicePreview
import com.davils.kiro.ui.ai.voiceselector.VoiceSelector
import com.davils.kiro.ui.ai.voiceselector.voiceSelectorStyle
import com.davils.kiro.ui.components.message.MessageAlign
import com.davils.kiro.ui.components.messagescroller.rememberMessageScrollerState
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.FileText
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import io.kotest.core.spec.style.FunSpec

private const val SECTION: String = "Queued"
private const val CHANGED: Int = 2
private const val HEIGHT: Int = 360

private val models: List<ModelOption> = listOf(ModelOption(id = "atlas", label = "Atlas", group = "Large"))
private val voices: List<VoiceOption> = listOf(VoiceOption(id = "ivy", label = "Ivy", group = "English"))
private val targets: List<OpenInChatTarget> = listOf(OpenInChatTarget(label = "Team", onOpen = {}))

@OptIn(ExperimentalTestApi::class)
class ConversationRecompositionTest : FunSpec({
    test("keeps the views when nothing changes and follows every argument that changes") {
        runComposeUiTest {
            val tick = mutableIntStateOf(0)
            setContent {
                Themed {
                    val isChanged = tick.intValue >= CHANGED
                    val label = "B".takeIf { isChanged } ?: "A"
                    Column {
                        Suggestions(modifier = Modifier, style = suggestionStyle()) {
                            Suggestion(
                                suggestion = label,
                                onClick = {},
                                modifier = Modifier,
                                enabled = !isChanged,
                                style = suggestionStyle(),
                            ) { Text(label) }
                        }
                        MessageBranch(
                            count = 2,
                            selected = tick.intValue.coerceAtMost(maximumValue = 1),
                            onSelectedChange = {},
                            modifier = Modifier,
                            align = MessageAlign.End,
                            style = messageBranchStyle(),
                        ) { index -> Text("Version $index") }
                        MessageBranchSelector(
                            count = 2,
                            selected = 0,
                            onSelectedChange = {},
                            modifier = Modifier,
                            style = messageBranchStyle(),
                        )
                        Checkpoint(
                            onRestore = {},
                            modifier = Modifier,
                            label = label,
                            enabled = !isChanged,
                            style = checkpointStyle(),
                        ) { Text("mark") }
                        OpenInChat(
                            prompt = label,
                            targets = targets,
                            modifier = Modifier,
                            onCopy = null,
                            enabled = !isChanged,
                            style = openInChatStyle(),
                        ) { _ -> Text(text = "Open $label", modifier = Modifier) }
                        Queue(modifier = Modifier, style = queueStyle()) {
                            QueueSection(
                                title = SECTION,
                                count = tick.intValue,
                                modifier = Modifier,
                                initiallyExpanded = true,
                                style = queueStyle(),
                            ) {
                                QueueItem(
                                    text = label,
                                    modifier = Modifier,
                                    state = QueueItemState.Done.takeIf { isChanged } ?: QueueItemState.Active,
                                    description = label,
                                    style = queueStyle(),
                                    attachments = null,
                                ) {
                                    QueueItemAction(
                                        onClick = {},
                                        icon = Lucide.X,
                                        label = "Remove $label",
                                        modifier = Modifier,
                                        style = queueStyle(),
                                    )
                                }
                            }
                        }
                        ModelSelectorTrigger(
                            onClick = {},
                            selected = models.first().takeIf { isChanged },
                            modifier = Modifier,
                            enabled = !isChanged,
                            style = modelSelectorStyle(),
                        )
                    }
                }
            }

            onNodeWithText(SECTION).requestFocus()
            tick.intValue = 1
            waitForIdle()
            tick.intValue = CHANGED
            waitForIdle()
        }
    }

    test("keeps the composer, the chat and the dialogs when nothing changes and follows what changes") {
        runComposeUiTest {
            val tick = mutableIntStateOf(0)
            setContent {
                Themed {
                    val isChanged = tick.intValue >= CHANGED
                    val status = PromptStatus.Streaming.takeIf { isChanged } ?: PromptStatus.Ready
                    val state = rememberPromptInputState(text = "Check")
                    state.attach(PromptAttachment(id = "log", name = "syslog.txt", icon = Lucide.FileText))
                    Chat(
                        modifier = Modifier.height(HEIGHT.dp),
                        state = rememberMessageScrollerState(),
                        isEmpty = false,
                        style = chatStyle(),
                        header = null,
                        composer = {
                            PromptInput(
                                state = state,
                                onSubmit = { _, _ -> },
                                modifier = Modifier,
                                status = status,
                                handlers = PromptInputHandlers(onStop = null, onAttach = null),
                                enabled = !isChanged,
                                style = promptInputStyle(),
                            ) { Text("tools") }
                        },
                    ) { Text("message $isChanged") }
                    ModelSelector(
                        open = !isChanged,
                        onOpenChange = {},
                        models = models,
                        selected = null,
                        onSelect = {},
                        modifier = Modifier,
                        style = modelSelectorStyle(),
                        logo = null,
                    )
                    VoiceSelector(
                        open = isChanged,
                        onOpenChange = {},
                        voices = voices,
                        selected = "ivy",
                        onSelect = {},
                        modifier = Modifier,
                        preview = VoicePreview(onPreview = {}, playing = null),
                        style = voiceSelectorStyle(),
                    )
                }
            }

            tick.intValue = 1
            waitForIdle()
            tick.intValue = CHANGED
            waitForIdle()
            onNodeWithText("Ivy").assertExists()
        }
    }
})
