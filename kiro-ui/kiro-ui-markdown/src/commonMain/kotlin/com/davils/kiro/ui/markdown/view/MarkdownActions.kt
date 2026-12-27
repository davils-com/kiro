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

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.markdown.document.ListItem

/**
 * What a reader can do in a document.
 *
 * @property links which links can be followed.
 * @property onLink called with the address of a link that is allowed and leads out of the document, or `null` to open
 *   it with the browser or the mail program of the system. In a browser, the page opens in a new tab that cannot reach
 *   the application and does not learn its address.
 * @property onTask called when the reader checks or clears a task, or `null` for tasks that can only be read. Change
 *   the text in it, such as with [com.davils.kiro.ui.markdown.document.withTask].
 * @since 1.0.0
 */
@Immutable
public class MarkdownActions(
    public val links: LinkPolicy = LinkPolicy.Default,
    public val onLink: ((destination: String) -> Unit)? = null,
    public val onTask: ((item: ListItem, isChecked: Boolean) -> Unit)? = null,
) {
    override fun equals(other: Any?): Boolean = other is MarkdownActions && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "MarkdownActions(links=$links, onLink=${onLink ?: "null"}, onTask=${onTask ?: "null"})"

    private fun values(): List<Any?> = listOf(links, onLink, onTask)

    /**
     * Holds the default actions.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Opens web pages and mail addresses with the system and leaves tasks as they are.
         *
         * @since 1.0.0
         */
        public val Default: MarkdownActions = MarkdownActions()
    }
}
