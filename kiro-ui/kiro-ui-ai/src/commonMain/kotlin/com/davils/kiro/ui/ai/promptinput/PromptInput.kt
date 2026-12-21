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

package com.davils.kiro.ui.ai.promptinput

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.attachment.Attachment
import com.davils.kiro.ui.components.attachment.AttachmentAction
import com.davils.kiro.ui.components.attachment.AttachmentActions
import com.davils.kiro.ui.components.attachment.AttachmentContent
import com.davils.kiro.ui.components.attachment.AttachmentDescription
import com.davils.kiro.ui.components.attachment.AttachmentGroup
import com.davils.kiro.ui.components.attachment.AttachmentMedia
import com.davils.kiro.ui.components.attachment.AttachmentSize
import com.davils.kiro.ui.components.attachment.AttachmentStyleKey
import com.davils.kiro.ui.components.attachment.AttachmentTitle
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Textarea
import com.davils.kiro.ui.components.input.TextareaStyleKey
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.spinner.SpinnerStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ArrowUp
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Paperclip
import com.davils.kiro.ui.icons.lucide.RotateCcw
import com.davils.kiro.ui.icons.lucide.Square
import com.davils.kiro.ui.icons.lucide.X

/**
 * The composer of a chat: a text field that grows with what is written, the attachments that go with it, and a
 * toolbar with an attach button, the caller's tools and a button that sends, stops or tries again.
 *
 * Enter sends the message, Shift+Enter breaks the line; no other key sends, and no key sends while an input method
 * composes a word. Nothing is sent while the [status] is [PromptStatus.Submitted] or [PromptStatus.Streaming]; the
 * button then stops the answer through [PromptInputHandlers.onStop]. The prompt input clears nothing itself: the
 * caller usually calls [PromptInputState.clear] in [onSubmit].
 *
 * Attachments come from the caller, who reads its clipboard on [PromptInputHandlers.onPaste], its drop target given as
 * [PromptInputHandlers.dropTarget] or its file chooser on [PromptInputHandlers.onAttach], and adds them with
 * [PromptInputState.attach].
 *
 * @param state the text and the attachments.
 * @param onSubmit called with the text and the attachments to send.
 * @param modifier the modifier of the prompt input, which fills the available width.
 * @param status where the conversation stands, which decides what the button does.
 * @param handlers stopping an answer and taking files.
 * @param enabled whether text can be written and sent.
 * @param style the look and the texts of the prompt input.
 * @param tools more buttons for the toolbar, such as a model selector trigger, shown after the attach button.
 * @since 1.0.0
 */
@Composable
public fun PromptInput(
    state: PromptInputState,
    onSubmit: (text: String, attachments: List<PromptAttachment>) -> Unit,
    modifier: Modifier = Modifier,
    status: PromptStatus = PromptStatus.Ready,
    handlers: PromptInputHandlers = PromptInputHandlers(),
    enabled: Boolean = true,
    style: PromptInputStyle = promptInputStyle(),
    tools: @Composable RowScope.() -> Unit = {},
) {
    var hasFocus by remember { mutableStateOf(false) }
    val ring = style.focusRing.takeIf { hasFocus }
    val isReady = status == PromptStatus.Ready || status == PromptStatus.Error
    val submit = { onSubmit(state.text, state.attachments) }
    val keys = PromptKeys(
        canSubmit = { enabled && isReady && !state.isEmpty },
        submit = submit,
        paste = { handlers.onPaste?.invoke() },
    )
    Column(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .then(handlers.dropTarget)
                .surface(shape = style.shape, color = style.container, border = style.border, ring = ring)
                .onFocusChanged { focus -> hasFocus = focus.hasFocus },
        ),
    ) {
        if (state.attachments.isNotEmpty()) {
            Attachments(state = state, style = style)
        }
        Textarea(
            value = state.text,
            onValueChange = { text -> state.text = text },
            modifier = Modifier.fillMaxWidth().onPreviewKeyEvent(keys::handle),
            placeholder = style.placeholder,
            enabled = enabled,
            style = style.field,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(style.padding),
            horizontalArrangement = Arrangement.spacedBy(style.gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            handlers.onAttach?.let { attach ->
                Button(
                    onClick = attach,
                    modifier = Modifier.semantics { contentDescription = style.attachLabel },
                    variant = ButtonVariant.Ghost,
                    size = ButtonSize.IconSm,
                    enabled = enabled,
                    style = style.tool,
                ) { Icon(style.attachIcon, IconPlacement.Inline) }
            }
            tools()
            Spacer(modifier = Modifier.weight(1f))
            SubmitButton(
                status = status,
                isEnabled = enabled && (status == PromptStatus.Error || !state.isEmpty),
                onSubmit = submit,
                onStop = handlers.onStop.takeIf { enabled },
                style = style,
            )
        }
    }
}

@Composable
private fun Attachments(state: PromptInputState, style: PromptInputStyle) {
    AttachmentGroup(modifier = Modifier.padding(horizontal = style.padding), style = style.attachment) {
        state.attachments.forEach { attachment ->
            Attachment(state = attachment.state, size = AttachmentSize.Sm, style = style.attachment) {
                attachment.icon?.let { icon -> AttachmentMedia { Icon(icon = icon, contentDescription = null) } }
                AttachmentContent {
                    AttachmentTitle(text = attachment.name)
                    attachment.description?.let { line -> AttachmentDescription(text = line) }
                }
                AttachmentActions {
                    AttachmentAction(
                        onClick = { state.remove(attachment.id) },
                        icon = style.removeIcon,
                        contentDescription = style.removeLabel(attachment.name),
                    )
                }
            }
        }
    }
}

@Composable
private fun SubmitButton(
    status: PromptStatus,
    isEnabled: Boolean,
    onSubmit: () -> Unit,
    onStop: (() -> Unit)?,
    style: PromptInputStyle,
) {
    val isBusy = status == PromptStatus.Submitted || status == PromptStatus.Streaming
    val label = labelOf(status = status, style = style)
    val icon = iconOf(status = status, style = style)
    Button(
        onClick = { (onStop.takeIf { isBusy } ?: onSubmit).invoke() },
        modifier = Modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Default,
        size = ButtonSize.IconSm,
        enabled = (onStop != null).takeIf { isBusy } ?: isEnabled,
        style = style.submit,
    ) {
        if (status == PromptStatus.Submitted) {
            Spinner(contentDescription = label, style = style.spinner)
        }
        if (status != PromptStatus.Submitted) {
            Icon(icon, IconPlacement.Inline)
        }
    }
}

private fun labelOf(status: PromptStatus, style: PromptInputStyle): String = when (status) {
    PromptStatus.Ready -> style.submitLabel
    PromptStatus.Submitted -> style.stopLabel
    PromptStatus.Streaming -> style.stopLabel
    PromptStatus.Error -> style.retryLabel
}

private fun iconOf(status: PromptStatus, style: PromptInputStyle): IconGraphic = when (status) {
    PromptStatus.Ready -> style.submitIcon
    PromptStatus.Submitted -> style.stopIcon
    PromptStatus.Streaming -> style.stopIcon
    PromptStatus.Error -> style.retryIcon
}

internal fun defaultPromptInputStyle(theme: Theme): PromptInputStyle {
    val colors = theme.colors
    val formats = theme.formats
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val textarea = theme.components.resolve(TextareaStyleKey, theme).resolve(theme)
    val clear = StateValue(default = Color.Transparent)
    return PromptInputStyle(
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.field),
        focusRing = Border(width = theme.focusRing.width, color = colors.stroke.focus),
        shape = theme.radii.shape(theme.radii.xl),
        padding = theme.sizes.sm.gap,
        gap = theme.sizes.xs.gap,
        field = textarea.copy(
            minHeight = theme.spacing(steps = 12f),
            maxHeight = theme.spacing(steps = 48f),
            borderWidth = 0.dp,
            ringWidth = 0.dp,
            colors = textarea.colors.copy(container = clear, border = clear, ring = clear),
        ),
        attachment = theme.components.resolve(AttachmentStyleKey, theme).resolve(theme, AttachmentSize.Sm),
        tool = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        submit = buttons.resolve(theme, ButtonVariant.Default, ButtonSize.IconSm).copy(shape = CircleShape),
        spinner = theme.components.resolve(SpinnerStyleKey, theme).resolve(theme),
        attachIcon = Lucide.Paperclip,
        submitIcon = Lucide.ArrowUp,
        stopIcon = Lucide.Square,
        retryIcon = Lucide.RotateCcw,
        removeIcon = Lucide.X,
        placeholder = AiTexts.promptInput.placeholder.text(formats),
        submitLabel = AiTexts.promptInput.submit.text(formats),
        stopLabel = AiTexts.promptInput.stop.text(formats),
        retryLabel = AiTexts.promptInput.retry.text(formats),
        attachLabel = AiTexts.promptInput.attach.text(formats),
        removeLabel = PromptTexts(formats)::remove,
    )
}
