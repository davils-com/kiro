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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.code.highlight.rememberCodeHighlighter
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.markdown.document.MarkdownBlock

@Composable
internal fun CodeFence(rendering: Rendering, block: MarkdownBlock.Code, modifier: Modifier) {
    val look = rendering.style.prose.codeBlock
    val highlighter = rememberCodeHighlighter(block.language)
    CodeBlock(
        modifier = modifier,
        actions = { CodeBlockCopyButton(value = block.code, style = look) },
        style = look,
    ) {
        CodeBlockContent(code = block.code, highlighter = highlighter)
    }
}
