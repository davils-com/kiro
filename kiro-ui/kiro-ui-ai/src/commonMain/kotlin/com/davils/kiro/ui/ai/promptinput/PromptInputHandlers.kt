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
import androidx.compose.ui.Modifier

/**
 * What a [PromptInput] hands to the caller beyond sending: stopping an answer and taking files, which the caller reads
 * from its own clipboard, file chooser or drag and drop.
 *
 * @property onStop called when the button stops the answer, or `null` when an answer cannot be stopped.
 * @property onAttach called when the attach button is pressed, or `null` to show no attach button.
 * @property onPaste called when the keys that paste are pressed in the field, such as Ctrl+V, Cmd+V or Shift+Insert,
 * so that the caller can look for files on its clipboard; the text on it is pasted as usual. `null` to do nothing.
 * @property dropTarget a modifier for the whole prompt input that takes what is dropped onto it, such as the drop
 * target of a transfer library, which then calls [PromptInputState.attach].
 * @property onRemove called with an attachment the person removed with its cross, so that the caller can end its
 * upload, or `null` to do nothing.
 * @property onRetry called when the button tries the failed message again, which the caller knows from
 * [PromptInput]'s `onSubmit`; the text in the field stays. `null` to send the message through `onSubmit` instead, as
 * [PromptStatus.Error] describes.
 * @since 1.0.0
 */
@Immutable
public class PromptInputHandlers(
    public val onStop: (() -> Unit)? = null,
    public val onAttach: (() -> Unit)? = null,
    public val onPaste: (() -> Unit)? = null,
    public val dropTarget: Modifier = Modifier,
    public val onRemove: ((PromptAttachment) -> Unit)? = null,
    public val onRetry: (() -> Unit)? = null,
) {
    /**
     * Returns a copy of these handlers with the given values changed.
     *
     * @since 1.0.0
     */
    public fun copy(
        onStop: (() -> Unit)? = this.onStop,
        onAttach: (() -> Unit)? = this.onAttach,
        onPaste: (() -> Unit)? = this.onPaste,
        dropTarget: Modifier = this.dropTarget,
        onRemove: ((PromptAttachment) -> Unit)? = this.onRemove,
        onRetry: (() -> Unit)? = this.onRetry,
    ): PromptInputHandlers = PromptInputHandlers(
        onStop = onStop,
        onAttach = onAttach,
        onPaste = onPaste,
        dropTarget = dropTarget,
        onRemove = onRemove,
        onRetry = onRetry,
    )

    override fun equals(other: Any?): Boolean = other is PromptInputHandlers && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PromptInputHandlers(" +
        "onStop=${onStop ?: "null"}, " +
        "onAttach=${onAttach ?: "null"}, " +
        "onPaste=${onPaste ?: "null"}, " +
        "dropTarget=$dropTarget, " +
        "onRemove=${onRemove ?: "null"}, " +
        "onRetry=${onRetry ?: "null"})"

    private fun values(): List<Any?> = listOf(onStop, onAttach, onPaste, dropTarget, onRemove, onRetry)
}
