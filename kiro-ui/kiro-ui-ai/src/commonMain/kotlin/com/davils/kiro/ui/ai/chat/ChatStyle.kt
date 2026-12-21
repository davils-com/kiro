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

package com.davils.kiro.ui.ai.chat

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.empty.EmptyStyle
import com.davils.kiro.ui.components.messagescroller.MessageScrollerStyle
import com.davils.kiro.ui.components.separator.SeparatorStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [Chat].
 *
 * @property container the fill behind the chat.
 * @property padding the space around the header, the messages and the composer.
 * @property contentMaxWidth the greatest width of the messages and the composer, which stay centred in a wider chat and
 * grow with the text.
 * @property separator the look of the line below the header.
 * @property scroller the look of the list of messages, which follows the newest one.
 * @property empty the look of what a chat without messages shows.
 * @property emptyIcon the icon of a chat without messages.
 * @property emptyTitle the title of a chat without messages.
 * @property emptyDescription the line below the title of a chat without messages.
 * @since 1.0.0
 */
@Immutable
public class ChatStyle(
    public val container: Color,
    public val padding: Dp,
    public val contentMaxWidth: Dp,
    public val separator: SeparatorStyle,
    public val scroller: MessageScrollerStyle,
    public val empty: EmptyStyle,
    public val emptyIcon: IconGraphic,
    public val emptyTitle: String,
    public val emptyDescription: String,
) {
    /**
     * Returns a copy of this [ChatStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        container: Color = this.container,
        padding: Dp = this.padding,
        contentMaxWidth: Dp = this.contentMaxWidth,
        separator: SeparatorStyle = this.separator,
        scroller: MessageScrollerStyle = this.scroller,
        empty: EmptyStyle = this.empty,
        emptyIcon: IconGraphic = this.emptyIcon,
        emptyTitle: String = this.emptyTitle,
        emptyDescription: String = this.emptyDescription,
    ): ChatStyle = ChatStyle(
        container = container,
        padding = padding,
        contentMaxWidth = contentMaxWidth,
        separator = separator,
        scroller = scroller,
        empty = empty,
        emptyIcon = emptyIcon,
        emptyTitle = emptyTitle,
        emptyDescription = emptyDescription,
    )

    override fun equals(other: Any?): Boolean = other is ChatStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ChatStyle(" +
        "container=$container, " +
        "padding=$padding, " +
        "contentMaxWidth=$contentMaxWidth, " +
        "separator=$separator, " +
        "scroller=$scroller, " +
        "empty=$empty, " +
        "emptyIcon=$emptyIcon, " +
        "emptyTitle=$emptyTitle, " +
        "emptyDescription=$emptyDescription)"

    private fun values(): List<Any?> = listOf(
        container,
        padding,
        contentMaxWidth,
        separator,
        scroller,
        empty,
        emptyIcon,
        emptyTitle,
        emptyDescription,
    )
}
