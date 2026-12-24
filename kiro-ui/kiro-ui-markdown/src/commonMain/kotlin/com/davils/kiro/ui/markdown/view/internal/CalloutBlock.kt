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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.markdown.document.CalloutKind
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.texts.MarkdownTexts

@Composable
internal fun CalloutBlock(rendering: Rendering, block: MarkdownBlock.Callout, modifier: Modifier) {
    val style = rendering.style
    val look = requireNotNull(style.callouts[block.kind]) { "The style has no look for the callout ${block.kind}." }
    val surface = Modifier
        .fillMaxWidth()
        .surface(shape = style.calloutShape, color = look.background)
        .padding(style.calloutPadding)
    Column(
        modifier = modifier.then(surface),
        verticalArrangement = Arrangement.spacedBy(style.calloutGap),
    ) {
        CompositionLocalProvider(LocalContentColor provides look.color) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(style.calloutGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon = look.icon, contentDescription = null)
                Text(text = titleOf(block.kind).text(), style = style.calloutTitleStyle)
            }
        }
        rendering.Blocks(blocks = block.blocks)
    }
}

private fun titleOf(kind: CalloutKind): Message = when (kind) {
    CalloutKind.Note -> MarkdownTexts.callout.note
    CalloutKind.Tip -> MarkdownTexts.callout.tip
    CalloutKind.Important -> MarkdownTexts.callout.important
    CalloutKind.Warning -> MarkdownTexts.callout.warning
    CalloutKind.Caution -> MarkdownTexts.callout.caution
}
