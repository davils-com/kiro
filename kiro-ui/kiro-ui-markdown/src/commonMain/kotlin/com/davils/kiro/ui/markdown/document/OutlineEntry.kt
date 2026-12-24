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

package com.davils.kiro.ui.markdown.document

import androidx.compose.runtime.Immutable

/**
 * A heading in the outline of a document.
 *
 * @property id the name a link of the document reaches the heading by, as in `#getting-started`. No two headings of a
 *   document share one.
 * @property text the text of the heading without its styles.
 * @property heading the heading.
 * @since 1.0.0
 */
@Immutable
public class OutlineEntry(
    public val id: String,
    public val text: String,
    public val heading: MarkdownBlock.Heading,
) {
    override fun equals(other: Any?): Boolean =
        other is OutlineEntry && id == other.id && text == other.text && heading == other.heading

    override fun hashCode(): Int = listOf(id, text, heading).hashCode()

    override fun toString(): String = "OutlineEntry(id=$id, text=$text)"
}
