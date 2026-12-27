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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.separator.SeparatorStyle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.markdown.document.Footnote
import com.davils.kiro.ui.markdown.texts.MarkdownTexts

@Composable
internal fun Footnotes(rendering: Rendering, modifier: Modifier = Modifier) {
    val gap = Arrangement.spacedBy(rendering.style.prose.listGap)
    Column(modifier = modifier, verticalArrangement = gap) {
        FootnoteTitle(rendering = rendering)
        rendering.document.footnotes.forEachIndexed { index, note ->
            FootnoteRow(rendering = rendering, note = note, number = index + 1)
        }
    }
}

@Composable
internal fun FootnoteTitle(rendering: Rendering, modifier: Modifier = Modifier) {
    val style = rendering.style
    val prose = style.prose
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(prose.listGap)) {
        Separator(style = SeparatorStyle(thickness = prose.ruleThickness, color = prose.ruleColor))
        Text(
            text = MarkdownTexts.footnote.title.text(),
            modifier = Modifier.semantics { heading() },
            style = style.footnoteTitleStyle,
            color = prose.headingColor,
        )
    }
}

@Composable
internal fun FootnoteRow(rendering: Rendering, note: Footnote, number: Int, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalTextStyle provides rendering.style.footnoteStyle) {
        Note(rendering = rendering, note = note, number = number, modifier = modifier)
    }
}

@Composable
private fun Note(rendering: Rendering, note: Footnote, number: Int, modifier: Modifier) {
    val prose = rendering.style.prose
    val ids = listOf("${Anchors.FOOTNOTE}${note.label}")
    val label = MarkdownTexts.footnote.back.text()
    val back = rendering.clickOf("#${Anchors.REFERENCE}${note.label}")
    Row(
        modifier = modifier.fillMaxWidth().anchored(anchors = rendering.anchors, ids = ids),
        horizontalArrangement = Arrangement.spacedBy(prose.markerGap),
    ) {
        Text(
            text = prose.number(number),
            modifier = Modifier.widthIn(min = prose.listIndent.scaledWithText()),
            color = prose.markerColor,
        )
        rendering.Blocks(blocks = note.blocks, modifier = Modifier.weight(1f))
        Button(
            onClick = { back?.invoke() },
            modifier = Modifier.semantics { contentDescription = label },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconXs,
        ) {
            Icon(icon = rendering.style.footnoteBackIcon, placement = IconPlacement.Inline)
        }
    }
}
