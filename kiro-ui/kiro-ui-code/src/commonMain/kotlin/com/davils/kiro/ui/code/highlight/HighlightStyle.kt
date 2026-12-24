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

package com.davils.kiro.ui.code.highlight

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.SpanStyle

/**
 * How highlighted code looks: the style of each part of a line.
 *
 * @property spans the styles by what a part is; a part without one looks like the rest of the line.
 * @since 1.0.0
 */
@Immutable
public class HighlightStyle(public val spans: Map<TokenKind, SpanStyle>) {
    /**
     * Returns a copy of this [HighlightStyle] with the given styles.
     *
     * @since 1.0.0
     */
    public fun copy(spans: Map<TokenKind, SpanStyle> = this.spans): HighlightStyle = HighlightStyle(spans)

    override fun equals(other: Any?): Boolean = other is HighlightStyle && spans == other.spans

    override fun hashCode(): Int = spans.hashCode()

    override fun toString(): String = "HighlightStyle(spans=$spans)"
}
