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

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.chat.ChatStyles
import com.davils.kiro.ui.ai.checkpoint.CheckpointStyles
import com.davils.kiro.ui.ai.messagebranch.MessageBranchStyles
import com.davils.kiro.ui.ai.modelselector.ModelOption
import com.davils.kiro.ui.ai.modelselector.ModelSelectorStyles
import com.davils.kiro.ui.ai.openinchat.OpenInChatStyles
import com.davils.kiro.ui.ai.promptinput.PromptAttachment
import com.davils.kiro.ui.ai.promptinput.PromptInputHandlers
import com.davils.kiro.ui.ai.promptinput.PromptInputStyles
import com.davils.kiro.ui.ai.queue.QueueStyles
import com.davils.kiro.ui.ai.suggestion.SuggestionStyles
import com.davils.kiro.ui.ai.voiceselector.VoiceOption
import com.davils.kiro.ui.ai.voiceselector.VoicePreview
import com.davils.kiro.ui.ai.voiceselector.VoiceSelectorStyles
import com.davils.kiro.ui.core.Theme

internal fun conversationSamples(): List<ValueSample> = styleSamples() + pickerSamples() + promptSamples()

private fun styleSamples(): List<ValueSample> {
    val theme = Theme.light()
    val suggestion = SuggestionStyles.Default.resolve(theme)
    val branch = MessageBranchStyles.Default.resolve(theme)
    val checkpoint = CheckpointStyles.Default.resolve(theme)
    val openInChat = OpenInChatStyles.Default.resolve(theme)
    val queue = QueueStyles.Default.resolve(theme)
    val chat = ChatStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "SuggestionStyle",
            value = suggestion,
            copy = suggestion.copy(),
            changed = suggestion.copy(gap = 1.dp),
        ),
        ValueSample(
            name = "MessageBranchStyle",
            value = branch,
            copy = branch.copy(),
            changed = branch.copy(nextLabel = "Newer"),
        ),
        ValueSample(
            name = "CheckpointStyle",
            value = checkpoint,
            copy = checkpoint.copy(),
            changed = checkpoint.copy(hint = "Back"),
        ),
        ValueSample(
            name = "OpenInChatStyle",
            value = openInChat,
            copy = openInChat.copy(),
            changed = openInChat.copy(copyLabel = "Copy"),
        ),
        ValueSample(
            name = "QueueStyle",
            value = queue,
            copy = queue.copy(),
            changed = queue.copy(doneLabel = "Finished"),
        ),
        ValueSample(name = "ChatStyle", value = chat, copy = chat.copy(), changed = chat.copy(emptyTitle = "Hello")),
    )
}

private fun pickerSamples(): List<ValueSample> {
    val theme = Theme.light()
    val model = ModelSelectorStyles.Default.resolve(theme)
    val voice = VoiceSelectorStyles.Default.resolve(theme)
    val option = ModelOption(id = "atlas", label = "Atlas", group = "Large", description = "Long answers")
    val voiceOption = VoiceOption(id = "ivy", label = "Ivy", group = "English", attributes = listOf("Calm"))
    val preview = VoicePreview(onPreview = {}, playing = "ivy")
    return listOf(
        ValueSample(
            name = "ModelSelectorStyle",
            value = model,
            copy = model.copy(),
            changed = model.copy(title = "Pick a model"),
        ),
        ValueSample(
            name = "VoiceSelectorStyle",
            value = voice,
            copy = voice.copy(),
            changed = voice.copy(stopLabel = "Stop"),
        ),
        ValueSample(name = "ModelOption", value = option, copy = option.copy(), changed = option.copy(group = "Small")),
        ValueSample(
            name = "VoiceOption",
            value = voiceOption,
            copy = voiceOption.copy(),
            changed = voiceOption.copy(description = "Warm"),
        ),
        ValueSample(
            name = "VoicePreview",
            value = preview,
            copy = preview.copy(),
            changed = preview.copy(playing = null),
        ),
    )
}

private fun promptSamples(): List<ValueSample> {
    val style = PromptInputStyles.Default.resolve(Theme.light())
    val attachment = PromptAttachment(id = "log", name = "syslog.txt")
    val handlers = PromptInputHandlers(onStop = {})
    return listOf(
        ValueSample(name = "PromptInputStyle", value = style, copy = style.copy(), changed = style.copy(gap = 1.dp)),
        ValueSample(
            name = "PromptAttachment",
            value = attachment,
            copy = attachment.copy(),
            changed = attachment.copy(description = "14 KB"),
        ),
        ValueSample(
            name = "PromptInputHandlers",
            value = handlers,
            copy = handlers.copy(),
            changed = handlers.copy(onStop = null),
        ),
    )
}
