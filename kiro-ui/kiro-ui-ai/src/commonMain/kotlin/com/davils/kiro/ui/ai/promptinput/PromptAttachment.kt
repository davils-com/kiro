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
import com.davils.kiro.ui.components.attachment.AttachmentState
import com.davils.kiro.ui.icons.IconGraphic

/**
 * A file or another piece that goes with the message of a [PromptInput], as the caller describes it; the prompt
 * input reads, uploads and keeps nothing itself.
 *
 * @property id what tells the attachment apart from the others; [PromptInputState.remove] goes by it.
 * @property name the name shown, such as a file name.
 * @property description a second line, such as the size, or `null` for none.
 * @property state whether the attachment is ready, still uploading or failed.
 * @property icon the icon shown in front of the name, or `null` for none.
 * @since 1.0.0
 */
@Immutable
public class PromptAttachment(
    public val id: String,
    public val name: String,
    public val description: String? = null,
    public val state: AttachmentState = AttachmentState.Done,
    public val icon: IconGraphic? = null,
) {
    /**
     * Returns a copy of this attachment with the given values changed.
     *
     * @since 1.0.0
     */
    public fun copy(
        id: String = this.id,
        name: String = this.name,
        description: String? = this.description,
        state: AttachmentState = this.state,
        icon: IconGraphic? = this.icon,
    ): PromptAttachment = PromptAttachment(id = id, name = name, description = description, state = state, icon = icon)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PromptAttachment) return false
        return id == other.id &&
            name == other.name &&
            description == other.description &&
            state == other.state &&
            icon == other.icon
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = HASH * result + name.hashCode()
        result = HASH * result + description.hashCode()
        result = HASH * result + state.hashCode()
        result = HASH * result + icon.hashCode()
        return result
    }

    override fun toString(): String = "PromptAttachment(id=$id, name=$name, description=${description ?: "null"}, " +
        "state=$state, icon=${icon ?: "null"})"
}

private const val HASH: Int = 31
