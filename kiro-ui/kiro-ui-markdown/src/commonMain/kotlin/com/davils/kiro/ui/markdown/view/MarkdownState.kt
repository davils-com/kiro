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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.tableofcontents.TableOfContentsState
import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.parser.MarkdownFailure
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.parser.internal.Reading
import com.davils.kiro.ui.markdown.view.internal.Anchors
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.map
import com.davils.kore.core.outcome.onFailure
import com.davils.kore.core.outcome.onSuccess
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val QUICK: Int = 50_000

/**
 * Holds a document whose text may still grow, such as the answer of a model, and jumps to its headings.
 *
 * A text that grows reads only its last block again, so it costs little to call [append] for each word. Call the state
 * from the thread of the user interface.
 *
 * @property parser reads the text, with the extensions whose views the document uses.
 * @since 1.0.0
 */
@Stable
public class MarkdownState(public val parser: MarkdownParser = MarkdownParser()) {
    private var reading = Reading(parser)

    internal val anchors: Anchors = Anchors()

    internal val contents: TableOfContentsState<String> = TableOfContentsState()

    /**
     * The document as far as the text has arrived.
     *
     * @since 1.0.0
     */
    public var document: MarkdownDocument by mutableStateOf(MarkdownDocument.Empty)
        private set

    /**
     * Why the last text was not read, or `null` if it was.
     *
     * @since 1.0.0
     */
    public var failure: MarkdownFailure? by mutableStateOf(null)
        private set

    /**
     * The text of [document].
     *
     * @since 1.0.0
     */
    public val text: String get() = reading.text

    /**
     * Adds a part to the end of the text.
     *
     * @param more the part, which may end anywhere, also inside a word or a mark.
     * @return nothing, or the reason why the part was not added.
     * @since 1.0.0
     */
    public fun append(more: String): Outcome<Unit, MarkdownFailure> = shown(reading.append(more))

    /**
     * Shows another text. A text that only continues the one before costs as little as [append].
     *
     * @param text the text.
     * @return nothing, or the reason why the text was not read. The document is empty then.
     * @since 1.0.0
     */
    public fun update(text: String): Outcome<Unit, MarkdownFailure> {
        val isLonger = text.startsWith(prefix = reading.text)
        if (isLonger) return append(text.substring(reading.text.length))
        reading = Reading(parser)
        document = MarkdownDocument.Empty
        return append(text)
    }

    /**
     * Shows another text and reads it away from the user interface, for texts of many pages. The document stays as it
     * is until then.
     *
     * @param text the text.
     * @param dispatcher where the text is read.
     * @return nothing, or the reason why the text was not read. The document is empty then.
     * @since 1.0.0
     */
    public suspend fun load(
        text: String,
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
    ): Outcome<Unit, MarkdownFailure> {
        val next = Reading(parser)
        val read = withContext(dispatcher) { next.append(text) }
        reading = next
        read.onFailure { document = MarkdownDocument.Empty }
        return shown(read)
    }

    /**
     * Brings a heading or a footnote into view.
     *
     * @param id the name of the heading, from [MarkdownDocument.outline].
     * @return whether the document is shown and has it.
     * @since 1.0.0
     */
    public suspend fun jumpTo(id: String): Boolean = anchors.show(id)

    private fun shown(read: Outcome<MarkdownDocument, MarkdownFailure>): Outcome<Unit, MarkdownFailure> {
        failure = null
        read.onSuccess { found -> document = found }
        read.onFailure { reason -> failure = reason }
        return read.map { }
    }
}

/**
 * Remembers the state of a document that shows a text. When the text changes, the state follows it.
 *
 * A short text is there at once, a long one is read away from the user interface.
 *
 * @param text the text.
 * @param parser reads the text.
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberMarkdownState(text: String, parser: MarkdownParser = MarkdownParser()): MarkdownState {
    val state = remember(parser) { MarkdownState(parser) }
    val isMore = state.text.isNotEmpty() && text.startsWith(prefix = state.text)
    val isQuick = isMore || text.length <= QUICK
    remember(state, text) { if (isQuick) state.update(text) }
    LaunchedEffect(state, text) { if (!isQuick) state.load(text) }
    return state
}
