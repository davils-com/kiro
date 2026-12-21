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

package com.davils.kiro.ui.ai.openinchat

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.icons.IconGraphic

/**
 * A chat an [OpenInChat] menu offers to open a prompt in, such as an assistant of the application or of the team.
 * Kiro knows no chat of its own: the caller names each one, gives it an icon and opens the prompt there.
 *
 * @property label the name of the chat in the menu.
 * @property onOpen called with the prompt when the chat is chosen.
 * @property icon the icon before the name, or `null` for none.
 * @since 1.0.0
 */
@Immutable
public class OpenInChatTarget(
    public val label: String,
    public val onOpen: (prompt: String) -> Unit,
    public val icon: IconGraphic? = null,
) {
    /**
     * Returns a copy of this [OpenInChatTarget] with the given values replaced and every other value kept.
     *
     * @param label the new value of [label].
     * @param onOpen the new value of [onOpen].
     * @param icon the new value of [icon].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        label: String = this.label,
        onOpen: (prompt: String) -> Unit = this.onOpen,
        icon: IconGraphic? = this.icon,
    ): OpenInChatTarget = OpenInChatTarget(label = label, onOpen = onOpen, icon = icon)

    override fun equals(other: Any?): Boolean = other is OpenInChatTarget && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "OpenInChatTarget(label=$label, onOpen=$onOpen, icon=${icon ?: "null"})"

    private fun values(): List<Any?> = listOf(label, onOpen, icon)
}
