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

package com.davils.kiro.ui.code.fixture

import com.davils.kiro.ui.code.highlight.CodeToken
import com.davils.kiro.ui.code.highlight.HighlightStyles
import com.davils.kiro.ui.code.highlight.TokenKind
import com.davils.kiro.ui.code.highlight.TokenizedLine
import com.davils.kiro.ui.core.Theme

internal fun highlightSamples(theme: Theme): List<ValueSample> {
    val style = HighlightStyles.Default.resolve(theme)
    val token = CodeToken(kind = TokenKind.Text, start = 0, end = 1)
    return listOf(
        ValueSample(
            name = "HighlightStyle",
            value = style,
            copy = style.copy(),
            changed = style.copy(spans = emptyMap()),
        ),
        ValueSample(
            name = "CodeToken",
            value = token,
            copy = CodeToken(kind = TokenKind.Text, start = 0, end = 1),
            changed = CodeToken(kind = TokenKind.Text, start = 0, end = 2),
        ),
        ValueSample(
            name = "TokenizedLine",
            value = TokenizedLine(listOf(token)),
            copy = TokenizedLine(listOf(token)),
            changed = TokenizedLine(emptyList()),
        ),
    )
}
