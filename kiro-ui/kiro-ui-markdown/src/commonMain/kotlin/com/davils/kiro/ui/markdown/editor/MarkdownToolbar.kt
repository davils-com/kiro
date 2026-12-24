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

package com.davils.kiro.ui.markdown.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.tooltip.Tooltip
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.markdown.editor.internal.iconOf
import com.davils.kiro.ui.markdown.editor.internal.labelOf

/**
 * The buttons of a [MarkdownEditor]: one for each format, and the choice between the text, the document and both.
 *
 * @param state the editor whose text the buttons format.
 * @param modifier the modifier of the row.
 * @param formats the formats to offer, in their order.
 * @param views the choices of what the editor shows.
 * @param style the look of the editor.
 * @since 1.0.0
 */
@Composable
public fun MarkdownToolbar(
    state: MarkdownEditorState,
    modifier: Modifier = Modifier,
    formats: List<MarkdownFormat> = MarkdownFormat.entries,
    views: List<MarkdownEditorView> = MarkdownEditorView.entries,
    style: MarkdownEditorStyle = markdownEditorStyle(),
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlowRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(style.toolbarGap)) {
            formats.forEach { format -> FormatButton(state = state, format = format) }
        }
        if (views.size > 1) {
            SegmentGroup(selected = state.view, onSelectedChange = { view -> state.view = view }) {
                views.forEach { view ->
                    segment(value = view) { Icon(icon = iconOf(view), contentDescription = labelOf(view).text()) }
                }
            }
        }
    }
}

@Composable
private fun FormatButton(state: MarkdownEditorState, format: MarkdownFormat) {
    val label = labelOf(format).text()
    Tooltip(tooltip = { Text(label) }) {
        Button(
            onClick = {
                state.apply(format)
                state.viewport.requestFocus()
            },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconSm,
            enabled = state.view != MarkdownEditorView.Preview,
        ) {
            Icon(icon = iconOf(format), contentDescription = label)
        }
    }
}
