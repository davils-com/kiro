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

package com.davils.kiro.platform.web.page

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * A web page of a web engine with its history. Every function can be called from any thread, and does nothing after
 * [close].
 *
 * @since 1.0.0
 */
public interface WebPage : WebNavigation {
    /**
     * What can be seen of the page from outside.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<WebPageState>

    /**
     * What only the application can deal with. Events are not kept for a collector that comes later, and the oldest
     * ones are dropped when a collector is slow.
     *
     * @since 1.0.0
     */
    public val events: SharedFlow<WebEvent>

    /**
     * Shows the page larger or smaller.
     *
     * @param factor the size, where 1 is its own size. It is held between a quarter and five.
     * @since 1.0.0
     */
    public fun zoom(factor: Float)

    /**
     * Opens the dialog of the operating system for printing.
     *
     * @since 1.0.0
     */
    public fun print()

    /**
     * Runs a script in the page, if it is the one of [origin].
     *
     * A page can move on at any moment. The script runs only where it is meant to, because the page itself checks its
     * origin right before.
     *
     * @param script the body of an asynchronous function in JavaScript, such as `return document.title`. Never put a
     *   text from elsewhere into it; hand it over with [tell].
     * @param origin the origin the script is for.
     * @return what the script returned as JSON, or why it did not run.
     * @since 1.0.0
     */
    public suspend fun evaluate(script: String, origin: WebOrigin): Outcome<String, WebFailure>

    /**
     * Sends a message to the page, which hears it with `kiro.on(name, listener)`. Pages the policy does not name for
     * the bridge hear nothing, and a page that does not keep up loses what comes too fast.
     *
     * @param name what the message is about.
     * @param text the message, such as JSON.
     * @since 1.0.0
     */
    public fun tell(name: String, text: String)

    /**
     * Finds a text in the page, marks it and scrolls to it. Finding the same text again goes on to the next place.
     *
     * @param text the text. An empty one takes the mark away.
     * @param isBackward whether to look towards the start.
     * @return whether the text was found.
     * @since 1.0.0
     */
    public suspend fun find(text: String, isBackward: Boolean = false): Boolean

    /**
     * Closes the page and lets go of everything it holds. A temporary profile is forgotten.
     *
     * @since 1.0.0
     */
    public suspend fun close()
}
