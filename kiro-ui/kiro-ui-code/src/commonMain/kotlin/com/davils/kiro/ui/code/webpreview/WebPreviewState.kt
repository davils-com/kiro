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

package com.davils.kiro.ui.code.webpreview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * The address and the history of a [WebPreview].
 *
 * The state loads nothing: it keeps the addresses that were visited, the one shown and the text of the address field,
 * and counts the reloads so that the content of a [WebPreview] starts over on each of them.
 *
 * @param initialUrl the address shown at first, or an empty text for none.
 * @since 1.0.0
 */
@Stable
public class WebPreviewState(initialUrl: String = "") {
    private val history = mutableStateListOf(initialUrl)
    private var index by mutableIntStateOf(0)

    /**
     * The address shown.
     *
     * @since 1.0.0
     */
    public val url: String get() = history[index]

    /**
     * The text of the address field, which becomes the address shown when Enter is pressed in it.
     *
     * @since 1.0.0
     */
    public var address: String by mutableStateOf(initialUrl)

    /**
     * How often the address shown was loaded again.
     *
     * @since 1.0.0
     */
    public var reloads: Int by mutableIntStateOf(0)
        private set

    /**
     * Whether there is an address to go back to.
     *
     * @since 1.0.0
     */
    public val hasPrevious: Boolean get() = index > 0

    /**
     * Whether there is an address to go forward to.
     *
     * @since 1.0.0
     */
    public val hasNext: Boolean get() = index < history.lastIndex

    /**
     * Shows [url], after the address shown, and forgets the addresses that could be gone forward to.
     *
     * A blank [url] changes nothing, and the address shown is loaded again instead of being added a second time.
     *
     * @param url the address to show.
     * @since 1.0.0
     */
    public fun navigate(url: String) {
        val trimmed = url.trim()
        address = trimmed.ifEmpty { this.url }
        if (trimmed.isEmpty()) return
        if (trimmed == this.url) return reload()
        history.subList(fromIndex = index + 1, toIndex = history.size).clear()
        history.add(trimmed)
        index = history.lastIndex
    }

    /**
     * Shows the address before the one shown, if there is one.
     *
     * @since 1.0.0
     */
    public fun back() {
        if (hasPrevious) index -= 1
        address = url
    }

    /**
     * Shows the address after the one shown, if there is one.
     *
     * @since 1.0.0
     */
    public fun forward() {
        if (hasNext) index += 1
        address = url
    }

    /**
     * Loads the address shown again.
     *
     * @since 1.0.0
     */
    public fun reload() {
        reloads += 1
        address = url
    }

    override fun toString(): String = "WebPreviewState(url=$url, hasPrevious=$hasPrevious, hasNext=$hasNext)"
}

/**
 * Remembers a [WebPreviewState] across recompositions.
 *
 * @param initialUrl the address shown at first, or an empty text for none.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberWebPreviewState(initialUrl: String = ""): WebPreviewState =
    remember { WebPreviewState(initialUrl = initialUrl) }
