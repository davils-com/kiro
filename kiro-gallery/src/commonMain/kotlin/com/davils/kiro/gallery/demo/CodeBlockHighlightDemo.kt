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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockHeader
import com.davils.kiro.ui.components.codeblock.CodeBlockTitle
import com.davils.kiro.ui.components.codeblock.CodeHighlighter
import com.davils.kiro.ui.icons.lucide.FileCode
import com.davils.kiro.ui.icons.lucide.Lucide

private val keywords: Regex = Regex("\\b(fun|val|return)\\b")

private val code: String = listOf(
    "fun area(width: Int, height: Int): Int {",
    "    val result = width * height",
    "    return result",
    "}",
).joinToString(separator = "\n")

@Composable
internal fun CodeBlockHighlightDemo() {
    val keyword = SpanStyle(color = theme.colors.status.info.content)
    val highlighter = remember(keyword) {
        CodeHighlighter { line ->
            buildAnnotatedString {
                append(line)
                keywords.findAll(line).forEach { match ->
                    addStyle(style = keyword, start = match.range.first, end = match.range.last + 1)
                }
            }
        }
    }
    CodeBlock(modifier = Modifier.width(420.dp)) {
        CodeBlockHeader { CodeBlockTitle(text = "Area.kt", icon = Lucide.FileCode) }
        CodeBlockContent(code = code, highlighter = highlighter)
    }
}
