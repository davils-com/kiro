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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.progress.Progress
import com.davils.kiro.ui.markdown.document.MarkdownBlock
import com.davils.kiro.ui.markdown.document.MarkdownInline
import com.davils.kiro.ui.markdown.extension.InlineDrawing
import com.davils.kiro.ui.markdown.extension.MarkdownExtension
import com.davils.kiro.ui.markdown.extension.markdownExtension
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.view.Markdown
import com.davils.kiro.ui.markdown.view.rememberMarkdownState

private const val WHOLE: Float = 100f

private val shift: String = listOf(
    "Checked by @mara and @jonas. The tanks fill as planned:",
    "",
    "```levels",
    "Tank A: 80",
    "Tank B: 45",
    "```",
).joinToString(separator = "\n")

@Composable
private fun mark(): SpanStyle = SpanStyle(color = theme.colors.content.strong, fontWeight = FontWeight.SemiBold)

@Composable
private fun Levels(source: String) {
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val lines = source.trim().lines()
        lines.forEach { line ->
            val [name, level] = line.split(": ")
            Progress(value = level.toFloat() / WHOLE, label = name, isValueShown = true)
        }
    }
}

private val plant: MarkdownExtension = markdownExtension("plant") {
    inline(PersonSyntax)
    showInline { part ->
        val person = part as? MarkdownInline.Custom
        person?.let { found -> { InlineDrawing.Text(AnnotatedString(text = found.source, spanStyle = mark())) } }
    }
    showBlock { block ->
        val levels = (block as? MarkdownBlock.Code)?.takeIf { code -> code.language == "levels" }
        levels?.let { found -> { Levels(found.code) } }
    }
}

@Composable
internal fun MarkdownExtensionDemo() {
    val parser = remember { MarkdownParser(extensions = listOf(plant)) }
    Markdown(state = rememberMarkdownState(text = shift, parser = parser), modifier = Modifier.width(560.dp))
}
