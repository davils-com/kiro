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

package com.davils.kiro.ui.markdown.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.code.text.LongText
import com.davils.kiro.ui.components.tableofcontents.TableOfContents
import com.davils.kiro.ui.components.tableofcontents.TableOfContentsStyle
import com.davils.kiro.ui.components.tableofcontents.tableOfContentsStyle
import kotlinx.coroutines.launch

private const val LEVELS: Int = 3

/**
 * The headings of a document, of which each one brings its part of the document into view.
 *
 * Next to a [LazyMarkdown] it marks the heading in view, next to a [Markdown] the one that was chosen last.
 *
 * @param state the state of the document.
 * @param modifier the modifier of the list.
 * @param levels the number of levels it shows, counted from the highest one the document has.
 * @param style the look of the list.
 * @since 1.0.0
 */
@Composable
public fun MarkdownContents(
    state: MarkdownState,
    modifier: Modifier = Modifier,
    levels: Int = LEVELS,
    style: TableOfContentsStyle = tableOfContentsStyle(),
) {
    val scope = rememberCoroutineScope()
    val outline = state.document.outline
    val top = outline.minOfOrNull { entry -> entry.heading.level } ?: 1
    TableOfContents(
        state = state.contents,
        modifier = modifier,
        onJump = { id -> scope.launch { state.jumpTo(id) } },
        style = style,
    ) {
        outline.filter { entry -> entry.heading.level < top + levels }.forEach { entry ->
            entry(key = entry.id, level = entry.heading.level - top + 1) { LongText(entry.text) }
        }
    }
}
