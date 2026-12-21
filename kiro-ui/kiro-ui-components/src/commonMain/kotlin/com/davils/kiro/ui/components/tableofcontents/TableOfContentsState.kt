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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent

/**
 * Knows which section of a page is in view, and jumps to a section when its entry in a [TableOfContents] is chosen.
 *
 * There are two ways to tell it. With a [TableOfContentsScroll], every section registers where it starts, through
 * [tableOfContentsSection] or [place], and the state takes the last section whose start the page has scrolled to. For
 * a page that knows its section itself, such as a lazy list, leave the scroll out and call [activate].
 *
 * @param T the type of the keys that identify the sections.
 * @param scroll the scrolling of the page, or `null` for a page that reports its section through [activate].
 * @param initialActive the key of the section in view before anything else is known.
 * @since 1.0.0
 */
@Stable
public class TableOfContentsState<T>(private val scroll: TableOfContentsScroll? = null, initialActive: T? = null) {
    private val tops = mutableStateMapOf<T, Float>()

    private var reported: T? by mutableStateOf(initialActive)

    private var jumping: T? by mutableStateOf(null)

    private var pinned: T? by mutableStateOf(null)

    private var pinnedAt: Float by mutableStateOf(Float.NaN)

    /**
     * The key of the section in view, or `null` while none is known.
     *
     * After a jump it is the section that was jumped to until the page is scrolled again, also when the page could
     * not scroll far enough to bring that section to its start.
     *
     * @since 1.0.0
     */
    public val active: T?
        get() {
            val offset = scroll?.offset
            if (offset == null || tops.isEmpty()) return reported
            val held = jumping ?: pinned?.takeIf { offset == pinnedAt }
            return held ?: SectionOutline(tops).activeAt(offset)
        }

    /**
     * Reports the section in view, for a page that knows it itself.
     *
     * @param key the key of the section.
     * @since 1.0.0
     */
    public fun activate(key: T) {
        reported = key
        pinned = null
    }

    /**
     * Registers where a section starts.
     *
     * @param key the key of the section.
     * @param top where the section starts, in pixels from the start of the scrolled content.
     * @since 1.0.0
     */
    public fun place(key: T, top: Float) {
        tops[key] = top
    }

    /**
     * Forgets a section that left the page.
     *
     * @param key the key of the section.
     * @since 1.0.0
     */
    public fun remove(key: T) {
        tops.remove(key)
    }

    /**
     * Makes a section the one in view and scrolls the page to its start, as far as the state has a scroll and knows
     * where the section starts.
     *
     * @param key the key of the section.
     * @since 1.0.0
     */
    public suspend fun jumpTo(key: T) {
        reported = key
        val top = tops[key]
        val page = scroll
        if (top == null || page == null) return
        jumping = key
        try {
            page.scrollTo(top)
            pinnedAt = page.offset
            pinned = key
        } finally {
            jumping = null
        }
    }

    override fun toString(): String = "TableOfContentsState(sections=${tops.size})"
}

/**
 * Creates and remembers a [TableOfContentsState].
 *
 * @param T the type of the keys that identify the sections.
 * @param scroll the scrolling of the page, or `null` for a page that reports its section through
 * [TableOfContentsState.activate].
 * @param initialActive the key of the section in view before anything else is known.
 * @return the state, remembered for [scroll].
 * @since 1.0.0
 */
@Composable
public fun <T> rememberTableOfContentsState(
    scroll: TableOfContentsScroll? = null,
    initialActive: T? = null,
): TableOfContentsState<T> = remember(scroll) { TableOfContentsState(scroll = scroll, initialActive = initialActive) }

/**
 * Registers the element as the start of a section of the page a [TableOfContentsState] follows.
 *
 * Put it on the heading of the section, which has to be a direct child of the scrolled content: the place of the
 * heading in its parent is where the section starts. A heading that lies deeper registers itself with
 * [TableOfContentsState.place].
 *
 * @param T the type of the keys that identify the sections.
 * @param state the state that follows the page.
 * @param key the key of the section.
 * @return the modifier.
 * @since 1.0.0
 */
public fun <T> Modifier.tableOfContentsSection(state: TableOfContentsState<T>, key: T): Modifier =
    onPlaced { coordinates -> state.place(key = key, top = coordinates.positionInParent().y) }
