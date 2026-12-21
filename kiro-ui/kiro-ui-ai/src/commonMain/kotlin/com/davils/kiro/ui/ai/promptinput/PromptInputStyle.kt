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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.attachment.AttachmentStyle
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.input.InputStyle
import com.davils.kiro.ui.components.spinner.SpinnerStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [PromptInput].
 *
 * @property container the fill of the prompt input.
 * @property border the line around the prompt input.
 * @property focusRing the ring around the prompt input while the focus is in it.
 * @property shape the shape of the prompt input.
 * @property padding the space between the edge of the prompt input and its attachments and toolbar.
 * @property gap the space between the buttons of the toolbar.
 * @property field the look of the text field, without a line or a fill of its own; its least and greatest height decide
 * when it scrolls.
 * @property attachment the look of the attachments above the text field.
 * @property tool the look of the button that attaches files.
 * @property submit the look of the button that sends, stops or tries again.
 * @property spinner the look of the spinner in the button while the message is sent.
 * @property attachIcon the icon of the button that attaches files.
 * @property submitIcon the icon of the button that sends the message.
 * @property stopIcon the icon of the button that stops the answer.
 * @property retryIcon the icon of the button that tries again after an error.
 * @property removeIcon the icon of the button that removes an attachment.
 * @property placeholder the text of the empty field.
 * @property submitLabel the spoken label of the button that sends the message.
 * @property stopLabel the spoken label of the button that stops the answer.
 * @property retryLabel the spoken label of the button that tries again after an error.
 * @property attachLabel the spoken label of the button that attaches files.
 * @property removeLabel the spoken label of the button that removes the named attachment.
 * @since 1.0.0
 */
@Immutable
public class PromptInputStyle(
    public val container: Color,
    public val border: Border,
    public val focusRing: Border,
    public val shape: Shape,
    public val padding: Dp,
    public val gap: Dp,
    public val field: InputStyle,
    public val attachment: AttachmentStyle,
    public val tool: ButtonStyle,
    public val submit: ButtonStyle,
    public val spinner: SpinnerStyle,
    public val attachIcon: IconGraphic,
    public val submitIcon: IconGraphic,
    public val stopIcon: IconGraphic,
    public val retryIcon: IconGraphic,
    public val removeIcon: IconGraphic,
    public val placeholder: String,
    public val submitLabel: String,
    public val stopLabel: String,
    public val retryLabel: String,
    public val attachLabel: String,
    public val removeLabel: (name: String) -> String,
) {
    /**
     * Returns a copy of this [PromptInputStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        border: Border = this.border,
        focusRing: Border = this.focusRing,
        shape: Shape = this.shape,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        field: InputStyle = this.field,
        attachment: AttachmentStyle = this.attachment,
        tool: ButtonStyle = this.tool,
        submit: ButtonStyle = this.submit,
        spinner: SpinnerStyle = this.spinner,
        attachIcon: IconGraphic = this.attachIcon,
        submitIcon: IconGraphic = this.submitIcon,
        stopIcon: IconGraphic = this.stopIcon,
        retryIcon: IconGraphic = this.retryIcon,
        removeIcon: IconGraphic = this.removeIcon,
        placeholder: String = this.placeholder,
        submitLabel: String = this.submitLabel,
        stopLabel: String = this.stopLabel,
        retryLabel: String = this.retryLabel,
        attachLabel: String = this.attachLabel,
        removeLabel: (name: String) -> String = this.removeLabel,
    ): PromptInputStyle = PromptInputStyle(
        container = container,
        border = border,
        focusRing = focusRing,
        shape = shape,
        padding = padding,
        gap = gap,
        field = field,
        attachment = attachment,
        tool = tool,
        submit = submit,
        spinner = spinner,
        attachIcon = attachIcon,
        submitIcon = submitIcon,
        stopIcon = stopIcon,
        retryIcon = retryIcon,
        removeIcon = removeIcon,
        placeholder = placeholder,
        submitLabel = submitLabel,
        stopLabel = stopLabel,
        retryLabel = retryLabel,
        attachLabel = attachLabel,
        removeLabel = removeLabel,
    )

    override fun equals(other: Any?): Boolean = other is PromptInputStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PromptInputStyle(" +
        "container=$container, " +
        "border=$border, " +
        "focusRing=$focusRing, " +
        "shape=$shape, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "field=$field, " +
        "attachment=$attachment, " +
        "tool=$tool, " +
        "submit=$submit, " +
        "spinner=$spinner, " +
        "attachIcon=$attachIcon, " +
        "submitIcon=$submitIcon, " +
        "stopIcon=$stopIcon, " +
        "retryIcon=$retryIcon, " +
        "removeIcon=$removeIcon, " +
        "placeholder=$placeholder, " +
        "submitLabel=$submitLabel, " +
        "stopLabel=$stopLabel, " +
        "retryLabel=$retryLabel, " +
        "attachLabel=$attachLabel, " +
        "removeLabel=$removeLabel)"

    private fun values(): List<Any?> = listOf(
        container,
        border,
        focusRing,
        shape,
        padding,
        gap,
        field,
        attachment,
        tool,
        submit,
        spinner,
        attachIcon,
        submitIcon,
        stopIcon,
        retryIcon,
        removeIcon,
        placeholder,
        submitLabel,
        stopLabel,
        retryLabel,
        attachLabel,
        removeLabel,
    )
}
