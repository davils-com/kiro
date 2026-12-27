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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * What a [PromptInput] holds: the text being written and the attachments that go with it.
 *
 * The caller adds attachments, such as those dropped or pasted onto the prompt input, reports the progress of their
 * upload with [update], and usually clears the state once a message was sent.
 *
 * @param text the text at first.
 * @param attachments the attachments at first.
 * @since 1.0.0
 */
@Stable
public class PromptInputState(text: String = "", attachments: List<PromptAttachment> = emptyList()) {
    /**
     * The text being written.
     *
     * @since 1.0.0
     */
    public var text: String by mutableStateOf(text)

    /**
     * The attachments that go with the text, in the order they were added.
     *
     * @since 1.0.0
     */
    public var attachments: List<PromptAttachment> by mutableStateOf(attachments)
        private set

    /**
     * Whether there is nothing to send: the text is blank and there are no attachments.
     *
     * @since 1.0.0
     */
    public val isEmpty: Boolean get() = text.isBlank() && attachments.isEmpty()

    /**
     * Adds [attachment], or replaces the attachment with the same [PromptAttachment.id].
     *
     * It adds the attachment again when it was removed or sent meanwhile, so report the progress of an upload with
     * [update].
     *
     * @since 1.0.0
     */
    public fun attach(attachment: PromptAttachment) {
        val index = attachments.indexOfFirst { present -> present.id == attachment.id }
        if (index < 0) {
            attachments = attachments + attachment
            return
        }
        attachments = attachments.toMutableList().also { list -> list[index] = attachment }
    }

    /**
     * Replaces the attachment with the same [PromptAttachment.id], such as when its upload finished. Nothing happens
     * when it is no longer there, because the person removed it or the message was sent.
     *
     * @param attachment the new state of the attachment.
     * @since 1.0.0
     */
    public fun update(attachment: PromptAttachment) {
        if (attachments.any { present -> present.id == attachment.id }) attach(attachment)
    }

    /**
     * Removes the attachment with the given [PromptAttachment.id], if there is one.
     *
     * @since 1.0.0
     */
    public fun remove(id: String) {
        attachments = attachments.filterNot { present -> present.id == id }
    }

    /**
     * Empties the text and removes every attachment.
     *
     * @since 1.0.0
     */
    public fun clear() {
        text = ""
        attachments = emptyList()
    }

    override fun toString(): String =
        "PromptInputState(text=${text.length} characters, attachments=${attachments.size})"
}

/**
 * Remembers a [PromptInputState] across recompositions.
 *
 * @param text the text at first.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberPromptInputState(text: String = ""): PromptInputState = remember { PromptInputState(text = text) }
