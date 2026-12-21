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
 * @since 1.0.0
 */
@Immutable
public class PromptInputHandlers(
    public val onStop: (() -> Unit)? = null,
    public val onAttach: (() -> Unit)? = null,
    public val onPaste: (() -> Unit)? = null,
    public val dropTarget: Modifier = Modifier,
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
    ): PromptInputHandlers =
        PromptInputHandlers(onStop = onStop, onAttach = onAttach, onPaste = onPaste, dropTarget = dropTarget)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PromptInputHandlers) return false
        return onStop == other.onStop &&
            onAttach == other.onAttach &&
            onPaste == other.onPaste &&
            dropTarget == other.dropTarget
    }

    override fun hashCode(): Int {
        var result = onStop.hashCode()
        result = HASH * result + onAttach.hashCode()
        result = HASH * result + onPaste.hashCode()
        result = HASH * result + dropTarget.hashCode()
        return result
    }

    override fun toString(): String = "PromptInputHandlers(" +
        "onStop=${onStop ?: "null"}, " +
        "onAttach=${onAttach ?: "null"}, " +
        "onPaste=${onPaste ?: "null"}, " +
        "dropTarget=$dropTarget)"
}

private const val HASH: Int = 31
