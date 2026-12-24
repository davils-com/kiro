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

package com.davils.kiro.ui.components.prose

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.davils.kiro.ui.components.primitive.linkedtext.TextLink

internal class ProseTextScopeImpl(private val style: ProseStyle) : ProseTextScope {
    private val builder = AnnotatedString.Builder()
    private val collected = mutableListOf<TextLink>()

    val links: List<TextLink> get() = collected.toList()

    fun build(): AnnotatedString = builder.toAnnotatedString()

    override fun text(text: String) {
        builder.append(text)
    }

    override fun strong(text: String) {
        styled(text = text, span = SpanStyle(fontWeight = style.strongWeight))
    }

    override fun emphasis(text: String) {
        styled(text = text, span = SpanStyle(fontStyle = FontStyle.Italic))
    }

    override fun code(text: String) {
        val span = SpanStyle(color = style.codeColor, fontFamily = style.codeFamily, background = style.codeBackground)
        styled(text = text, span = span)
    }

    override fun link(text: String, onClick: () -> Unit) {
        val start = builder.length
        styled(text = text, span = SpanStyle(color = style.linkColor, textDecoration = TextDecoration.Underline))
        collected += TextLink(start = start, end = builder.length, label = text, onClick = onClick)
    }

    private fun styled(text: String, span: SpanStyle) {
        builder.withStyle(span) { append(text) }
    }
}
