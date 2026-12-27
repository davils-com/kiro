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

package com.davils.kiro.ui.media.videocaptions.internal

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.CaptionSpan

private const val LETTERS: Int = 2_000

internal fun styledTextOf(caption: Caption): AnnotatedString = buildAnnotatedString {
    var left = LETTERS
    caption.spans.forEach { span ->
        val shown = beginningOf(text = span.text, letters = left)
        left -= minOf(a = span.text.length, b = left)
        if (shown.isNotEmpty()) withStyle(styleOf(span)) { append(shown) }
    }
}

private fun beginningOf(text: String, letters: Int): String {
    val beginning = text.take(letters)
    val isCut = letters < text.length && beginning.lastOrNull()?.isHighSurrogate() == true
    return beginning.dropLast(1).takeIf { isCut } ?: beginning
}

private fun styleOf(span: CaptionSpan): SpanStyle = SpanStyle(
    fontWeight = FontWeight.Bold.takeIf { span.isBold },
    fontStyle = FontStyle.Italic.takeIf { span.isItalic },
    textDecoration = TextDecoration.Underline.takeIf { span.isUnderlined },
)
