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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyStyleKey
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.messagescroller.MessageScroller
import com.davils.kiro.ui.components.messagescroller.MessageScrollerState
import com.davils.kiro.ui.components.messagescroller.MessageScrollerStyleKey
import com.davils.kiro.ui.components.messagescroller.rememberMessageScrollerState
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.separator.SeparatorStyleKey
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.MessageSquare

/**
 * Lays out a conversation with an assistant: an optional header, the messages, which follow the newest one and offer
 * a button back to it, and the composer below them, such as a [com.davils.kiro.ui.ai.promptinput.PromptInput].
 *
 * The chat fills the space it is given; the messages and the composer stay centred within the greatest width of the
 * style. While [isEmpty] is `true` the chat shows [empty] in place of the messages.
 *
 * @param modifier the modifier of the chat.
 * @param state the scroll state of the messages, to scroll to the end or to ask whether it is shown.
 * @param isEmpty whether there are no messages yet, which shows [empty].
 * @param style the look and the texts of the chat.
 * @param header what is shown above the messages, such as a title and actions, or `null` for nothing.
 * @param empty what a chat without messages shows; by default a short invitation to begin.
 * @param composer what is shown below the messages, usually a prompt input, or `null` for nothing.
 * @param messages the messages, usually `Message`s, `Checkpoint`s and the parts of an answer.
 * @since 1.0.0
 */
@Composable
public fun Chat(
    modifier: Modifier = Modifier,
    state: MessageScrollerState = rememberMessageScrollerState(),
    isEmpty: Boolean = false,
    style: ChatStyle = chatStyle(),
    header: (@Composable () -> Unit)? = null,
    empty: @Composable () -> Unit = { ChatEmpty(style = style) },
    composer: (@Composable () -> Unit)? = null,
    messages: @Composable ColumnScope.() -> Unit,
) {
    val width = Modifier.widthIn(max = style.contentMaxWidth.scaledWithText()).fillMaxWidth()
    Column(modifier = modifier.then(Modifier.fillMaxSize().background(style.container))) {
        header?.let { content ->
            Box(modifier = Modifier.fillMaxWidth().padding(style.padding)) { content() }
            Separator(style = style.separator)
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            if (isEmpty) {
                EmptyArea(padding = style.padding, content = empty)
            }
            if (!isEmpty) {
                MessageScroller(
                    modifier = width.padding(horizontal = style.padding).padding(top = style.padding),
                    state = state,
                    style = style.scroller,
                    content = messages,
                )
            }
        }
        composer?.let { content ->
            Box(modifier = Modifier.fillMaxWidth().padding(style.padding), contentAlignment = Alignment.Center) {
                Box(modifier = width) { content() }
            }
        }
    }
}

@Composable
private fun EmptyArea(padding: Dp, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val least = maxHeight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = least)
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

@Composable
private fun ChatEmpty(style: ChatStyle) {
    Empty(style = style.empty) {
        EmptyHeader {
            EmptyMedia { Icon(icon = style.emptyIcon, contentDescription = null) }
            EmptyTitle(text = style.emptyTitle)
            EmptyDescription(text = style.emptyDescription)
        }
    }
}

internal fun defaultChatStyle(theme: Theme): ChatStyle {
    val components = theme.components
    val formats = theme.formats
    val empty = components.resolve(EmptyStyleKey, theme).resolve(theme)
    return ChatStyle(
        container = theme.colors.surface.canvas,
        padding = theme.sizes.md.gap,
        contentMaxWidth = theme.spacing(steps = 180f),
        separator = components.resolve(SeparatorStyleKey, theme).resolve(theme),
        scroller = components.resolve(MessageScrollerStyleKey, theme).resolve(theme),
        empty = empty.copy(border = null),
        emptyIcon = Lucide.MessageSquare,
        emptyTitle = AiTexts.chat.title.text(formats),
        emptyDescription = AiTexts.chat.description.text(formats),
    )
}
